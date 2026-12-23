package com.hippo.ehviewer.ui

import androidx.compose.runtime.Composable
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.ui.tools.DialogState
import kotlinx.coroutines.flow.Flow
import okio.Path

/**
 * Something the user wants to do with this application from outside of it.
 */
sealed interface ExternalRequest {
    class OpenUrl(val url: String) : ExternalRequest
    class OpenFile(val path: String) : ExternalRequest
    class SearchText(val text: String) : ExternalRequest
    class SearchImage(val path: Path) : ExternalRequest
    data object ShowDownloads : ExternalRequest
}

/**
 * The window hosting [MainScreen].
 */
expect class MainActivity : Context {
    val tipFlow: Flow<String>
    val requestFlow: Flow<ExternalRequest>

    fun showTip(message: String, useToast: Boolean = false)

    fun setSecureScreen(enabled: Boolean)

    fun moveToBackground()

    /**
     * Associates the current screen with [url] so that it can be handed over to other applications.
     */
    @Composable
    fun ProvideAssistContent(url: String)
}

context(_: DialogState)
expect suspend fun MainActivity.checkAppLinkVerify()

@Composable
expect fun currentActivity(): MainActivity
