package com.hippo.ehviewer.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.ehviewer.core.ui.util.IosSystemUiController
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.ui.tools.DialogState
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.receiveAsFlow

actual class MainActivity : Context() {
    private val mutableTipFlow = MutableSharedFlow<String>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    actual val tipFlow: Flow<String> = mutableTipFlow

    private val requestChannel = Channel<ExternalRequest>(capacity = 4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    actual val requestFlow: Flow<ExternalRequest> = requestChannel.receiveAsFlow()

    fun handleRequest(request: ExternalRequest) {
        requestChannel.trySend(request)
    }

    // There are no toasts on iOS
    actual fun showTip(message: String, useToast: Boolean) {
        mutableTipFlow.tryEmit(message)
    }

    actual fun setSecureScreen(enabled: Boolean) {
        IosSystemUiController.hideContentWhenInactive = enabled
    }

    // Not possible on iOS, the content stays locked instead
    actual fun moveToBackground() = Unit

    @Composable
    actual fun ProvideAssistContent(url: String) = Unit
}

// Universal links are only available to the owner of the domain
context(_: DialogState)
actual suspend fun MainActivity.checkAppLinkVerify() = Unit

val LocalMainActivity = staticCompositionLocalOf<MainActivity> { error("CompositionLocal LocalMainActivity not present!") }

@Composable
actual fun currentActivity() = LocalMainActivity.current
