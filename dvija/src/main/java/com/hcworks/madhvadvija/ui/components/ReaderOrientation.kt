package com.hcworks.madhvadvija.ui.components

import android.app.Activity
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Landscape only for content readers (stotra, mantra and ritual text). While [content] is on screen the activity
 * may rotate to landscape; when it leaves, the app returns to portrait. Use this on reader screens only.
 */
@Composable
fun LandscapeReader(content: @Composable () -> Unit) {
    val activity = LocalContext.current.findActivity()
    DisposableEffect(activity) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    content()
}

private fun android.content.Context.findActivity(): Activity? {
    var context: android.content.Context? = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}
