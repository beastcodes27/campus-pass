package com.example.campuspass.ui.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * Turns the screen to full brightness while the calling composable is on screen, so a
 * gate scanner can read the QR code, and restores the previous value when it leaves.
 *
 * This changes only THIS app's window, not the phone's system brightness setting,
 * so it needs no permission and can't leave the phone stuck at full brightness.
 */
@Composable
fun FullScreenBrightness() {
    if (LocalInspectionMode.current) return // nothing to change in Android Studio previews
    val activity = LocalContext.current.findActivity() ?: return

    DisposableEffect(activity) {
        val window = activity.window
        val previous = window.attributes.screenBrightness // usually -1 = "follow the system"

        window.attributes = window.attributes.apply {
            screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
        }

        onDispose {
            window.attributes = window.attributes.apply { screenBrightness = previous }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
