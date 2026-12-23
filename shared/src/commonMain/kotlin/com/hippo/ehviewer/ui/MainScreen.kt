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
package com.hippo.ehviewer.ui

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberDrawerState2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.compose.rememberNavController
import com.ehviewer.core.files.isDirectory
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.LocalSideSheetState
import com.ehviewer.core.ui.component.MutableSideSheet
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.filled.Subscriptions
import com.ehviewer.core.ui.res.stringResource
import com.ehviewer.core.ui.util.LocalSnackBarFabPadding
import com.ehviewer.core.ui.util.LocalWindowSizeClass
import com.ehviewer.core.util.withIOContext
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.data.ListUrlBuilder
import com.hippo.ehviewer.client.parser.GalleryDetailUrlParser
import com.hippo.ehviewer.client.parser.GalleryPageUrlParser
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.download.downloadLocation
import com.hippo.ehviewer.resources.Res
import com.hippo.ehviewer.resources.sadpanda_low_poly
import com.hippo.ehviewer.ui.destinations.AllDestinations
import com.hippo.ehviewer.ui.destinations.DownloadScreenDestination
import com.hippo.ehviewer.ui.destinations.DownloadsScreenDestination
import com.hippo.ehviewer.ui.destinations.FavouritesScreenDestination
import com.hippo.ehviewer.ui.destinations.HistoryScreenDestination
import com.hippo.ehviewer.ui.destinations.HomePageScreenDestination
import com.hippo.ehviewer.ui.destinations.ProgressScreenDestination
import com.hippo.ehviewer.ui.destinations.SettingsScreenDestination
import com.hippo.ehviewer.ui.destinations.SignInScreenDestination
import com.hippo.ehviewer.ui.destinations.SubscriptionScreenDestination
import com.hippo.ehviewer.ui.destinations.ToplistScreenDestination
import com.hippo.ehviewer.ui.destinations.WhatshotScreenDestination
import com.hippo.ehviewer.ui.navigation.DestinationsNavHost
import com.hippo.ehviewer.ui.navigation.DirectionDestination
import com.hippo.ehviewer.ui.navigation.currentDestinationAsState
import com.hippo.ehviewer.ui.navigation.rememberDestinationsNavigator
import com.hippo.ehviewer.ui.screen.asDst
import com.hippo.ehviewer.ui.screen.asDstWith
import com.hippo.ehviewer.ui.screen.navWithUrl
import com.hippo.ehviewer.ui.settings.showNewVersion
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.ui.tools.awaitInputText
import com.hippo.ehviewer.updater.AppUpdater
import com.hippo.ehviewer.util.AppConfig
import com.hippo.ehviewer.util.addTextToClipboard
import com.hippo.ehviewer.util.calculateFraction
import com.hippo.ehviewer.util.canOpenInternetSettings
import com.hippo.ehviewer.util.displayString
import com.hippo.ehviewer.util.getUrlFromClipboard
import com.hippo.ehviewer.util.isActiveNetworkMetered
import com.hippo.ehviewer.util.isNetworkAvailable
import com.hippo.ehviewer.util.openInternetSettings
import com.hippo.ehviewer.util.sha1
import dev.icerock.moko.resources.StringResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import moe.tarsin.coroutines.runSuspendCatching
import moe.tarsin.string
import org.jetbrains.compose.resources.painterResource

private val navItems = arrayOf<Triple<DirectionDestination, StringResource, ImageVector>>(
    Triple(HomePageScreenDestination, R.string.homepage, Icons.Default.Home),
    Triple(SubscriptionScreenDestination, R.string.subscription, EhIcons.Default.Subscriptions),
    Triple(WhatshotScreenDestination, R.string.whats_hot, Icons.Default.Whatshot),
    Triple(ToplistScreenDestination, R.string.toplist, Icons.Default.FormatListNumbered),
    Triple(FavouritesScreenDestination, R.string.favourite, Icons.Default.Favorite),
    Triple(HistoryScreenDestination, R.string.history, Icons.Default.History),
    Triple(DownloadsScreenDestination, R.string.downloads, Icons.Default.Download),
    Triple(SettingsScreenDestination, R.string.settings, Icons.Default.Settings),
)

