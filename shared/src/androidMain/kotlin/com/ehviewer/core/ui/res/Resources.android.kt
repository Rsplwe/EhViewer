package com.ehviewer.core.ui.res

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import coil3.PlatformContext
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.isAtLeastP
import dev.icerock.moko.resources.desc.StringDesc

@Composable
actual fun currentScreenConfig() = with(LocalConfiguration.current) {
    ScreenConfig(
        smallestWidthDp = smallestScreenWidthDp,
        isLandscape = orientation == Configuration.ORIENTATION_LANDSCAPE,
        isTelevision = uiMode and Configuration.UI_MODE_TYPE_MASK == Configuration.UI_MODE_TYPE_TELEVISION,
    )
}

actual val isAdvancedBlendModeSupported = isAtLeastP

actual fun StringDesc.resolve(context: Context) = toString(context)

actual val LocalContext
    get() = androidx.compose.ui.platform.LocalContext

actual val Context.platformContext: PlatformContext
    get() = this
