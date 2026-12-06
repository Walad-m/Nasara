package com.nasara.app.platform

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.content.FileProvider
import com.nasara.app.domain.PickedPhoto
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object NasaraAndroidBridge {
    @Volatile
    var appContext: Context? = null

    @Volatile
    var photoPickerLauncher: (((PickedPhoto?) -> Unit) -> Unit)? = null
}

private var activeSensorManager: SensorManager? = null
private var activeStepListener: SensorEventListener? = null

actual fun createPlatformHttpClient(): HttpClient = HttpClient(OkHttp) {
    engine {
        config {
            connectTimeout(6, TimeUnit.SECONDS)
            readTimeout(8, TimeUnit.SECONDS)
        }
    }
}

private fun androidProfileFile(): File? {
    val ctx = NasaraAndroidBridge.appContext ?: return null
    return File(ctx.filesDir, "nasara_profile_v2.json")
}

actual fun loadSavedProfileJson(): String? = runCatching {
    val file = androidProfileFile() ?: return null
    if (file.exists() && file.isFile) file.readText(Charsets.UTF_8) else null
}.getOrNull()

actual fun saveProfileJson(json: String) {
    runCatching {
        val target = androidProfileFile() ?: return
        val temp = File(target.parentFile, "nasara_profile_v2.json.tmp")
        temp.writeText(json, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            target.writeText(json, Charsets.UTF_8)
            temp.delete()
        }
    }
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun currentIsoDate(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return fmt.format(Date())
}

actual fun currentIsoTimestamp(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(Date())
}

actual fun exportTextReport(fileName: String, content: String): String {
    val ctx = NasaraAndroidBridge.appContext ?: return "Saved in memory"
    return runCatching {
        val outFile = File(ctx.cacheDir, fileName)
        outFile.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Nasara Impact Receipt")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(Intent.createChooser(shareIntent, "Share Nasara Impact Receipt").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
        outFile.name
    }.getOrElse { err -> "Export failed: ${err.message}" }
}

actual fun pickProofImage(onResult: (PickedPhoto?) -> Unit) {
    val launcher = NasaraAndroidBridge.photoPickerLauncher
    if (launcher != null) {
        launcher(onResult)
    } else {
        onResult(null)
    }
}

actual fun startHardwareStepTracking(onStepsDetected: (Int) -> Unit): Boolean {
    stopHardwareStepTracking()
    val ctx = NasaraAndroidBridge.appContext ?: return false
    return runCatching {
        val manager = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return@runCatching false
        val stepDetector = manager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR) ?: return@runCatching false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val count = event?.values?.size ?: 0
                if (count > 0) onStepsDetected(count)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val registered = manager.registerListener(listener, stepDetector, SensorManager.SENSOR_DELAY_UI)
        if (registered) {
            activeSensorManager = manager
            activeStepListener = listener
        }
        registered
    }.getOrDefault(false)
}

actual fun stopHardwareStepTracking() {
    runCatching {
        activeStepListener?.let { listener ->
            activeSensorManager?.unregisterListener(listener)
        }
    }
    activeSensorManager = null
    activeStepListener = null
}

@Composable
actual fun PlatformVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier,
) {
    // Android uses native overscroll and touch fling scrolling
}

@Composable
actual fun PlatformLazyColumnScrollbar(
    listState: LazyListState,
    modifier: Modifier,
) {
    // Android uses native overscroll and touch fling scrolling
}
