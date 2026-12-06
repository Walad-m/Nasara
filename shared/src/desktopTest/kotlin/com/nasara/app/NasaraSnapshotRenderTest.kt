package com.nasara.app

import androidx.compose.ui.ImageComposeScene
import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.ActiveWalkSession
import com.nasara.app.domain.NasaraTab
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.TrackMode
import com.nasara.app.platform.createPlatformHttpClient
import com.nasara.app.ui.NasaraRootContent
import com.nasara.app.ui.NasaraTheme
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class NasaraSnapshotRenderTest {

    @Test
    fun renderAllFourFocusedScreensAcrossDesktopAndMobile() {
        val outDir = File("../docs/screenshots")
        if (!outDir.exists()) outDir.mkdirs()

        val engine = NasaraEngine(
            httpClient = createPlatformHttpClient(),
            persistEnabled = false,
            fetchRemoteOnStart = false,
        )
        val base = engine.uiState.value

        // 1. Home Screen (Desktop 960x640)
        renderStateToPng(
            state = base.copy(activeTab = NasaraTab.HOME),
            width = 960,
            height = 640,
            outputFile = File(outDir, "home_desktop.png"),
        )

        // 2. Track Screen — Active Walk Session (Desktop 960x640)
        renderStateToPng(
            state = base.copy(
                activeTab = NasaraTab.TRACK,
                activeTrackMode = TrackMode.WALK_BIKE,
                walkSession = ActiveWalkSession(
                    isRunning = true,
                    elapsedSeconds = 1140,
                    steps = 2_480,
                    isCycling = false,
                ),
            ),
            width = 960,
            height = 640,
            outputFile = File(outDir, "track_desktop.png"),
        )

        // 3. Rewards Store Screen (Desktop 960x640)
        renderStateToPng(
            state = base.copy(activeTab = NasaraTab.REWARDS),
            width = 960,
            height = 640,
            outputFile = File(outDir, "rewards_desktop.png"),
        )

        // 4. Profile & History Screen (Desktop 960x640)
        renderStateToPng(
            state = base.copy(activeTab = NasaraTab.PROFILE),
            width = 960,
            height = 640,
            outputFile = File(outDir, "profile_desktop.png"),
        )

        // 5. Android Mobile Portrait Home (412x840)
        renderStateToPng(
            state = base.copy(activeTab = NasaraTab.HOME),
            width = 412,
            height = 840,
            outputFile = File(outDir, "home_mobile.png"),
        )

        assertTrue(File(outDir, "home_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "track_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "rewards_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "profile_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "home_mobile.png").length() > 10_000L)
    }

    private fun renderStateToPng(
        state: NasaraUiState,
        width: Int,
        height: Int,
        outputFile: File,
    ) {
        val scene = ImageComposeScene(width = width, height = height) {
            NasaraTheme {
                NasaraRootContent(
                    uiState = state,
                    onSelectTab = {},
                    onOpenTrackMode = {},
                    onSelectTrackMode = {},
                    onSetWalkOrCycle = {},
                    onStartWalk = {},
                    onPauseWalk = {},
                    onAddManualSteps = {},
                    onDiscardWalk = {},
                    onFinishWalk = {},
                    onRecordTransit = { _, _ -> },
                    onRecordHomeAction = { _, _ -> },
                    onPickPhoto = {},
                    onSelectPhotoHabit = {},
                    onSubmitPhoto = {},
                    onClearPhoto = {},
                    onRedeemReward = {},
                    onOpenRewardDetail = {},
                    onCloseRewardDetail = {},
                    onSaveApiConfig = {},
                    onExportReceipt = {},
                    onResetDemo = {},
                    onDismissBanner = {},
                )
            }
        }
        try {
            val image = scene.render(nanoTime = 1_500_000_000L)
            val data = image.encodeToData(EncodedImageFormat.PNG)
                ?: error("Failed to encode PNG for ${outputFile.name}")
            outputFile.writeBytes(data.bytes)
        } finally {
            scene.close()
        }
    }
}
