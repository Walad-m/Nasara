package com.nasara.app.platform

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.PickedPhoto
import io.ktor.client.HttpClient

expect fun createPlatformHttpClient(): HttpClient

expect fun loadSavedProfileJson(): String?

expect fun saveProfileJson(json: String)

expect fun currentEpochMillis(): Long

expect fun currentIsoDate(): String

expect fun currentIsoTimestamp(): String

expect fun exportTextReport(fileName: String, content: String): String

expect fun pickProofImage(onResult: (PickedPhoto?) -> Unit)

/**
 * Starts listening to real hardware step sensors when available (Android TYPE_STEP_DETECTOR).
 * Returns true if a real hardware sensor is actively reporting steps; false falls back to live timer pacing.
 */
expect fun startHardwareStepTracking(onStepsDetected: (Int) -> Unit): Boolean

expect fun stopHardwareStepTracking()

@Composable
expect fun PlatformVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
)

@Composable
expect fun PlatformLazyColumnScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
)

/**
 * Factory hosted inside :shared so :androidApp never imports transitive Ktor types under AGP 9.
 */
fun createNasaraEngine(): NasaraEngine = NasaraEngine(httpClient = createPlatformHttpClient())
