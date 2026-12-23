package com.hippo.ehviewer.ui

import androidx.biometric.AuthenticationRequest.Biometric
import androidx.biometric.AuthenticationRequest.Companion.biometricRequest
import androidx.biometric.AuthenticationResult
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.compose.rememberAuthenticationLauncher
import androidx.compose.runtime.Composable
import com.ehviewer.core.util.Context

context(ctx: Context)
actual fun isAuthenticationSupported(): Boolean {
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    return BiometricManager.from(ctx).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
}

@Composable
actual fun rememberAuthenticator(title: String, onResult: (Boolean) -> Unit): () -> Unit {
    val launcher = rememberAuthenticationLauncher { onResult(it is AuthenticationResult.Success) }
    return {
        launcher.launch(biometricRequest(title, Biometric.Fallback.DeviceCredential) {})
    }
}
