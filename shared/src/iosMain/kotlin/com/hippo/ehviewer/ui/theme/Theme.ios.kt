package com.hippo.ehviewer.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable

@Composable
actual fun platformColorScheme(useDarkTheme: Boolean, amoled: Boolean): ColorScheme = if (useDarkTheme) {
    darkColorScheme().amoled(amoled)
} else {
    expressiveLightColorScheme()
}
