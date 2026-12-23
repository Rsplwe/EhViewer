package com.hippo.ehviewer.ui.login

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.ehviewer.core.network.EhCookieStore
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.EhUrl
import com.hippo.ehviewer.client.EhUtils
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.navigation.DestinationsNavigator
import com.hippo.ehviewer.ui.tools.WebPage
import com.hippo.ehviewer.ui.tools.rememberWebPageState
import com.hippo.ehviewer.util.bgWork
import kotlinx.coroutines.awaitCancellation

@Composable
fun AnimatedVisibilityScope.WebViewSignInScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val state = rememberWebPageState(url = EhUrl.URL_SIGN_IN)
    LaunchedEffect(state) {
        snapshotFlow { !state.isLoading }.collect { hasFinished ->
            if (hasFinished) {
                if (EhCookieStore.isCloudflareBypassed()) {
                    Settings.desktopSite.value = false
                }
                if (EhCookieStore.hasSignedIn()) {
                    EhCookieStore.flush()
                    postLogin()
                    state.destroy()
                    bgWork { awaitCancellation() }
                }
            }
        }
    }
    WebPage(
        state = state,
        modifier = Modifier.fillMaxSize(),
        onCreated = EhUtils::signOut,
    )
}
