package com.hippo.ehviewer.ui.tools

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

interface WebPageState {
    /**
     * Cookies are visible to the HTTP client once this becomes false.
     */
    val isLoading: Boolean

    fun evaluateJavaScript(script: String)

    fun destroy()
}

@Composable
expect fun rememberWebPageState(url: String): WebPageState

@Composable
expect fun WebPage(state: WebPageState, modifier: Modifier = Modifier, onCreated: () -> Unit = {})
