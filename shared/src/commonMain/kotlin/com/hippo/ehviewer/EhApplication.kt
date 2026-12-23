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

import coil3.ComponentRegistry
import coil3.EventListener
import coil3.ImageLoader
import coil3.network.ConnectivityChecker
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.serviceLoaderEnabled
import coil3.util.DebugLogger
import com.ehviewer.core.database.SearchDatabase
import com.ehviewer.core.database.roomDb
import com.ehviewer.core.files.cacheDir
import com.ehviewer.core.files.deleteContent
import com.ehviewer.core.ui.util.initSETConnection
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.LogPriority
import com.ehviewer.core.util.launchIO
import com.ehviewer.core.util.logcat
import com.hippo.ehviewer.client.EhTagDatabase
import com.hippo.ehviewer.coil.DownloadThumbInterceptor
import com.hippo.ehviewer.coil.MergeInterceptor
import com.hippo.ehviewer.dailycheck.checkDawn
import com.hippo.ehviewer.download.DownloadManager
import com.hippo.ehviewer.download.DownloadsFilterMode
import com.hippo.ehviewer.ktbuilder.diskCache
import com.hippo.ehviewer.ktbuilder.imageLoader
import com.hippo.ehviewer.ktor.configureCommon
import com.hippo.ehviewer.ui.keepNoMediaFileStatus
import com.hippo.ehviewer.ui.screen.detailCache
import com.hippo.ehviewer.ui.tools.dataStateFlow
import com.hippo.ehviewer.util.AppConfig
import com.hippo.ehviewer.util.FavouriteStatusRouter
import com.hippo.ehviewer.util.FileUtils
import io.ktor.client.HttpClient
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Process wide state and the part of the startup sequence that is common to all platforms.
 */
object EhApplication {
    @Volatile
    var initialized = false
        private set

    val ktorClient by lazy { createPlatformHttpClient() }

    val noRedirectKtorClient by lazy {
        HttpClient(ktorClient.engine) {
            configureCommon(redirect = false)
        }
    }

    val thumbCache by lazy {
        diskCache {
            directory(cacheDir / "thumb")
            maxSizeBytes(80L * 1024 * 1024)
        }
    }

    val searchDatabase by lazy { roomDb<SearchDatabase>("search_database.db") }

    context(scope: CoroutineScope)
    fun start() {
        initSETConnection()
        scope.launch {
            FavouriteStatusRouter.collect { info ->
                detailCache[info.gid]?.apply {
                    favoriteSlot = info.favoriteSlot
                    favoriteName = info.favoriteName
                    favoriteNote = info.favoriteNote
                }
            }
        }
        launchIO {
            EhTagDatabase.launchUpdate()
            @Suppress("UNUSED_EXPRESSION")
            launch { EhDB }
            launch { dataStateFlow.value }
            launch {
                if (DownloadManager.labelList.isNotEmpty() && Settings.downloadFilterMode !in Settings.snapshot()) {
                    Settings.downloadFilterMode.value = DownloadsFilterMode.CUSTOM.flag
                }
                initialized = true
                DownloadManager.readMetadataFromLocal()
            }
            launch {
                FileUtils.cleanupDirectory(AppConfig.externalCrashDir)
                FileUtils.cleanupDirectory(AppConfig.externalParseErrorDir)
            }
            launch { cleanupDownload() }
            if (Settings.requestNews.value) {
                launch { checkDawn() }
            }
        }
    }

    private suspend fun cleanupDownload() {
        runCatching {
            keepNoMediaFileStatus()
        }.onFailure {
            logcat(it)
        }
        runCatching {
            clearTempDir()
        }.onFailure {
            logcat(it)
        }
    }

    private fun clearTempDir() {
        AppConfig.tempDir.deleteContent()
        AppConfig.externalTempDir?.deleteContent()
    }

    fun newImageLoader(context: Context) = context.imageLoader {
        interceptorCoroutineContext(Dispatchers.Default)
        components {
            serviceLoaderEnabled(false)
            add(
                KtorNetworkFetcherFactory(
                    httpClient = { ktorClient },
                    connectivityChecker = { ConnectivityChecker.ONLINE },
                ),
            )
            add(MergeInterceptor)
            add(DownloadThumbInterceptor)
            addPlatformComponents()
        }
        diskCache { thumbCache }
        crossfade(300)
        configurePlatform()
        if (BuildConfig.DEBUG) {
            logger(DebugLogger())
        } else {
            eventListener(object : EventListener() {
                override fun onError(request: ImageRequest, result: ErrorResult) {
                    logcat("ImageLoader", LogPriority.ERROR) {
                        "🚨 Failed - ${request.data}\n${result.throwable.stackTraceToString()}"
                    }
                }
            })
        }
    }
}

expect fun createPlatformHttpClient(): HttpClient

expect fun ComponentRegistry.Builder.addPlatformComponents()

expect fun ImageLoader.Builder.configurePlatform()
