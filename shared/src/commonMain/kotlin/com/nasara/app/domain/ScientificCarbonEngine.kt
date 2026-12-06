package com.nasara.app.domain

import kotlin.math.roundToInt

data class CarbonEstimate(
    val gramsCo2: Int,
    val pointsEarned: Int,
    val moneySavedUsd: Double,
    val factorSource: String,
    val factorMethodology: String,
)

sealed interface PacingCheckResult {
    data object Allowed : PacingCheckResult
    data class DailyLimitReached(val friendlyMessage: String) : PacingCheckResult
}

/**
 * Peer-reviewed scientific carbon calculator + points scorer + silent SHA-256 chain sealer.
 */
object ScientificCarbonEngine {
    const val GENESIS_HASH: String = "0000000000000000000000000000000000000000000000000000000000000000"

    fun checkDailyPacing(
        habit: HabitId,
        todayHabitCounts: Map<String, Int>,
    ): PacingCheckResult {
        val loggedToday = todayHabitCounts[habit.name] ?: 0
        if (loggedToday >= habit.dailyCap) {
            return PacingCheckResult.DailyLimitReached(
                friendlyMessage = "You've reached today's healthy cap for ${habit.shortTitle} (${habit.dailyCap}/${habit.dailyCap}). Try another activity!",
            )
        }
        return PacingCheckResult.Allowed
    }

    fun estimateLocal(
        habit: HabitId,
        quantity: Double = 1.0,
        photoVerified: Boolean = false,
    ): CarbonEstimate {
        val safeQty = quantity.coerceIn(0.1, 50.0)
        val multiplier = if (photoVerified) 1.25 else 1.0
        val grams = (habit.baseGramsCo2 * safeQty * multiplier).roundToInt().coerceAtLeast(25)
        val points = (habit.pointsPerUnit * safeQty * multiplier).roundToInt().coerceAtLeast(10)
        val money = habit.estimatedMoneySavedUsd * safeQty
        return CarbonEstimate(
            gramsCo2 = grams,
            pointsEarned = points,
            moneySavedUsd = money,
            factorSource = if (photoVerified) "${habit.factorCode} (+25% Photo)" else habit.factorCode,
            factorMethodology = habit.methodology,
        )
    }

    fun sealActivity(
        id: String,
        title: String,
        detailSummary: String,
        habitId: HabitId,
        gramsCo2: Int,
        pointsEarned: Int,
        moneySavedUsd: Double,
        timestampIso: String,
        dateIso: String,
        factorSource: String,
        factorMethodology: String,
        photoProofHash: String?,
        prevChainHash: String,
    ): ActivityRecord {
        val payload = buildString {
            append(id).append('|')
            append(title).append('|')
            append(habitId.name).append('|')
            append(gramsCo2).append('|')
            append(pointsEarned).append('|')
            append((moneySavedUsd * 100.0).roundToInt()).append('|')
            append(timestampIso).append('|')
            append(factorSource).append('|')
            append(photoProofHash ?: "NONE").append('|')
            append(prevChainHash)
        }
        val hash = Sha256Engine.sha256Hex(payload)
        return ActivityRecord(
            id = id,
            title = title,
            detailSummary = detailSummary,
            habitId = habitId,
            gramsCo2 = gramsCo2,
            pointsEarned = pointsEarned,
            moneySavedUsd = moneySavedUsd,
            timestampIso = timestampIso,
            dateIso = dateIso,
            factorSource = factorSource,
            factorMethodology = factorMethodology,
            photoProofHash = photoProofHash,
            prevChainHash = prevChainHash,
            chainHash = hash,
        )
    }

    fun verifyActivityChain(activitiesNewestFirst: List<ActivityRecord>): Boolean {
        if (activitiesNewestFirst.isEmpty()) return true
        var expectedPrev = GENESIS_HASH
        for (item in activitiesNewestFirst.asReversed()) {
            if (item.prevChainHash != expectedPrev) return false
            val recomputed = sealActivity(
                id = item.id,
                title = item.title,
                detailSummary = item.detailSummary,
                habitId = item.habitId,
                gramsCo2 = item.gramsCo2,
                pointsEarned = item.pointsEarned,
                moneySavedUsd = item.moneySavedUsd,
                timestampIso = item.timestampIso,
                dateIso = item.dateIso,
                factorSource = item.factorSource,
                factorMethodology = item.factorMethodology,
                photoProofHash = item.photoProofHash,
                prevChainHash = item.prevChainHash,
            ).chainHash
            if (recomputed != item.chainHash) return false
            expectedPrev = item.chainHash
        }
        return true
    }

    fun formatGramsCompact(grams: Int): String = when {
        grams >= 1_000_000 -> "${formatTwoDecimals(grams / 1_000_000.0)} t"
        grams >= 1_000 -> "${formatTwoDecimals(grams / 1_000.0)} kg"
        else -> "$grams g"
    }

    fun formatPoints(points: Int): String {
        val text = points.toString()
        if (text.length <= 3) return text
        val sb = StringBuilder()
        var count = 0
        for (i in text.lastIndex downTo 0) {
            if (count > 0 && count % 3 == 0) sb.append(',')
            sb.append(text[i])
            count++
        }
        return sb.reverse().toString()
    }

    fun formatUsd(amount: Double): String = "$${formatTwoDecimals(amount)}"

    fun formatTwoDecimals(value: Double): String {
        val scaled = (value * 100.0).roundToInt()
        val whole = scaled / 100
        val cents = kotlin.math.abs(scaled % 100)
        val centsText = if (cents < 10) "0$cents" else "$cents"
        return "$whole.$centsText"
    }

    fun formatOneDecimal(value: Double): String {
        val scaled = (value * 10.0).roundToInt()
        val whole = scaled / 10
        val tenth = kotlin.math.abs(scaled % 10)
        return "$whole.$tenth"
    }
}
