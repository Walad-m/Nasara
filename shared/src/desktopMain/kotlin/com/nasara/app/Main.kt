package com.nasara.app

import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.nasara.app.platform.createNasaraEngine
import com.nasara.app.ui.NasaraApp

fun main() = application {
    val windowState = rememberWindowState(
        size = DpSize(960.dp, 640.dp),
        position = WindowPosition.Aligned(Alignment.Center),
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "Nasara — Everyday Climate Sanctuary",
        state = windowState,
        resizable = true,
    ) {
        val engine = remember { createNasaraEngine() }
        NasaraApp(engine = engine)
    }
}
