package com.nasara.app.platform

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nasara.app.domain.PickedPhoto
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

actual fun createPlatformHttpClient(): HttpClient = HttpClient(CIO) {
    engine {
        requestTimeout = 8_000L
    }
}

private fun profileFile(): File {
    val home = System.getProperty("user.home").orEmpty().ifBlank { "." }
    val dir = File(home, ".nasara")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, "nasara_profile_v2.json")
}

actual fun loadSavedProfileJson(): String? = runCatching {
    val file = profileFile()
    if (file.exists() && file.isFile) file.readText(Charsets.UTF_8) else null
}.getOrNull()

actual fun saveProfileJson(json: String) {
    runCatching {
        val target = profileFile()
        val temp = File(target.parentFile, "nasara_profile_v2.json.tmp")
        temp.writeText(json, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            target.writeText(json, Charsets.UTF_8)
            temp.delete()
        }
    }
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun currentIsoDate(): String = LocalDate.now().toString()

actual fun currentIsoTimestamp(): String =
    DateTimeFormatter.ISO_INSTANT.format(Instant.now().atOffset(ZoneOffset.UTC))

actual fun exportTextReport(fileName: String, content: String): String = runCatching {
    val home = System.getProperty("user.home").orEmpty().ifBlank { "." }
    val exportDir = File(home, "NasaraExports")
    if (!exportDir.exists()) exportDir.mkdirs()
    val outFile = File(exportDir, fileName)
    outFile.writeText(content, Charsets.UTF_8)
    outFile.absolutePath
}.getOrElse { err -> "Could not write file: ${err.message}" }

actual fun pickProofImage(onResult: (PickedPhoto?) -> Unit) {
    val thread = Thread {
        val picked = runCatching {
            val dialog = FileDialog(null as Frame?, "Choose Eco-Habit Photo Proof", FileDialog.LOAD)
            dialog.setFilenameFilter { _, name ->
                val lower = name.lowercase()
                lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                    lower.endsWith(".png") || lower.endsWith(".webp")
            }
            dialog.isVisible = true
            val dir = dialog.directory
            val fileName = dialog.file
            dialog.dispose()
            if (dir != null && fileName != null) {
                val file = File(dir, fileName)
                if (file.exists() && file.isFile && file.length() <= 12L * 1024L * 1024L) {
                    PickedPhoto(fileName = file.name, bytes = file.readBytes())
                } else {
                    null
                }
            } else {
                null
            }
        }.getOrNull()
        onResult(picked)
    }
    thread.isDaemon = true
    thread.start()
}

actual fun startHardwareStepTracking(onStepsDetected: (Int) -> Unit): Boolean = false

actual fun stopHardwareStepTracking() {
    // Desktop uses live session pacing & manual step entry
}

private val desktopScrollbarStyle = ScrollbarStyle(
    minimalHeight = 40.dp,
    thickness = 8.dp,
    shape = RoundedCornerShape(4.dp),
    hoverDurationMillis = 250,
    unhoverColor = Color(0x5215181C),
    hoverColor = Color(0xAA0D6B46),
)

@Composable
actual fun PlatformVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier,
) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(scrollState),
        modifier = modifier,
        style = desktopScrollbarStyle,
    )
}

@Composable
actual fun PlatformLazyColumnScrollbar(
    listState: LazyListState,
    modifier: Modifier,
) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(listState),
        modifier = modifier,
        style = desktopScrollbarStyle,
    )
}
