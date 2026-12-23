package com.hippo.ehviewer.ui.reader

import com.ehviewer.core.ui.util.IosSystemUiController
import com.hippo.ehviewer.ui.MainActivity
import eu.kanade.tachiyomi.ui.reader.setting.OrientationType
import platform.UIKit.UIInterfaceOrientationMaskAll
import platform.UIKit.UIInterfaceOrientationMaskLandscape
import platform.UIKit.UIInterfaceOrientationMaskLandscapeRight
import platform.UIKit.UIInterfaceOrientationMaskPortrait
import platform.UIKit.UIInterfaceOrientationMaskPortraitUpsideDown
import platform.UIKit.UIScreen

actual fun MainActivity.setOrientation(orientation: OrientationType?) {
    IosSystemUiController.supportedOrientations = when (orientation) {
        null, OrientationType.DEFAULT, OrientationType.FREE -> UIInterfaceOrientationMaskAll
        OrientationType.PORTRAIT, OrientationType.LOCKED_PORTRAIT -> UIInterfaceOrientationMaskPortrait
        OrientationType.LANDSCAPE -> UIInterfaceOrientationMaskLandscape
        OrientationType.LOCKED_LANDSCAPE -> UIInterfaceOrientationMaskLandscapeRight
        OrientationType.REVERSE_PORTRAIT -> UIInterfaceOrientationMaskPortraitUpsideDown
    }
}

private var systemBrightness: Double? = null

actual fun MainActivity.setCustomBrightnessValue(value: Int) {
    val screen = UIScreen.mainScreen
    if (value == 0) {
        systemBrightness?.let { screen.brightness = it }
        systemBrightness = null
    } else {
        if (systemBrightness == null) systemBrightness = screen.brightness
        screen.brightness = if (value > 0) value / 100.0 else 0.01
    }
}
