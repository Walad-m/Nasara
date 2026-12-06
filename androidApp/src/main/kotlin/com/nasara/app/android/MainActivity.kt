package com.nasara.app.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import com.nasara.app.domain.PickedPhoto
import com.nasara.app.platform.NasaraAndroidBridge
import com.nasara.app.platform.createNasaraEngine
import com.nasara.app.ui.NasaraApp

class MainActivity : ComponentActivity() {
    private var pendingPhotoCallback: ((PickedPhoto?) -> Unit)? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val callback = pendingPhotoCallback
        pendingPhotoCallback = null
        if (uri == null || callback == null) {
            callback?.invoke(null)
            return@registerForActivityResult
        }
        val bytes = runCatching {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "eco_proof.jpg"
        if (bytes != null && bytes.isNotEmpty()) {
            callback(PickedPhoto(fileName = name, bytes = bytes))
        } else {
            callback(null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NasaraAndroidBridge.appContext = applicationContext
        NasaraAndroidBridge.photoPickerLauncher = { callback ->
            pendingPhotoCallback = callback
            imagePicker.launch("image/*")
        }

        setContent {
            val engine = remember { createNasaraEngine() }
            NasaraApp(engine = engine)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        NasaraAndroidBridge.photoPickerLauncher = null
    }
}
