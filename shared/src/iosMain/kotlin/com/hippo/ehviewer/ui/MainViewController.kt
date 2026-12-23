package com.hippo.ehviewer.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.window.ComposeUIViewController
import coil3.SingletonImageLoader
import com.ehviewer.core.files.cacheDir
import com.ehviewer.core.files.deleteContent
import com.ehviewer.core.files.mkdirs
import com.ehviewer.core.ui.res.LocalContext
import com.ehviewer.core.ui.util.IosSystemUiController
import com.ehviewer.core.util.appCtx
import com.ehviewer.core.util.launchIO
import com.ehviewer.core.util.withUIContext
import com.hippo.ehviewer.BuildConfig
import com.hippo.ehviewer.EhApplication
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.util.CrashHandler
import com.hippo.ehviewer.util.applyTheme
import com.hippo.ehviewer.util.moveOrCopyTo
import com.hippo.ehviewer.util.restoreAppLanguage
import kotlin.experimental.ExperimentalNativeApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import okio.Path.Companion.toPath
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIViewController

private val appScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
private val activity = MainActivity()

/**
 * Must be called once before [mainViewController].
 */
@OptIn(ExperimentalNativeApi::class)
fun startApplication() = with(appScope) {
    BuildConfig.DEBUG = Platform.isDebugBinary
    BuildConfig.BUILD_TYPE = if (Platform.isDebugBinary) "debug" else "release"
    BuildConfig.APPLICATION_ID = NSBundle.mainBundle.bundleIdentifier.orEmpty()
    CrashHandler.install()
    restoreAppLanguage()
    SingletonImageLoader.setSafe { EhApplication.newImageLoader(appCtx) }
    EhApplication.start()
}

val systemUiController = IosSystemUiController

fun mainViewController(): UIViewController = ComposeUIViewController {
    CompositionLocalProvider(
        LocalContext provides activity,
        LocalMainActivity provides activity,
    ) {
        val isDark = isSystemInDarkTheme()
        LaunchedEffect(isDark) { systemUiController.statusBarDarkContentEnabled = !isDark }
        // Counterpart of the splash screen condition on Android
        val ready by produceState(EhApplication.initialized) {
            while (!EhApplication.initialized) delay(16)
            value = true
        }
        if (ready) {
            MD3Content {
                context(activity) {
                    MainScreen()
                }
            }
        }
    }
}.also {
    context(appScope) {
        launchIO {
            // Initialize Settings on first access
            val theme = Settings.theme.value
            withUIContext { applyTheme(theme) }
        }
    }
}

/**
 * Handles links and documents opened with this application.
 */
fun openUrl(url: NSURL) {
    if (url.fileURL) {
        val accessing = url.startAccessingSecurityScopedResource()
        try {
            val source = url.path!!.toPath()
            // The temporary directory is being cleared if the application was started by this
            val target = (cacheDir / "opened").apply { deleteContent() }.also { it.mkdirs() } / source.name
            source moveOrCopyTo target
            activity.handleRequest(ExternalRequest.OpenFile(target.toString()))
        } finally {
            if (accessing) url.stopAccessingSecurityScopedResource()
        }
    } else {
        // ehviewer://e-hentai.org/... opens the same page as https://e-hentai.org/...
        val link = url.absoluteString.orEmpty().replaceFirst("ehviewer://", "https://")
        activity.handleRequest(ExternalRequest.OpenUrl(link))
    }
}
