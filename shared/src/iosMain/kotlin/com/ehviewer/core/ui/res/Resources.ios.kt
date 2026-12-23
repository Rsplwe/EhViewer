package com.ehviewer.core.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import coil3.PlatformContext
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.appCtx
import dev.icerock.moko.resources.desc.StringDesc

@Composable
actual fun currentScreenConfig() = with(LocalDensity.current) {
    val size = LocalWindowInfo.current.containerSize
    ScreenConfig(
        smallestWidthDp = minOf(size.width, size.height).toDp().value.toInt(),
        isLandscape = size.width > size.height,
        isTelevision = false,
    )
}

actual val isAdvancedBlendModeSupported = true

actual fun StringDesc.resolve(context: Context) = localized()

actual val LocalContext = staticCompositionLocalOf { appCtx }

actual val Context.platformContext: PlatformContext
    get() = PlatformContext.INSTANCE
