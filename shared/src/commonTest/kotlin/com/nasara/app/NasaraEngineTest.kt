package com.nasara.app

import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.BadgeId
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.PacingCheckResult
import com.nasara.app.domain.PhotoProofAnalyzer
import com.nasara.app.domain.PickedPhoto
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.Sha256Engine
import com.nasara.app.domain.TreeStage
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
    fun scientificEngineAppliesPhotoBonusAndDailyPacingCap() {
        val base = ScientificCarbonEngine.estimateLocal(HabitId.WALK_OR_CYCLE, photoVerified = false)
        val verified = ScientificCarbonEngine.estimateLocal(HabitId.WALK_OR_CYCLE, photoVerified = true)
        assertEquals(510, base.gramsCo2)
        assertEquals(638, verified.gramsCo2)

        val allowed = ScientificCarbonEngine.checkDailyPacing(
            HabitId.AIR_DRY_LAUNDRY,
            mapOf(HabitId.AIR_DRY_LAUNDRY.name to 1),
        )
        assertIs<PacingCheckResult.Allowed>(allowed)

        val capped = ScientificCarbonEngine.checkDailyPacing(
            HabitId.AIR_DRY_LAUNDRY,
            mapOf(HabitId.AIR_DRY_LAUNDRY.name to HabitId.AIR_DRY_LAUNDRY.dailyCap),
        )
        assertIs<PacingCheckResult.DailyLimitReached>(capped)
    }

    @Test
    fun hashChainDetectsTampering() {
        val first = ScientificCarbonEngine.sealReceipt(
            id = "R1",
            title = "Walk",
            habitId = HabitId.WALK_OR_CYCLE,
            gramsCo2 = 510,
            moneySavedUsd = 0.65,
            timestampIso = "2026-12-06T12:00:00Z",
            factorSource = "DEFRA",
            factorMethodology = "DEFRA 2025",
            photoProofHash = null,
            prevChainHash = ScientificCarbonEngine.GENESIS_HASH,
            modeLabel = "Local",
        )
        val second = ScientificCarbonEngine.sealReceipt(
            id = "R2",
            title = "Recycle",
            habitId = HabitId.SORTED_RECYCLING,
            gramsCo2 = 2250,
            moneySavedUsd = 0.45,
            timestampIso = "2026-12-06T12:05:00Z",
            factorSource = "EPA",
            factorMethodology = "EPA WARM",
            photoProofHash = null,
            prevChainHash = first.chainHash,
            modeLabel = "Local",
        )
        // Stored newest-first
        assertTrue(ScientificCarbonEngine.verifyReceiptChain(listOf(second, first)))

        // Tamper grams on older entry -> chain verification MUST fail
        val tamperedFirst = first.copy(gramsCo2 = 9999)
        assertFalse(ScientificCarbonEngine.verifyReceiptChain(listOf(second, tamperedFirst)))
    }

    @Test
    fun photoAnalyzerDetectsPngHeaderAndInfersHabit() {
        val fakePng = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
        )
        val inspection = PhotoProofAnalyzer.inspect("morning_solar_panel.png", fakePng)
        assertTrue(inspection.isValidImage)
        assertEquals("PNG", inspection.formatLabel)
        assertEquals(HabitId.SOLAR_OR_UNPLUG, inspection.suggestedHabit)
        assertEquals(64, inspection.sha256Hex.length)
    }

    @Test
    fun endToEndGamificationLoopGraduatesTreeAndMintsCertificate() {
        val engine = NasaraEngine(
            httpClient = createPlatformHttpClient(),
            persistEnabled = false,
            fetchRemoteOnStart = false,
        )
        val initial = engine.uiState.value.profile
        assertTrue(initial.floatingBubbles.isNotEmpty(), "Welcome state should have tappable bubbles ready")
        assertTrue(engine.uiState.value.chainIntegrityValid)

        // Collect starter bubbles
        engine.collectAllBubbles()
        assertEquals(0, engine.uiState.value.profile.floatingBubbles.size)

        // Log high-impact habits and collect bubbles until tree graduates past 5,000 g
        val certsBefore = engine.uiState.value.profile.certificates.size
        engine.logQuickHabit(HabitId.SORTED_RECYCLING) // +2,250 g
        engine.logQuickHabit(HabitId.AIR_DRY_LAUNDRY) // +1,800 g
        engine.collectAllBubbles()

        val afterGraduation = engine.uiState.value.profile
        assertEquals(certsBefore + 1, afterGraduation.certificates.size)
        assertTrue(BadgeId.TREE_PLANTER in afterGraduation.unlockedBadges)
        assertTrue(afterGraduation.currentTreeGrams < TreeStage.TREE_MATURITY_GRAMS)
        assertTrue(engine.uiState.value.chainIntegrityValid)

        // Verify photo proof flow drops a verified golden bubble and unlocks PHOTO_WITNESS badge
        val sampleJpeg = byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(),
            0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01, 0x01, 0x01, 0x00, 0x48,
        )
        engine.onPhotoPicked(PickedPhoto("clean_stove.jpg", sampleJpeg))
        engine.confirmPendingPhotoProof()
        val withPhoto = engine.uiState.value.profile
        assertTrue(BadgeId.PHOTO_WITNESS in withPhoto.unlockedBadges)
        assertTrue(withPhoto.floatingBubbles.any { it.isPhotoVerified })

        // Verify co-op neighbour watering unlocks Shared Shade badge & completes community quest
        val neighbourId = withPhoto.communityMembers.first { !it.isCurrentUser }.id
        engine.waterCommunityMember(neighbourId)
        val afterWater = engine.uiState.value.profile
        assertTrue(BadgeId.NEIGHBOR_CARE in afterWater.unlockedBadges)
        val communityQuest = afterWater.quests.first { it.id == "quest_community" }
        assertTrue(communityQuest.isCompleted)
        engine.claimQuest("quest_community")
        assertTrue(engine.uiState.value.profile.quests.first { it.id == "quest_community" }.claimed)
    }
}
