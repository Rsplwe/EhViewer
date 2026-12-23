package com.hippo.ehviewer.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.ehviewer.core.util.Context
import kotlinx.coroutines.launch
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication

context(ctx: Context)
actual fun isAuthenticationSupported() = LAContext().canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, null)

@Composable
actual fun rememberAuthenticator(title: String, onResult: (Boolean) -> Unit): () -> Unit {
    val callback by rememberUpdatedState(onResult)
    val scope = rememberCoroutineScope()
    return {
        LAContext().evaluatePolicy(LAPolicyDeviceOwnerAuthentication, title) { success, _ ->
            scope.launch { callback(success) }
        }
    }
}
