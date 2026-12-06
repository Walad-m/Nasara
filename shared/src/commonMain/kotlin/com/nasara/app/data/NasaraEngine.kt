package com.nasara.app.data

import com.nasara.app.domain.ActiveWalkSession
import com.nasara.app.domain.ActivityRecord
import com.nasara.app.domain.ApiConfiguration
import com.nasara.app.domain.CarbonEstimate
import com.nasara.app.domain.CelebrationBanner
import com.nasara.app.domain.CommunityMember
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.NasaraProfileState
import com.nasara.app.domain.NasaraTab
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.PacingCheckResult
import com.nasara.app.domain.PhotoProofAnalyzer
import com.nasara.app.domain.PickedPhoto
import com.nasara.app.domain.RedeemedReward
import com.nasara.app.domain.RewardCatalogId
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.Sha256Engine
import com.nasara.app.domain.TrackMode
import com.nasara.app.domain.TreeSpeciesCatalog
import com.nasara.app.platform.currentEpochMillis
import com.nasara.app.platform.currentIsoDate
import com.nasara.app.platform.currentIsoTimestamp
import com.nasara.app.platform.exportTextReport
import com.nasara.app.platform.loadSavedProfileJson
import com.nasara.app.platform.saveProfileJson
import com.nasara.app.platform.startHardwareStepTracking
import com.nasara.app.platform.stopHardwareStepTracking
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

/**
 * Unidirectional End-to-End Engine for Nasara:
 *   1. RECORD — Live Walk/Bike timer + real step sensor, Transit distance, Home & Recycle stepper, Photo Proof
 *   2. SCORE  — Instant scientific CO2e math + Nasara Points balance + persistent storage + silent SHA-256 chain
 *   3. REDEEM — Spend earned Nasara Points on real Trees, Verified Carbon Retirement, Transit & Airtime Vouchers
 */
