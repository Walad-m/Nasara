package com.nasara.app.domain

import kotlin.math.roundToInt

data class CarbonEstimate(
    val gramsCo2: Int,
    val moneySavedUsd: Double,
    val xpReward: Int,
    val factorSource: String,
    val factorMethodology: String,
    val modeLabel: String,
)

sealed interface PacingCheckResult {
    data object Allowed : PacingCheckResult
    data class DailyLimitReached(val friendlyMessage: String) : PacingCheckResult
}

/**
 * Peer-reviewed scientific carbon engine + silent anti-abuse realism guard + hash-chain sealer.
 * Runs invisibly behind Nasara's simple 1-tap gamified surface.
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
                friendlyMessage = "Your tree is nourished for \"${habit.shortTitle}\" today (${habit.dailyCap}/${habit.dailyCap}). Try another green habit!",
            )
        }
        return PacingCheckResult.Allowed
    }

    fun estimateLocal(
        habit: HabitId,
        photoVerified: Boolean = false,
    ): CarbonEstimate {
        val multiplier = if (photoVerified) 1.25 else 1.0
        val grams = (habit.baseGramsCo2 * multiplier).roundToInt()
        val xp = (habit.xpReward * multiplier).roundToInt()
        return CarbonEstimate(
            gramsCo2 = grams,
            moneySavedUsd = habit.estimatedMoneySavedUsd,
            xpReward = xp,
            factorSource = if (photoVerified) "${habit.factorCode} (+25% Photo)" else habit.factorCode,
            factorMethodology = habit.methodology,
            modeLabel = if (photoVerified) "Scientific Engine · Photo Verified" else "Scientific Engine (DEFRA / IPCC)",
        )
    }

    fun sealReceipt(
        id: String,
        title: String,
        habitId: HabitId?,
        gramsCo2: Int,
        moneySavedUsd: Double,
        timestampIso: String,
        factorSource: String,
        factorMethodology: String,
        photoProofHash: String?,
        prevChainHash: String,
        modeLabel: String,
    ): EcoReceipt {
        val canonicalPayload = buildString {
            append(id).append('|')
            append(title).append('|')
            append(habitId?.name ?: "BONUS").append('|')
            append(gramsCo2).append('|')
            append((moneySavedUsd * 100.0).roundToInt()).append('|')
            append(timestampIso).append('|')
            append(factorSource).append('|')
            append(photoProofHash ?: "NONE").append('|')
            append(prevChainHash)
        }
        val hash = Sha256Engine.sha256Hex(canonicalPayload)
        return EcoReceipt(
            id = id,
            title = title,
            habitId = habitId,
            gramsCo2 = gramsCo2,
            moneySavedUsd = moneySavedUsd,
            timestampIso = timestampIso,
            factorSource = factorSource,
            factorMethodology = factorMethodology,
            photoProofHash = photoProofHash,
            prevChainHash = prevChainHash,
            chainHash = hash,
            modeLabel = modeLabel,
        )
    }

    /**
     * Verifies the complete SHA-256 hash chain from oldest entry to newest.
     * Note: receipts in state are stored newest-first for UI display, so verification walks reversed().
     */
    fun verifyReceiptChain(receiptsNewestFirst: List<EcoReceipt>): Boolean {
        if (receiptsNewestFirst.isEmpty()) return true
        var expectedPrev = GENESIS_HASH
        for (receipt in receiptsNewestFirst.asReversed()) {
            if (receipt.prevChainHash != expectedPrev) return false
            val recomputed = sealReceipt(
                id = receipt.id,
                title = receipt.title,
                habitId = receipt.habitId,
                gramsCo2 = receipt.gramsCo2,
                moneySavedUsd = receipt.moneySavedUsd,
                timestampIso = receipt.timestampIso,
                factorSource = receipt.factorSource,
                factorMethodology = receipt.factorMethodology,
                photoProofHash = receipt.photoProofHash,
                prevChainHash = receipt.prevChainHash,
                modeLabel = receipt.modeLabel,
            ).chainHash
            if (recomputed != receipt.chainHash) return false
            expectedPrev = receipt.chainHash
        }
        return true
    }

    fun formatGramsCompact(grams: Int): String = when {
        grams >= 1_000_000 -> "${formatTwoDecimals(grams / 1_000_000.0)} t"
        grams >= 1_000 -> "${formatTwoDecimals(grams / 1_000.0)} kg"
        else -> "$grams g"
    }

    fun formatUsd(amount: Double): String = "$${formatTwoDecimals(amount)}"

    fun formatTwoDecimals(value: Double): String {
        val scaled = (value * 100.0).roundToInt()
        val whole = scaled / 100
        val cents = kotlin.math.abs(scaled % 100)
        val centsText = if (cents < 10) "0$cents" else "$cents"
        return "$whole.$centsText"
    }
}
