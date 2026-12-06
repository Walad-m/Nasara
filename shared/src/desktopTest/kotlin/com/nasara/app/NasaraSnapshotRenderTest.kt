package com.nasara.app

import androidx.compose.ui.ImageComposeScene
import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.NasaraTab
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.platform.createPlatformHttpClient
import com.nasara.app.ui.NasaraRootContent
import com.nasara.app.ui.NasaraTheme
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class NasaraSnapshotRenderTest {

    @Test
    fun renderVisualSnapshotsAcrossDesktopAndMobileSizes() {
        val outDir = File("../docs/screenshots")
        if (!outDir.exists()) outDir.mkdirs()

        val engine = NasaraEngine(
            httpClient = createPlatformHttpClient(),
            persistEnabled = false,
            fetchRemoteOnStart = false,
        )
        val baseState = engine.uiState.value

        // 1. Default Windows Laptop Desktop Sanctuary (960x640)
        renderStateToPng(
            state = baseState.copy(activeTab = NasaraTab.SANCTUARY),
            width = 960,
            height = 640,
            outputFile = File(outDir, "sanctuary_desktop.png"),
        )

        // 2. Royal Canopy Stage 4 Showcase (960x640)
        val stage4State = baseState.copy(
            activeTab = NasaraTab.SANCTUARY,
            profile = baseState.profile.copy(currentTreeGrams = 3_950),
        )
        renderStateToPng(
            state = stage4State,
            width = 960,
            height = 640,
            outputFile = File(outDir, "sanctuary_royal_canopy.png"),
        )

        // 3. Community Forest & Quests Tab (960x640)
        renderStateToPng(
            state = baseState.copy(activeTab = NasaraTab.FOREST),
            width = 960,
            height = 640,
            outputFile = File(outDir, "forest_desktop.png"),
        )

        // 4. Vault & Certificates Tab (960x640)
        renderStateToPng(
            state = baseState.copy(activeTab = NasaraTab.VAULT),
            width = 960,
            height = 640,
            outputFile = File(outDir, "vault_desktop.png"),
        )

        // 5. Android Mobile Portrait Sanctuary (412x840)
        renderStateToPng(
            state = baseState.copy(activeTab = NasaraTab.SANCTUARY),
            width = 412,
            height = 840,
            outputFile = File(outDir, "sanctuary_mobile.png"),
        )

        assertTrue(File(outDir, "sanctuary_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "forest_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "vault_desktop.png").length() > 10_000L)
        assertTrue(File(outDir, "sanctuary_mobile.png").length() > 10_000L)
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
                    todayIso = "2026-12-06",
                    onSelectTab = {},
                    onCollectBubble = {},
                    onCollectAllBubbles = {},
                    onWaterOwnTree = {},
                    onLogQuickHabit = {},
                    onPickPhotoProof = {},
                    onClaimQuest = {},
                    onWaterMember = {},
                    onOpenCertificate = {},
                    onCloseCertificate = {},
                    onSaveApiConfig = {},
                    onExportReceipt = {},
                    onResetDemo = {},
                    onDismissBanner = {},
                    onSelectPhotoHabit = {},
                    onConfirmPhoto = {},
                    onCancelPhoto = {},
                )
            }
        }
        try {
            val image = scene.render(nanoTime = 1_500_000_000L)
            val data = image.encodeToData(EncodedImageFormat.PNG)
                ?: error("Failed to encode snapshot PNG for ${outputFile.name}")
            outputFile.writeBytes(data.bytes)
        } finally {
            scene.close()
        }
    }
}