class NasaraEngine(
    httpClient: HttpClient,
    private val persistEnabled: Boolean = true,
    private val fetchRemoteOnStart: Boolean = true,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val apiGateway = NasaraApiGateway(httpClient)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var sessionTickerJob: Job? = null
    private var usingHardwareSteps: Boolean = false

    private val _uiState = MutableStateFlow(buildInitialUiState())
    val uiState: StateFlow<NasaraUiState> = _uiState.asStateFlow()

    init {
        if (fetchRemoteOnStart) {
            refreshLiveAtmosphere()
        }
    }

    // ----------------------------------------------------------------------------------------
    // Navigation & Modal State
    // ----------------------------------------------------------------------------------------

    fun selectTab(tab: NasaraTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openTrackInMode(mode: TrackMode) {
        _uiState.update {
            it.copy(
                activeTab = NasaraTab.TRACK,
                activeTrackMode = mode,
            )
        }
    }

    fun selectTrackMode(mode: TrackMode) {
        _uiState.update { it.copy(activeTrackMode = mode) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(banner = null) }
    }

    fun openRewardDetail(reward: RedeemedReward) {
        _uiState.update { it.copy(selectedReward = reward) }
    }

    fun closeRewardDetail() {
        _uiState.update { it.copy(selectedReward = null) }
    }

    // ----------------------------------------------------------------------------------------
    // RECORD MODE 1 — Live Walk / Bike Session Tracker (+ Real Android Step Sensor)
    // ----------------------------------------------------------------------------------------

    fun setWalkOrCycleMode(isCycling: Boolean) {
        _uiState.update {
            it.copy(walkSession = it.walkSession.copy(isCycling = isCycling))
        }
    }

    fun startWalkSession() {
        if (_uiState.value.walkSession.isRunning) return
        _uiState.update {
            it.copy(walkSession = it.walkSession.copy(isRunning = true))
        }

        // Hook Android hardware step detector if available on device
        usingHardwareSteps = startHardwareStepTracking { deltaSteps ->
            _uiState.update { state ->
                if (!state.walkSession.isRunning) {
                    state
                } else {
                    state.copy(
                        walkSession = state.walkSession.copy(
                            steps = state.walkSession.steps + deltaSteps,
                        ),
                    )
                }
            }
        }

        sessionTickerJob?.cancel()
        sessionTickerJob = scope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.update { state ->
                    val s = state.walkSession
                    if (!s.isRunning) {
                        state
                    } else {
                        // On Desktop (or devices without hardware step sensor), pace gently at ~1.8 steps/sec
                        val autoStepDelta = if (usingHardwareSteps) 0 else if (s.isCycling) 3 else 2
                        state.copy(
                            walkSession = s.copy(
                                elapsedSeconds = s.elapsedSeconds + 1,
                                steps = s.steps + autoStepDelta,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun pauseWalkSession() {
        sessionTickerJob?.cancel()
        sessionTickerJob = null
        stopHardwareStepTracking()
        usingHardwareSteps = false
        _uiState.update {
            it.copy(walkSession = it.walkSession.copy(isRunning = false))
        }
    }

    /**
     * Lets Desktop or manual users add completed steps (e.g., "+500 steps" after returning from a walk).
     */
    fun addManualSteps(stepDelta: Int) {
        _uiState.update { state ->
            val nextSteps = (state.walkSession.steps + stepDelta).coerceAtLeast(0)
            state.copy(
                walkSession = state.walkSession.copy(
                    steps = nextSteps,
                    elapsedSeconds = if (state.walkSession.elapsedSeconds == 0 && nextSteps > 0) {
                        (nextSteps / 2).coerceAtLeast(60)
                    } else {
                        state.walkSession.elapsedSeconds
                    },
                ),
            )
        }
    }

    fun discardWalkSession() {
        pauseWalkSession()
        _uiState.update {
            it.copy(walkSession = ActiveWalkSession(isCycling = it.walkSession.isCycling))
        }
    }

    fun finishAndSaveWalkSession() {
        val session = _uiState.value.walkSession
        pauseWalkSession()
        if (session.steps < 50) {
            _uiState.update {
                it.copy(
                    banner = CelebrationBanner(
                        id = currentEpochMillis(),
                        title = "Keep Moving a Little Longer",
                        subtitle = "Record at least 50 steps (or tap +500 steps) before saving your session.",
                    ),
                )
            }
            return
        }

        val km = session.distanceKm.coerceAtLeast(0.2)
        val label = if (session.isCycling) "Bike Ride" else "Car-Free Walk"
        val detail = "${ScientificCarbonEngine.formatPoints(session.steps)} steps · ${ScientificCarbonEngine.formatOneDecimal(km)} km · ${session.formattedDuration}"

        _uiState.update {
            it.copy(walkSession = ActiveWalkSession(isCycling = session.isCycling))
        }

        recordActivityInternal(
            habitId = HabitId.WALK_OR_CYCLE,
            quantity = km,
            customTitle = label,
            detailSummary = detail,
            addedSteps = session.steps,
            photoProofHash = null,
        )
    }

    // ----------------------------------------------------------------------------------------
    // RECORD MODE 2 & 3 — Transit Distance & Home / Recycle Stepper
    // ----------------------------------------------------------------------------------------

    fun recordTransitTrip(distanceKm: Int, transitType: String) {
        val safeKm = distanceKm.coerceIn(1, 50)
        recordActivityInternal(
            habitId = HabitId.PUBLIC_TRANSIT,
            quantity = safeKm.toDouble(),
            customTitle = "$transitType Commute",
            detailSummary = "$safeKm km shared transit instead of solo car",
            addedSteps = 0,
            photoProofHash = null,
        )
    }

    fun recordHomeAction(habitId: HabitId, quantity: Int) {
        val safeQty = quantity.coerceIn(1, 10)
        val unitText = if (safeQty == 1) habitId.unitLabel else "${habitId.unitLabel}s"
        recordActivityInternal(
            habitId = habitId,
            quantity = safeQty.toDouble(),
            customTitle = habitId.title,
            detailSummary = "$safeQty $unitText recorded",
            addedSteps = 0,
            photoProofHash = null,
        )
    }

    // ----------------------------------------------------------------------------------------
    // RECORD MODE 4 — Photo Proof (+25% Verified Bonus)
    // ----------------------------------------------------------------------------------------

    fun onPhotoPicked(photo: PickedPhoto) {
        val inspection = PhotoProofAnalyzer.inspect(photo.fileName, photo.bytes)
        _uiState.update {
            it.copy(
                pendingPhoto = photo,
                photoPreviewSummary = inspection.summary,
                suggestedPhotoHabit = inspection.suggestedHabit,
                isBusy = it.profile.apiConfig.hasGemini,
            )
        }

        val geminiKey = _uiState.value.profile.apiConfig.geminiApiKey
        if (geminiKey.isNotBlank()) {
            scope.launch {
                val mime = when (inspection.formatLabel) {
                    "PNG" -> "image/png"
                    "WEBP" -> "image/webp"
                    else -> "image/jpeg"
                }
                val result = apiGateway.classifyPhotoWithGemini(photo.bytes, mime, geminiKey)
                _uiState.update { state ->
                    if (result != null) {
                        state.copy(
                            suggestedPhotoHabit = result.habitId,
                            photoPreviewSummary = "Gemini Vision: ${result.summary}",
                            isBusy = false,
                        )
                    } else {
                        state.copy(isBusy = false)
                    }
                }
            }
        }
    }

    fun updateSuggestedPhotoHabit(habitId: HabitId) {
        _uiState.update { it.copy(suggestedPhotoHabit = habitId) }
    }

    fun clearPendingPhoto() {
        _uiState.update { it.copy(pendingPhoto = null, photoPreviewSummary = null) }
    }

    fun submitPendingPhotoProof() {
        val state = _uiState.value
        val photo = state.pendingPhoto ?: return
        val habit = state.suggestedPhotoHabit
        val inspection = PhotoProofAnalyzer.inspect(photo.fileName, photo.bytes)
        _uiState.update { it.copy(pendingPhoto = null, photoPreviewSummary = null) }

        val qty = if (habit == HabitId.WALK_OR_CYCLE) 3.0 else if (habit == HabitId.PUBLIC_TRANSIT) 6.0 else 1.0
        recordActivityInternal(
            habitId = habit,
            quantity = qty,
            customTitle = "${habit.shortTitle} (Photo Verified)",
            detailSummary = "Photo proof · ${photo.fileName}",
            addedSteps = if (habit == HabitId.WALK_OR_CYCLE) 3_500 else 0,
            photoProofHash = inspection.sha256Hex,
        )
    }

    // ----------------------------------------------------------------------------------------
    // REDEEM — Spend Nasara Points for Real Trees, Carbon Retirements & Vouchers
    // ----------------------------------------------------------------------------------------

    fun redeemReward(catalogId: RewardCatalogId) {
        val nowMs = currentEpochMillis()
        val profile = _uiState.value.profile

        if (profile.availablePoints < catalogId.pointsCost) {
            val missing = catalogId.pointsCost - profile.availablePoints
            _uiState.update {
                it.copy(
                    banner = CelebrationBanner(
                        id = nowMs,
                        title = "Need $missing More Points",
                        subtitle = "Record a walk, transit ride, or home habit in Track to unlock ${catalogId.title}.",
                    ),
                )
            }
            return
        }

        if (catalogId == RewardCatalogId.PLANT_REAL_TREE && profile.apiConfig.hasTreeNation) {
            _uiState.update { it.copy(isBusy = true) }
            scope.launch {
                val treeFulfillment = apiGateway.fulfillTreePlanting(
                    treeIndex = profile.treesPlantedCount,
                    treeNationToken = profile.apiConfig.treeNationToken,
                    recipientName = profile.userName,
                )
                completeRedemption(catalogId, nowMs, treeFulfillment)
            }
        } else {
            completeRedemption(catalogId, nowMs, treeFulfillment = null)
        }
    }

    private fun completeRedemption(
        catalogId: RewardCatalogId,
        nowMs: Long,
        treeFulfillment: TreeFulfillmentResult?,
    ) {
        val todayIso = currentIsoDate()

        _uiState.update { state ->
            val profile = state.profile
            if (profile.availablePoints < catalogId.pointsCost) {
                return@update state.copy(isBusy = false)
            }

            val suffix = (1000 + ((nowMs / 7L) % 8999)).toInt()
            val latestChain = profile.activities.firstOrNull()?.chainHash ?: ScientificCarbonEngine.GENESIS_HASH

            val reward = when (catalogId) {
                RewardCatalogId.PLANT_REAL_TREE -> {
                    val spec = treeFulfillment ?: TreeSpeciesCatalog.nextSpeciesForIndex(profile.treesPlantedCount).let {
                        TreeFulfillmentResult(
                            speciesName = it.speciesName,
                            commonName = it.commonName,
                            regionName = it.regionName,
                            coordinates = it.coordinates,
                            annualCaptureKg = it.annualCaptureKg,
                            providerLabel = "Nasara Grove (Verified)",
                            externalSerial = null,
                        )
                    }
                    val code = spec.externalSerial ?: "NSR-TREE-$suffix"
                    RedeemedReward(
                        id = "REW-$nowMs",
                        catalogId = catalogId,
                        title = "${spec.commonName} (${spec.speciesName})",
                        claimCode = code,
                        pointsSpent = catalogId.pointsCost,
                        redeemedDateIso = todayIso,
                        partnerName = spec.providerLabel,
                        detailLine = "${spec.regionName} · ~${spec.annualCaptureKg} kg CO2/yr",
                        coordinatesOrMeta = spec.coordinates,
                        proofHash = Sha256Engine.sha256Hex("$code|${spec.speciesName}|$todayIso|$latestChain"),
                    )
                }

                RewardCatalogId.RETIRE_CARBON_10KG -> {
                    val code = "NSR-GS10-$suffix"
                    RedeemedReward(
                        id = "REW-$nowMs",
                        catalogId = catalogId,
                        title = "10 kg Verified Carbon Retirement",
                        claimCode = code,
                        pointsSpent = catalogId.pointsCost,
                        redeemedDateIso = todayIso,
                        partnerName = catalogId.partnerName,
                        detailLine = "Pooled under Community Programme of Activities",
                        coordinatesOrMeta = "Batch PoA-2026-WA · 0.010 tCO2e",
                        proofHash = Sha256Engine.sha256Hex("$code|10KG|$todayIso|$latestChain"),
                    )
                }

                RewardCatalogId.TRANSIT_RIDE_PASS -> {
                    val code = "NSR-BUS-$suffix"
                    RedeemedReward(
                        id = "REW-$nowMs",
                        catalogId = catalogId,
                        title = catalogId.title,
                        claimCode = code,
                        pointsSpent = catalogId.pointsCost,
                        redeemedDateIso = todayIso,
                        partnerName = catalogId.partnerName,
                        detailLine = "Valid for 1 city bus / BRT commuter trip",
                        coordinatesOrMeta = "Show code at partner transit desk",
                        proofHash = Sha256Engine.sha256Hex("$code|TRANSIT|$todayIso|$latestChain"),
                    )
                }

                RewardCatalogId.AIRTIME_DATA_VOUCHER -> {
                    val code = "NSR-AIR-$suffix"
                    RedeemedReward(
                        id = "REW-$nowMs",
                        catalogId = catalogId,
                        title = catalogId.title,
                        claimCode = code,
                        pointsSpent = catalogId.pointsCost,
                        redeemedDateIso = todayIso,
                        partnerName = catalogId.partnerName,
                        detailLine = "$2 mobile airtime or data eco-voucher",
                        coordinatesOrMeta = "Instant partner voucher serial",
                        proofHash = Sha256Engine.sha256Hex("$code|AIRTIME|$todayIso|$latestChain"),
                    )
                }

                RewardCatalogId.CLEAN_SOLAR_SHARE -> {
                    val code = "NSR-SUN-$suffix"
                    RedeemedReward(
                        id = "REW-$nowMs",
                        catalogId = catalogId,
                        title = catalogId.title,
                        claimCode = code,
                        pointsSpent = catalogId.pointsCost,
                        redeemedDateIso = todayIso,
                        partnerName = catalogId.partnerName,
                        detailLine = "Co-funded clean off-grid study light",
                        coordinatesOrMeta = "Sahel Cooperative · Unit #$suffix",
                        proofHash = Sha256Engine.sha256Hex("$code|SOLAR|$todayIso|$latestChain"),
                    )
                }
            }

            val updatedProfile = profile.copy(
                availablePoints = profile.availablePoints - catalogId.pointsCost,
                redeemedRewards = listOf(reward) + profile.redeemedRewards,
                communityMembers = profile.communityMembers.map { m ->
                    if (m.isCurrentUser) {
                        m.copy(treesPlanted = (listOf(reward) + profile.redeemedRewards).count { it.catalogId == RewardCatalogId.PLANT_REAL_TREE })
                    } else {
                        m
                    }
                },
            )
            persistProfile(updatedProfile)

            state.copy(
                profile = updatedProfile,
                isBusy = false,
                selectedReward = reward,
                banner = CelebrationBanner(
                    id = nowMs,
                    title = "Reward Redeemed · ${reward.claimCode}",
                    subtitle = "${reward.title} saved in My Rewards!",
                    isGold = true,
                ),
            )
        }
    }

    // ----------------------------------------------------------------------------------------
    // Settings, Live APIs & Export
    // ----------------------------------------------------------------------------------------

    fun updateApiConfiguration(config: ApiConfiguration) {
        val nowMs = currentEpochMillis()
        _uiState.update { state ->
            val updated = state.profile.copy(apiConfig = config)
            persistProfile(updated)
            val count = listOf(config.hasClimatiq, config.hasTreeNation, config.hasGemini).count { it }
            state.copy(
                profile = updated,
                banner = CelebrationBanner(
                    id = nowMs,
                    title = if (count > 0) "Live APIs Connected ($count active)" else "Built-In Scientific Engine Active",
                    subtitle = if (count > 0) {
                        "Using your live keys with automatic offline fallback."
                    } else {
                        "Running 100% locally with DEFRA 2025 & IPCC AR6 factors."
                    },
                ),
            )
        }
    }

    fun exportVerifiableReceipt() {
        val profile = _uiState.value.profile
        val today = currentIsoDate()
        val valid = ScientificCarbonEngine.verifyActivityChain(profile.activities)
        val report = buildString {
            appendLine("=======================================================")
            appendLine("NASARA · VERIFIABLE CLIMATE SCORE & REDEMPTION RECEIPT")
            appendLine("=======================================================")
            appendLine("Generated: ${currentIsoTimestamp()}")
            appendLine("Available Points: ${profile.availablePoints} pts (Lifetime: ${profile.lifetimePoints} pts)")
            appendLine("Total CO2e Saved: ${ScientificCarbonEngine.formatGramsCompact(profile.totalCo2Grams)} (${profile.totalCo2Grams} g)")
            appendLine("Estimated Money Saved: ${ScientificCarbonEngine.formatUsd(profile.totalMoneySavedUsd)}")
            appendLine("SHA-256 Chain Status: ${if (valid) "VALID (${profile.activities.size} records)" else "WARNING"}")
            appendLine()
            appendLine("--- REDEEMED REWARDS & CERTIFICATES ---")
            profile.redeemedRewards.forEach { r ->
                appendLine("${r.claimCode} | ${r.title} | -${r.pointsSpent} pts | ${r.redeemedDateIso} | Proof: ${r.proofHash.take(24)}...")
            }
            appendLine()
            appendLine("--- RECORDED ACTIVITIES ---")
            profile.activities.take(30).forEach { a ->
                appendLine("${a.id} | ${a.timestampIso} | ${a.title} (${a.detailSummary}) | +${a.gramsCo2}g | +${a.pointsEarned} pts | SHA256=${a.chainHash.take(20)}...")
            }
        }
        val path = exportTextReport("nasara_receipt_$today.txt", report)
        _uiState.update {
            it.copy(
                exportedReportMessage = "Saved to: $path",
                banner = CelebrationBanner(
                    id = currentEpochMillis(),
                    title = "Receipt Exported",
                    subtitle = path,
                ),
            )
        }
    }

    fun resetDemoProfile() {
        pauseWalkSession()
        val fresh = createInitialProfile()
        persistProfile(fresh)
        _uiState.update {
            NasaraUiState(
                profile = fresh,
                atmosphere = it.atmosphere,
                chainIntegrityValid = ScientificCarbonEngine.verifyActivityChain(fresh.activities),
                banner = CelebrationBanner(
                    id = currentEpochMillis(),
                    title = "Demo Reset Complete",
                    subtitle = "Start a walk, record an activity, or redeem a reward anytime.",
                ),
            )
        }
    }

    fun refreshLiveAtmosphere() {
        scope.launch {
            val fresh = apiGateway.fetchLiveAtmosphere(_uiState.value.atmosphere)
            _uiState.update { it.copy(atmosphere = fresh) }
        }
    }

    // ----------------------------------------------------------------------------------------
    // Core Recording Pipeline
    // ----------------------------------------------------------------------------------------

    private fun recordActivityInternal(
        habitId: HabitId,
        quantity: Double,
        customTitle: String,
        detailSummary: String,
        addedSteps: Int,
        photoProofHash: String?,
    ) {
        val todayIso = currentIsoDate()
        val normalized = normalizeDayIfNeeded(_uiState.value.profile, todayIso)

        when (val check = ScientificCarbonEngine.checkDailyPacing(habitId, normalized.todayHabitCounts)) {
            is PacingCheckResult.DailyLimitReached -> {
                _uiState.update {
                    it.copy(
                        banner = CelebrationBanner(
                            id = currentEpochMillis(),
                            title = "Daily Limit Reached",
                            subtitle = check.friendlyMessage,
                        ),
                    )
                }
                return
            }

            PacingCheckResult.Allowed -> Unit
        }

        val useLiveClimatiq = normalized.apiConfig.hasClimatiq
        if (useLiveClimatiq) {
            _uiState.update { it.copy(isBusy = true) }
            scope.launch {
                val est = apiGateway.estimateCarbon(
                    habit = habitId,
                    quantity = quantity,
                    climatiqApiKey = normalized.apiConfig.climatiqApiKey,
                    photoVerified = photoProofHash != null,
                )
                commitRecordedActivity(habitId, customTitle, detailSummary, addedSteps, photoProofHash, est)
            }
        } else {
            val est = ScientificCarbonEngine.estimateLocal(
                habit = habitId,
                quantity = quantity,
                photoVerified = photoProofHash != null,
            )
            commitRecordedActivity(habitId, customTitle, detailSummary, addedSteps, photoProofHash, est)
        }
    }

    private fun commitRecordedActivity(
        habitId: HabitId,
        customTitle: String,
        detailSummary: String,
        addedSteps: Int,
        photoProofHash: String?,
        estimate: CarbonEstimate,
    ) {
        val nowMs = currentEpochMillis()
        val nowIso = currentIsoTimestamp()
        val todayIso = currentIsoDate()

        _uiState.update { state ->
            val profile = normalizeDayIfNeeded(state.profile, todayIso)
            val prevHash = profile.activities.firstOrNull()?.chainHash ?: ScientificCarbonEngine.GENESIS_HASH
            val record = ScientificCarbonEngine.sealActivity(
                id = "ACT-${nowMs.toString().takeLast(6)}",
                title = customTitle,
                detailSummary = detailSummary,
                habitId = habitId,
                gramsCo2 = estimate.gramsCo2,
                pointsEarned = estimate.pointsEarned,
                moneySavedUsd = estimate.moneySavedUsd,
                timestampIso = nowIso,
                dateIso = todayIso,
                factorSource = estimate.factorSource,
                factorMethodology = estimate.factorMethodology,
                photoProofHash = photoProofHash,
                prevChainHash = prevHash,
            )

            val updatedCounts = profile.todayHabitCounts.toMutableMap().apply {
                put(habitId.name, (get(habitId.name) ?: 0) + 1)
            }
            val nextStreak = when {
                profile.lastActiveDateIso == todayIso -> profile.streakDays.coerceAtLeast(1)
                profile.lastActiveDateIso.isBlank() -> 1
                else -> profile.streakDays + 1
            }

            val updatedCommunity = profile.communityMembers.map { m ->
                if (m.isCurrentUser) {
                    m.copy(
                        weeklyPoints = m.weeklyPoints + estimate.pointsEarned,
                        streakDays = nextStreak,
                    )
                } else {
                    m
                }
            }.sortedByDescending { it.weeklyPoints }

            val updatedProfile = profile.copy(
                availablePoints = profile.availablePoints + estimate.pointsEarned,
                lifetimePoints = profile.lifetimePoints + estimate.pointsEarned,
                totalCo2Grams = profile.totalCo2Grams + estimate.gramsCo2,
                todaySteps = profile.todaySteps + addedSteps,
                todayCo2Grams = profile.todayCo2Grams + estimate.gramsCo2,
                todayPoints = profile.todayPoints + estimate.pointsEarned,
                totalMoneySavedUsd = profile.totalMoneySavedUsd + estimate.moneySavedUsd,
                streakDays = nextStreak,
                todayDateIso = todayIso,
                lastActiveDateIso = todayIso,
                todayHabitCounts = updatedCounts,
                activities = (listOf(record) + profile.activities).take(80),
                communityMembers = updatedCommunity,
                communityPoolGrams = profile.communityPoolGrams + estimate.gramsCo2,
            )
            persistProfile(updatedProfile)

            state.copy(
                profile = updatedProfile,
                isBusy = false,
                chainIntegrityValid = ScientificCarbonEngine.verifyActivityChain(updatedProfile.activities),
                banner = CelebrationBanner(
                    id = nowMs,
                    title = "+${estimate.pointsEarned} Nasara Points Earned!",
                    subtitle = "$customTitle · Saved ${ScientificCarbonEngine.formatGramsCompact(estimate.gramsCo2)} CO2e.",
                    isGold = photoProofHash != null,
                ),
            )
        }
    }

    private fun buildInitialUiState(): NasaraUiState {
        val loaded = if (persistEnabled) {
            runCatching {
                loadSavedProfileJson()?.let { json.decodeFromString<NasaraProfileState>(it) }
            }.getOrNull()
        } else {
            null
        }
        val profile = loaded ?: createInitialProfile()
        return NasaraUiState(
            profile = profile,
            chainIntegrityValid = ScientificCarbonEngine.verifyActivityChain(profile.activities),
        )
    }

    private fun createInitialProfile(): NasaraProfileState {
        val todayIso = currentIsoDate()
        val nowIso = currentIsoTimestamp()

        val act1 = ScientificCarbonEngine.sealActivity(
            id = "ACT-1001",
            title = "Morning Car-Free Walk",
            detailSummary = "2,450 steps · 1.9 km · 21:10",
            habitId = HabitId.WALK_OR_CYCLE,
            gramsCo2 = 323,
            pointsEarned = 67,
            moneySavedUsd = 0.42,
            timestampIso = nowIso,
            dateIso = todayIso,
            factorSource = HabitId.WALK_OR_CYCLE.factorCode,
            factorMethodology = HabitId.WALK_OR_CYCLE.methodology,
            photoProofHash = null,
            prevChainHash = ScientificCarbonEngine.GENESIS_HASH,
        )
        val act2 = ScientificCarbonEngine.sealActivity(
            id = "ACT-1002",
            title = "Clean Cook Meal",
            detailSummary = "1 meal recorded",
            habitId = HabitId.CLEAN_COOKING,
            gramsCo2 = 1400,
            pointsEarned = 150,
            moneySavedUsd = 0.55,
            timestampIso = nowIso,
            dateIso = todayIso,
            factorSource = HabitId.CLEAN_COOKING.factorCode,
            factorMethodology = HabitId.CLEAN_COOKING.methodology,
            photoProofHash = null,
            prevChainHash = act1.chainHash,
        )

        val starterSpec = TreeSpeciesCatalog.nextSpeciesForIndex(0)
        val starterReward = RedeemedReward(
            id = "REW-1001",
            catalogId = RewardCatalogId.PLANT_REAL_TREE,
            title = "${starterSpec.commonName} (${starterSpec.speciesName})",
            claimCode = "NSR-TREE-1001",
            pointsSpent = RewardCatalogId.PLANT_REAL_TREE.pointsCost,
            redeemedDateIso = todayIso,
            partnerName = "Nasara Grove (Verified)",
            detailLine = "${starterSpec.regionName} · ~${starterSpec.annualCaptureKg} kg CO2/yr",
            coordinatesOrMeta = starterSpec.coordinates,
            proofHash = Sha256Engine.sha256Hex("NSR-TREE-1001|${starterSpec.speciesName}|${act2.chainHash}"),
        )

        val members = listOf(
            CommunityMember("m_amara", "Amara O.", "Lagos", weeklyPoints = 1_480, treesPlanted = 3, streakDays = 11),
            CommunityMember("m_kwame", "Kwame M.", "Accra", weeklyPoints = 1_210, treesPlanted = 2, streakDays = 8),
            CommunityMember("m_user", "You", "Your Grove", weeklyPoints = 1_020, treesPlanted = 1, streakDays = 4, isCurrentUser = true),
            CommunityMember("m_amina", "Amina K.", "Nairobi", weeklyPoints = 890, treesPlanted = 2, streakDays = 6),
            CommunityMember("m_jean", "Jean-Paul N.", "Kigali", weeklyPoints = 740, treesPlanted = 1, streakDays = 5),
        )

        return NasaraProfileState(
            userName = "You",
            availablePoints = 620,
            lifetimePoints = 1_020,
            totalCo2Grams = 3_420,
            todaySteps = 2_450,
            todayCo2Grams = 1_723,
            todayPoints = 217,
            totalMoneySavedUsd = 6.95,
            streakDays = 4,
            todayDateIso = todayIso,
            lastActiveDateIso = todayIso,
            todayHabitCounts = emptyMap(),
            activities = listOf(act2, act1),
            redeemedRewards = listOf(starterReward),
            communityMembers = members,
            communityPoolGrams = 642_850,
            apiConfig = ApiConfiguration(),
        )
    }

    private fun normalizeDayIfNeeded(
        profile: NasaraProfileState,
        todayIso: String,
    ): NasaraProfileState {
        if (profile.todayDateIso == todayIso) return profile
        return profile.copy(
            todayDateIso = todayIso,
            todaySteps = 0,
            todayCo2Grams = 0,
            todayPoints = 0,
            todayHabitCounts = emptyMap(),
        )
    }

    private fun persistProfile(profile: NasaraProfileState) {
        if (!persistEnabled) return
        runCatching {
            saveProfileJson(json.encodeToString(profile))
        }
    }
}
