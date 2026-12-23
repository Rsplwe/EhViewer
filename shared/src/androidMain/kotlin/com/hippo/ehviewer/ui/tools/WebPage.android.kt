package com.hippo.ehviewer.ui.tools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.google.accompanist.web.WebView
import com.google.accompanist.web.WebViewNavigator
import com.google.accompanist.web.WebViewState
import com.google.accompanist.web.rememberWebViewNavigator
import com.google.accompanist.web.rememberWebViewState
import com.hippo.ehviewer.util.setDefaultSettings

private class AndroidWebPageState(val state: WebViewState, val navigator: WebViewNavigator) : WebPageState {
    override val isLoading get() = state.isLoading
    override fun evaluateJavaScript(script: String) = navigator.loadUrl("javascript:$script")
    override fun destroy() {
        state.webView?.destroy()
    }
}

@Composable
actual fun rememberWebPageState(url: String): WebPageState {
    val state = rememberWebViewState(url)
    val navigator = rememberWebViewNavigator()
    return remember(state, navigator) { AndroidWebPageState(state, navigator) }
}

@Composable
actual fun WebPage(state: WebPageState, modifier: Modifier, onCreated: () -> Unit) {
    state as AndroidWebPageState
    WebView(
        state = state.state,
        modifier = modifier,
        navigator = state.navigator,
        onCreated = {
            onCreated()
            it.setDefaultSettings()
        },
    )
}
