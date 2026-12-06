package com.nasara.app

import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.PacingCheckResult
import com.nasara.app.domain.PhotoProofAnalyzer
import com.nasara.app.domain.PickedPhoto
import com.nasara.app.domain.RewardCatalogId
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.Sha256Engine
import com.nasara.app.platform.createPlatformHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class NasaraEngineTest {

    @Test
    fun sha256MatchesNistFips180Vectors() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            Sha256Engine.sha256Hex(""),
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            Sha256Engine.sha256Hex("abc"),
        )
    }

    @Test
    fun scientificEngineCalculatesQuantityAndPhotoBonus() {
        val base = ScientificCarbonEngine.estimateLocal(HabitId.PUBLIC_TRANSIT, quantity = 10.0)
        assertEquals(950, base.gramsCo2)
        assertEquals(200, base.pointsEarned)

        val verified = ScientificCarbonEngine.estimateLocal(
            HabitId.CLEAN_COOKING,
            quantity = 1.0,
            photoVerified = true,
        )
        assertEquals(1750, verified.gramsCo2)
        assertEquals(188, verified.pointsEarned)

        val capped = ScientificCarbonEngine.checkDailyPacing(
            HabitId.AIR_DRY_LAUNDRY,
            mapOf(HabitId.AIR_DRY_LAUNDRY.name to HabitId.AIR_DRY_LAUNDRY.dailyCap),
        )
        assertIs<PacingCheckResult.DailyLimitReached>(capped)
    }

    @Test
    fun hashChainDetectsTampering() {
        val first = ScientificCarbonEngine.sealActivity(
            id = "A1",
            title = "Walk",
            detailSummary = "3 km",
            habitId = HabitId.WALK_OR_CYCLE,
            gramsCo2 = 510,
            pointsEarned = 105,
            moneySavedUsd = 0.66,
            timestampIso = "2026-12-06T12:00:00Z",
            dateIso = "2026-12-06",
            factorSource = "DEFRA",
            factorMethodology = "DEFRA 2025",
            photoProofHash = null,
            prevChainHash = ScientificCarbonEngine.GENESIS_HASH,
        )
        val second = ScientificCarbonEngine.sealActivity(
            id = "A2",
            title = "Transit",
            detailSummary = "8 km",
            habitId = HabitId.PUBLIC_TRANSIT,
            gramsCo2 = 760,
            pointsEarned = 160,
            moneySavedUsd = 1.44,
            timestampIso = "2026-12-06T12:15:00Z",
            dateIso = "2026-12-06",
            factorSource = "DEFRA",
            factorMethodology = "DEFRA 2025",
            photoProofHash = null,
            prevChainHash = first.chainHash,
        )

        assertTrue(ScientificCarbonEngine.verifyActivityChain(listOf(second, first)))
        assertFalse(ScientificCarbonEngine.verifyActivityChain(listOf(second, first.copy(pointsEarned = 9999))))
    }

    @Test
    fun photoAnalyzerInspectsMagicHeader() {
        val samplePng = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
        )
        val inspection = PhotoProofAnalyzer.inspect("my_bike_ride.png", samplePng)
        assertTrue(inspection.isValidImage)
        assertEquals("PNG", inspection.formatLabel)
        assertEquals(HabitId.WALK_OR_CYCLE, inspection.suggestedHabit)
    }

    @Test
    fun endToEndRecordScoreAndRedeemFlowWorks() {
        val engine = NasaraEngine(
            httpClient = createPlatformHttpClient(),
            persistEnabled = false,
            fetchRemoteOnStart = false,
        )
        val initialPoints = engine.uiState.value.profile.availablePoints
        val initialSteps = engine.uiState.value.profile.todaySteps

        // 1. Record a Walk session
        engine.addManualSteps(2_500)
        engine.finishAndSaveWalkSession()
        val afterWalk = engine.uiState.value.profile
        assertEquals(initialSteps + 2_500, afterWalk.todaySteps)
        assertTrue(afterWalk.availablePoints > initialPoints)
        assertTrue(engine.uiState.value.chainIntegrityValid)

        // 2. Record a Transit commute
        val ptsBeforeTransit = afterWalk.availablePoints
        engine.recordTransitTrip(distanceKm = 10, transitType = "Bus")
        assertEquals(ptsBeforeTransit + 200, engine.uiState.value.profile.availablePoints)

        // 3. Record a Home recycling action
        val ptsBeforeHome = engine.uiState.value.profile.availablePoints
        engine.recordHomeAction(HabitId.SORTED_RECYCLING, quantity = 2)
        assertEquals(ptsBeforeHome + 320, engine.uiState.value.profile.availablePoints)

        // 4. Submit Photo Proof (+25% bonus)
        val jpeg = byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(),
            0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01, 0x01, 0x01, 0x00, 0x48,
        )
        engine.onPhotoPicked(PickedPhoto("clean_stove.jpg", jpeg))
        engine.submitPendingPhotoProof()
        assertTrue(engine.uiState.value.profile.activities.first().photoProofHash != null)

        // 5. Redeem a real Tree reward with earned points
        val ptsBeforeRedeem = engine.uiState.value.profile.availablePoints
        val rewardsBefore = engine.uiState.value.profile.redeemedRewards.size
        engine.redeemReward(RewardCatalogId.PLANT_REAL_TREE)

        val afterRedeem = engine.uiState.value.profile
        assertEquals(ptsBeforeRedeem - RewardCatalogId.PLANT_REAL_TREE.pointsCost, afterRedeem.availablePoints)
        assertEquals(rewardsBefore + 1, afterRedeem.redeemedRewards.size)
        assertTrue(afterRedeem.redeemedRewards.first().claimCode.startsWith("NSR-TREE-"))
        assertTrue(engine.uiState.value.chainIntegrityValid)
    }
}