@Composable
context(activity: MainActivity, _: DialogState)
fun MainScreen() {
    val navDrawerState = rememberDrawerState(DrawerValue.Closed)
    val sideSheetState = rememberDrawerState2(DrawerValue.Closed)
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val navigator = navController.rememberDestinationsNavigator()
    fun closeDrawer(callback: () -> Unit = {}) = scope.launch {
        navDrawerState.close()
        callback()
    }

    suspend fun checkDownloadLocation() {
        val valid = withIOContext { downloadLocation.isDirectory }
        if (!valid) {
            awaitConfirmationOrCancel(
                confirmText = R.string.open_settings,
                title = R.string.waring,
                showCancelButton = false,
            ) {
                Text(
                    text = stringResource(id = R.string.invalid_download_location),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            navigator.navigate(DownloadScreenDestination)
        }
    }

    val needSignIn by Settings.needSignIn.collectAsState()
    // Access to the network may have been granted since the application was started
    val hasNetwork = remember(needSignIn) { isNetworkAvailable }
    if (!AppConfig.isBenchmark) {
        val noNetwork = stringResource(R.string.no_network)
        LaunchedEffect(Unit) {
            runCatching { checkDownloadLocation() }
            runCatching { activity.checkAppLinkVerify() }
            if (hasNetwork) {
                runSuspendCatching {
                    withIOContext {
                        AppUpdater.checkForUpdate()?.let { showNewVersion(it) }
                    }
                }.onFailure {
                    snackbarState.showSnackbar(string(R.string.update_failed, it.displayString()))
                }
            } else {
                snackbarState.showSnackbar(noNetwork)
            }
        }
    }

    LaunchedEffect(Unit) {
        Settings.enabledSecurity.valueFlow().collect {
            activity.setSecureScreen(it)
        }
    }
    if (isAuthenticationSupported()) {
        SecurityScreen(onError = { activity.moveToBackground() }, modifier = Modifier.zIndex(1f))
    }

    val cannotParse = stringResource(R.string.error_cannot_parse_the_url)
    LaunchedEffect(Unit) {
        activity.requestFlow.collect { request ->
            with(navigator) {
                when (request) {
                    is ExternalRequest.OpenFile -> navToReader(request.path)
                    is ExternalRequest.OpenUrl -> if (!navWithUrl(request.url)) {
                        val new = awaitInputText(initial = request.url, title = cannotParse)
                        addTextToClipboard(new)
                    }
                    is ExternalRequest.SearchText -> if (!navWithUrl(request.text)) {
                        navigate(ListUrlBuilder(keyword = request.text).asDst())
                    }
                    is ExternalRequest.SearchImage -> {
                        val hash = withIOContext { request.path.sha1() }
                        navigate(
                            ListUrlBuilder(
                                mode = ListUrlBuilder.MODE_IMAGE_SEARCH,
                                hash = hash,
                            ).asDst(),
                        )
                    }
                    ExternalRequest.ShowDownloads -> navigate(DownloadsScreenDestination)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        activity.tipFlow.collectLatest {
            snackbarState.showSnackbar(it)
        }
    }
    val warning = stringResource(R.string.metered_network_warning)
    val settings = stringResource(R.string.settings)
    val checkMeteredNetwork by Settings.meteredNetworkWarning.collectAsState()
    if (checkMeteredNetwork) {
        LaunchedEffect(Unit) {
            if (isActiveNetworkMetered) {
                if (canOpenInternetSettings) {
                    val ret = snackbarState.showSnackbar(warning, settings, true)
                    if (ret == SnackbarResult.ActionPerformed) {
                        openInternetSettings()
                    }
                } else {
                    snackbarState.showSnackbar(warning)
                }
            }
        }
    }
    val snackMessage = stringResource(R.string.clipboard_gallery_url_snack_message)
    val snackAction = stringResource(R.string.clipboard_gallery_url_snack_action)
    LifecycleResumeEffect(scope) {
        val job = scope.launch {
            delay(300)
            val text = activity.getUrlFromClipboard()
            val hashCode = text?.hashCode() ?: 0
            if (text != null && hashCode != 0 && Settings.clipboardTextHashCode != hashCode) {
                val result1 = GalleryDetailUrlParser.parse(text, false)
                var launch: (() -> Unit)? = null
                if (result1 != null) {
                    launch = { navigator.navigate(result1.gid asDstWith result1.token) }
                }
                val result2 = GalleryPageUrlParser.parse(text, false)
                if (result2 != null) {
                    launch = { navigator.navigate(ProgressScreenDestination(result2.gid, result2.pToken, result2.page)) }
                }
                launch?.let {
                    val ret = snackbarState.showSnackbar(snackMessage, snackAction, true)
                    if (ret == SnackbarResult.ActionPerformed) it()
                }
            }
            Settings.clipboardTextHashCode = hashCode
        }
        onPauseOrDispose { job.cancel() }
    }
    val currentDestination by navController.currentDestinationAsState(AllDestinations)
    val drawerHandle = remember { mutableStateListOf<Long>() }
    var snackbarFabPadding by remember { mutableStateOf(0.dp) }
    val drawerEnabled = drawerHandle.isNotEmpty()
    val density = LocalDensity.current
    val screenWidth = with(density) { LocalWindowInfo.current.containerSize.width.toDp() }
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val launchPage by Settings.launchPage.collectAsState()
    CompositionLocalProvider(
        LocalNavDrawerState provides navDrawerState,
        LocalSideSheetState provides sideSheetState,
        LocalDrawerHandle provides drawerHandle,
        LocalSnackBarHostState provides snackbarState,
        LocalSnackBarFabPadding provides animateDpAsState(snackbarFabPadding, label = "SnackbarFabPadding"),
        LocalWindowSizeClass provides adaptiveInfo.windowSizeClass,
    ) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarState,
                    modifier = Modifier.onGloballyPositioned {
                        with(density) {
                            snackbarFabPadding = it.size.height.toDp()
                        }
                    },
                )
            },
        ) {
            var minOffset by remember {
                mutableFloatStateOf(-with(density) { DrawerDefaults.MaximumDrawerWidth.toPx() })
            }
            ModalNavigationDrawer(
                drawerContent = {
                    ModalDrawerSheet(
                        drawerState = navDrawerState,
                        modifier = Modifier.widthIn(max = screenWidth - 56.dp)
                            .onSizeChanged { minOffset = -it.width.toFloat() },
                        windowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Start),
                    ) {
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier.verticalScroll(scrollState)
                                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom)),
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.sadpanda_low_poly),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                contentScale = ContentScale.FillWidth,
                            )
                            navItems.forEach { (direction, stringId, icon) ->
                                NavigationDrawerItem(
                                    label = {
                                        Text(text = stringResource(id = stringId))
                                    },
                                    selected = currentDestination === direction,
                                    onClick = {
                                        navigator.navigate(direction)
                                        closeDrawer()
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    icon = {
                                        Icon(imageVector = icon, contentDescription = null)
                                    },
                                )
                            }
                        }
                    }
                },
                drawerState = navDrawerState,
                gesturesEnabled = drawerEnabled && sideSheetState.isClosed || navDrawerState.isOpen,
            ) {
                val radius by remember {
                    snapshotFlow {
                        val step = calculateFraction(minOffset, 0f, navDrawerState.currentOffset)
                        with(density) { lerp(0, 10, step).dp.toPx() }
                    }
                }.collectAsState(0f)
                MutableSideSheet(
                    drawerState = sideSheetState,
                    modifier = Modifier.graphicsLayer {
                        if (radius != 0f) {
                            renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
                            shape = RectangleShape
                            clip = true
                        }
                    },
                    enabled = drawerEnabled,
                ) {
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            val start = when {
                                needSignIn -> SignInScreenDestination
                                hasNetwork -> navItems[launchPage].first
                                else -> DownloadsScreenDestination
                            }
                            DestinationsNavHost(
                                destinations = AllDestinations,
                                start = start,
                                defaultTransitions = rememberEhNavAnim(),
                                navController = navController,
                            )
                        }
                    }
                }
            }
        }
    }
}

val LocalNavDrawerState = compositionLocalOf<DrawerState> { error("CompositionLocal LocalNavDrawerState not present!") }

val LocalDrawerHandle = compositionLocalOf<SnapshotStateList<Long>> { error("CompositionLocal LocalDrawerHandle not present!") }
val LocalSnackBarHostState = compositionLocalOf<SnackbarHostState> { error("CompositionLocal LocalSnackBarHostState not present!") }
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope> { error("CompositionLocal LocalSharedTransitionScope not present!") }

@Composable
fun DrawerHandle(enabled: Boolean) {
    if (enabled) {
        val current = currentCompositeKeyHashCode
        val handle = LocalDrawerHandle.current
        DisposableEffect(current) {
            handle.add(current)
            onDispose {
                handle.remove(current)
            }
        }
    }
}
