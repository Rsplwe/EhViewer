/*
 * Copyright 2016 Hippo Seven
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.hippo.ehviewer

import android.app.Application
import android.os.StrictMode
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.runtime.Composer
import androidx.compose.runtime.tooling.ComposeStackTraceMode
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.coroutineScope
import coil3.ComponentRegistry
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.request.allowRgb565
import com.ehviewer.core.util.isAtLeastO
import com.ehviewer.core.util.isAtLeastP
import com.ehviewer.core.util.isAtLeastS
import com.ehviewer.core.util.launchIO
import com.ehviewer.core.util.withUIContext
import com.hippo.ehviewer.coil.AnimatedWebPDecoder
import com.hippo.ehviewer.coil.CropBorderInterceptor
import com.hippo.ehviewer.coil.DetectBorderInterceptor
import com.hippo.ehviewer.coil.HardwareBitmapInterceptor
import com.hippo.ehviewer.coil.MapExtraInfoInterceptor
import com.hippo.ehviewer.coil.QrCodeInterceptor
import com.hippo.ehviewer.ktor.Cronet
import com.hippo.ehviewer.ktor.configureClient
import com.hippo.ehviewer.ktor.configureCommon
import com.hippo.ehviewer.ktor.isCronetAvailable
import com.hippo.ehviewer.shared.R
import com.hippo.ehviewer.util.CrashHandler
import com.hippo.ehviewer.util.OSUtils
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import logcat.AndroidLogcatLogger
import logcat.LogPriority
import logcat.LogcatLogger
import splitties.init.appCtx

private val lifecycle = ProcessLifecycleOwner.get().lifecycle
private val lifecycleScope = lifecycle.coroutineScope

abstract class AndroidApplication : Application() {
    override fun onCreate() = with(lifecycleScope) {
        // Initialize Settings on first access
        launchIO {
            val mode = Settings.theme.value
            if (!isAtLeastS) {
                withUIContext {
                    AppCompatDelegate.setDefaultNightMode(mode)
                }
            }
            LogcatLogger.loggers += AndroidLogcatLogger(LogPriority.VERBOSE)
            Settings.saveCrashLog.valueFlow().collect {
                if (it) {
                    LogcatLogger.install()
                } else {
                    LogcatLogger.uninstall()
                }
            }
        }
        CrashHandler.install()
        super.onCreate()
        System.loadLibrary("ehviewer")
        SingletonImageLoader.setSafe { EhApplication.newImageLoader(it) }
        EhApplication.start()
        launchIO { OSUtils.totalMemory }
        if (BuildConfig.DEBUG) {
            StrictMode.enableDefaults()
            Composer.setDiagnosticStackTraceMode(ComposeStackTraceMode.SourceInformation)
        } else {
            Composer.setDiagnosticStackTraceMode(ComposeStackTraceMode.Auto)
        }
    }
}

actual fun createPlatformHttpClient() = if (isCronetAvailable && Settings.enableCronet.value) {
    HttpClient(Cronet) {
        engine { configureClient(Settings.enableQuic.value) }
        configureCommon()
    }
} else {
    HttpClient(OkHttp) {
        engine { configureClient() }
        configureCommon()
    }
}

actual fun ComponentRegistry.Builder.addPlatformComponents() {
    if (isAtLeastO) {
        add(HardwareBitmapInterceptor)
    }
    add(CropBorderInterceptor)
    add(DetectBorderInterceptor)
    add(QrCodeInterceptor)
    add(MapExtraInfoInterceptor)
    add(AnimatedWebPDecoder.Factory)
    if (isAtLeastP) {
        add(AnimatedImageDecoder.Factory(false))
    } else {
        add(GifDecoder.Factory())
    }
}

actual fun ImageLoader.Builder.configurePlatform() {
    if (!isAtLeastO) allowRgb565(true)
    val drawable = AppCompatResources.getDrawable(appCtx, R.drawable.image_failed)
    if (drawable != null) error(drawable.asImage(true))
}
