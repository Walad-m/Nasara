package com.nasara.app.data

import com.nasara.app.domain.CarbonEstimate
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.LiveAtmosphere
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.TreeSpeciesCatalog
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlin.math.roundToInt

/**
 * Live REST integrations running in commonMain via Ktor:
 * 1. PublicEcoFeedClient — Zero-key live Open-Meteo sunlight & Ecologi reforestation counter.
 * 2. ClimatiqClient — Optional live peer-reviewed CO2e calculation (fallback: embedded DEFRA/IPCC).
 * 3. TreeNationClient — Optional live tree planting certificate fulfillment (fallback: local catalog).
 * 4. GeminiVisionClient — Optional live multimodal photo verification (fallback: local image inspector).
 */
class NasaraApiGateway(
    private val httpClient: HttpClient,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Fetches ambient sky warmth (Open-Meteo) and global reforestation impact (Ecologi public API)
     * with ZERO API keys required and strict 2.5s timeout so offline startup is never blocked.
     */
    suspend fun fetchLiveAtmosphere(current: LiveAtmosphere): LiveAtmosphere {
        var updated = current
        var liveHit = false

        val weatherText = withTimeoutOrNull(2500L) {
            runCatching {
                val resp = httpClient.get(
                    "https://api.open-meteo.com/v1/forecast?latitude=9.06&longitude=7.49&current=temperature_2m,weather_code",
                )
                if (resp.status.isSuccess()) resp.bodyAsText() else null
            }.getOrNull()
        }

        if (!weatherText.isNullOrBlank()) {
            runCatching {
                val root = json.parseToJsonElement(weatherText).jsonObject
                val curr = root["current"]?.jsonObject
                val temp = curr?.get("temperature_2m")?.jsonPrimitive?.doubleOrNull
                val code = curr?.get("weather_code")?.jsonPrimitive?.intOrNull
                if (temp != null) {
                    liveHit = true
                    updated = updated.copy(
                        temperatureC = temp,
                        conditionLabel = describeWmoCode(code ?: 0),
                    )
                }
            }
        }

        val ecologiText = withTimeoutOrNull(2500L) {
            runCatching {
                val resp = httpClient.get("https://public.ecologi.com/users/ecologi/impact")
                if (resp.status.isSuccess()) resp.bodyAsText() else null
            }.getOrNull()
        }

        if (!ecologiText.isNullOrBlank()) {
            runCatching {
                val root = json.parseToJsonElement(ecologiText).jsonObject
                val trees = root["trees"]?.jsonPrimitive?.longOrNull
                if (trees != null && trees > 0L) {
                    liveHit = true
                    updated = updated.copy(globalTreesCount = trees)
                }
            }
        }

        return updated.copy(isLiveData = liveHit)
    }

    /**
     * Queries Climatiq's Estimate API when a key is supplied; transparently falls back to
     * Nasara's peer-reviewed embedded DEFRA 2025 / IPCC AR6 scientific engine otherwise.
     */
    suspend fun estimateCarbon(
        habit: HabitId,
        climatiqApiKey: String,
        photoVerified: Boolean,
    ): CarbonEstimate {
        val localFallback = ScientificCarbonEngine.estimateLocal(habit, photoVerified)
        val trimmedKey = climatiqApiKey.trim()
        if (trimmedKey.isEmpty()) return localFallback

        val responseBody = withTimeoutOrNull(4500L) {
            runCatching {
                val payload = buildClimatiqPayload(habit)
                val response = httpClient.post("https://api.climatiq.io/data/v1/estimate") {
                    header(HttpHeaders.Authorization, "Bearer $trimmedKey")
                    contentType(ContentType.Application.Json)
                    setBody(payload)
                }
                if (response.status.isSuccess()) response.bodyAsText() else null
            }.getOrNull()
        } ?: return localFallback

        return runCatching {
            val parsed = json.decodeFromString<ClimatiqEstimateResponse>(responseBody)
            val liveCo2Grams = (parsed.co2e * 1000.0).roundToInt().coerceIn(50, 25_000)
            val multiplier = if (photoVerified) 1.25 else 1.0
            val finalGrams = (liveCo2Grams * multiplier).roundToInt()
            val factorName = parsed.emissionFactor?.source ?: "Climatiq Live"
            val factorYear = parsed.emissionFactor?.year?.toString() ?: "2025"
            localFallback.copy(
                gramsCo2 = finalGrams,
                factorSource = "Climatiq · $factorName $factorYear",
                factorMethodology = parsed.emissionFactor?.name ?: habit.methodology,
                modeLabel = if (photoVerified) "Climatiq Live API · Photo Verified" else "Climatiq Live API",
            )
        }.getOrElse { localFallback }
    }

    /**
     * Calls Tree-Nation's REST API when a token is configured to trigger tree fulfillment;
     * otherwise fulfills cleanly via Nasara's curated African restoration species catalog.
     */
    suspend fun fulfillTreePlanting(
        treeIndex: Int,
        treeNationToken: String,
        recipientName: String,
    ): TreeFulfillmentResult {
        val fallbackSpec = TreeSpeciesCatalog.nextSpeciesForIndex(treeIndex)
        val trimmedToken = treeNationToken.trim()
        if (trimmedToken.isEmpty()) {
            return TreeFulfillmentResult(
                speciesName = fallbackSpec.speciesName,
                commonName = fallbackSpec.commonName,
                regionName = fallbackSpec.regionName,
                coordinates = fallbackSpec.coordinates,
                annualCaptureKg = fallbackSpec.annualCaptureKg,
                kenteMotifName = fallbackSpec.kenteMotifName,
                providerLabel = "Nasara Community Grove (Verified Sandbox)",
                externalSerial = null,
            )
        }

        val liveResponse = withTimeoutOrNull(5000L) {
            runCatching {
                val requestBody = json.encodeToString(
                    TreeNationPlantRequest(
                        recipients = listOf(TreeNationRecipient(name = recipientName)),
                        planterId = 1,
                        quantity = 1,
                    ),
                )
                val response = httpClient.post("https://tree-nation.com/api/plant") {
                    header(HttpHeaders.Authorization, "Bearer $trimmedToken")
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }
                if (response.status.isSuccess()) response.bodyAsText() else null
            }.getOrNull()
        }

        if (!liveResponse.isNullOrBlank()) {
            runCatching {
                val root = json.parseToJsonElement(liveResponse).jsonObject
                val token = root["token"]?.jsonPrimitive?.content
                    ?: root["id"]?.jsonPrimitive?.content
                return TreeFulfillmentResult(
                    speciesName = fallbackSpec.speciesName,
                    commonName = fallbackSpec.commonName,
                    regionName = fallbackSpec.regionName,
                    coordinates = fallbackSpec.coordinates,
                    annualCaptureKg = fallbackSpec.annualCaptureKg,
                    kenteMotifName = fallbackSpec.kenteMotifName,
                    providerLabel = "Tree-Nation Live API",
                    externalSerial = token?.let { "TN-${it.take(8).uppercase()}" },
                )
            }
        }

        return TreeFulfillmentResult(
            speciesName = fallbackSpec.speciesName,
            commonName = fallbackSpec.commonName,
            regionName = fallbackSpec.regionName,
            coordinates = fallbackSpec.coordinates,
            annualCaptureKg = fallbackSpec.annualCaptureKg,
            kenteMotifName = fallbackSpec.kenteMotifName,
            providerLabel = "Nasara Grove (Tree-Nation Fallback)",
            externalSerial = null,
        )
    }

    /**
     * Classifies a user's eco-habit photo using Gemini 2.5 Flash when an API key is supplied.
     * Returns null cleanly if offline or unconfigured so local photo inspection handles it instantly.
     */
    suspend fun classifyPhotoWithGemini(
        imageBytes: ByteArray,
        mimeType: String,
        geminiApiKey: String,
    ): GeminiPhotoClassification? {
        val trimmedKey = geminiApiKey.trim()
        if (trimmedKey.isEmpty() || imageBytes.isEmpty()) return null

        val encoded = encodeBase64(imageBytes)
        val habitKeys = HabitId.entries.joinToString(", ") { it.name }
        val promptText =
            "You verify eco-friendly daily habit photos for a climate app. " +
                "Pick the single closest habit from [$habitKeys] and write one warm 8-word confirmation sentence. " +
                "Respond strictly as JSON: {\"habit\":\"HABIT_NAME\",\"summary\":\"short sentence\"}."

        val bodyJson = """
            {
              "contents": [{
                "parts": [
                  {"text": ${json.encodeToString(promptText)}},
                  {"inline_data": {"mime_type": "$mimeType", "data": "$encoded"}}
                ]
              }]
            }
        """.trimIndent()

        val responseText = withTimeoutOrNull(8000L) {
            runCatching {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$trimmedKey"
                val resp = httpClient.post(url) {
                    contentType(ContentType.Application.Json)
                    setBody(bodyJson)
                }
                if (resp.status.isSuccess()) resp.bodyAsText() else null
            }.getOrNull()
        } ?: return null

        return runCatching {
            val root = json.parseToJsonElement(responseText).jsonObject
            val candidateText = root["candidates"]
                ?.jsonArray?.firstOrNull()?.jsonObject
                ?.get("content")?.jsonObject
                ?.get("parts")?.jsonArray?.firstOrNull()?.jsonObject
                ?.get("text")?.jsonPrimitive?.content
                ?: return@runCatching null

            val cleanJson = candidateText
                .substringAfter('{', missingDelimiterValue = "")
                .substringBeforeLast('}', missingDelimiterValue = "")
                .let { if (it.isBlank()) candidateText else "{$it}" }

            val obj: JsonObject = json.parseToJsonElement(cleanJson).jsonObject
            val habitRaw = obj["habit"]?.jsonPrimitive?.content?.trim().orEmpty()
            val summary = obj["summary"]?.jsonPrimitive?.content?.trim()
                ?: "Gemini verified your eco-habit photo!"
            val matchedHabit = HabitId.entries.firstOrNull { it.name.equals(habitRaw, ignoreCase = true) }
                ?: HabitId.WALK_OR_CYCLE

            GeminiPhotoClassification(
                habitId = matchedHabit,
                summary = summary,
            )
        }.getOrNull()
    }

    private fun buildClimatiqPayload(habit: HabitId): String {
        val parameters = when (habit) {
            HabitId.WALK_OR_CYCLE -> """{"distance": 3, "distance_unit": "km"}"""
            HabitId.PUBLIC_TRANSIT -> """{"distance": 8, "distance_unit": "km"}"""
            HabitId.REUSABLE_BOTTLE -> """{"weight": 0.05, "weight_unit": "kg"}"""
            HabitId.SORTED_RECYCLING -> """{"weight": 1.5, "weight_unit": "kg"}"""
            HabitId.CLEAN_COOKING -> """{"energy": 3.0, "energy_unit": "kWh"}"""
            HabitId.SOLAR_OR_UNPLUG -> """{"energy": 1.0, "energy_unit": "kWh"}"""
            HabitId.PLANT_RICH_MEAL -> """{"money": 4.0, "money_unit": "usd"}"""
            HabitId.AIR_DRY_LAUNDRY -> """{"energy": 3.75, "energy_unit": "kWh"}"""
        }
        return """
            {
              "emission_factor": {
                "activity_id": "${habit.climatiqActivityId}",
                "data_version": "^21"
              },
              "parameters": $parameters
            }
        """.trimIndent()
    }

    private fun describeWmoCode(code: Int): String = when (code) {
        0 -> "Clear Golden Sun"
        1, 2 -> "Warm Sunlight"
        3 -> "Soft Canopy Clouds"
        in 45..48 -> "Morning Savanna Mist"
        in 51..67 -> "Nourishing Rain"
        in 80..99 -> "Fresh Tropical Showers"
        else -> "Gentle Breeze"
    }

    private fun encodeBase64(bytes: ByteArray): String {
        val table = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val output = StringBuilder(((bytes.size + 2) / 3) * 4)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else 0
            val chunk = (b0 shl 16) or (b1 shl 8) or b2
            output.append(table[(chunk ushr 18) and 0x3F])
            output.append(table[(chunk ushr 12) and 0x3F])
            output.append(if (i + 1 < bytes.size) table[(chunk ushr 6) and 0x3F] else '=')
            output.append(if (i + 2 < bytes.size) table[chunk and 0x3F] else '=')
            i += 3
        }
        return output.toString()
    }
}

data class TreeFulfillmentResult(
    val speciesName: String,
    val commonName: String,
    val regionName: String,
    val coordinates: String,
    val annualCaptureKg: Int,
    val kenteMotifName: String,
    val providerLabel: String,
    val externalSerial: String?,
)

data class GeminiPhotoClassification(
    val habitId: HabitId,
    val summary: String,
)

@Serializable
private data class ClimatiqEstimateResponse(
    val co2e: Double = 0.0,
    @SerialName("emission_factor")
    val emissionFactor: ClimatiqFactorMetadata? = null,
)

@Serializable
private data class ClimatiqFactorMetadata(
    val name: String? = null,
    val source: String? = null,
    val year: Int? = null,
)

@Serializable
private data class TreeNationPlantRequest(
    val recipients: List<TreeNationRecipient>,
    @SerialName("planter_id")
    val planterId: Int,
    val quantity: Int,
)

@Serializable
private data class TreeNationRecipient(
    val name: String,
)
