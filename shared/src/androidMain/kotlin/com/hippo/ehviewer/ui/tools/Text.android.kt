package com.hippo.ehviewer.ui.tools

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle

actual val TextStyle.includeFontPadding: TextStyle
    @Composable
    get() = copy(platformStyle = PlatformTextStyle(includeFontPadding = true))
