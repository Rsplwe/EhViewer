package com.hippo.ehviewer.ui.reader

import android.content.pm.ActivityInfo
import android.view.WindowManager
import com.hippo.ehviewer.ui.MainActivity
import eu.kanade.tachiyomi.ui.reader.setting.OrientationType

private val OrientationType.flag
    get() = when (this) {
        OrientationType.DEFAULT, OrientationType.FREE -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        OrientationType.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        OrientationType.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        OrientationType.LOCKED_PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        OrientationType.LOCKED_LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        OrientationType.REVERSE_PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
    }

actual fun MainActivity.setOrientation(orientation: OrientationType?) {
    // The activity doesn't declare any orientation in the manifest
    val flag = orientation?.flag ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    if (flag != requestedOrientation) {
        requestedOrientation = flag
    }
}

actual fun MainActivity.setCustomBrightnessValue(value: Int) {
    val readerBrightness = when {
        value > 0 -> value / 100f
        value < 0 -> 0.01f
        else -> WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
    window.attributes = window.attributes.apply { screenBrightness = readerBrightness }
}
