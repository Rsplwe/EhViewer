/*
 * Copyright 2022 Tarsin Norbin
 *
 * This file is part of EhViewer
 *
 * EhViewer is free software: you can redistribute it and/or
 * modify it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * EhViewer is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with EhViewer.
 * If not, see <https://www.gnu.org/licenses/>.
 */

package com.hippo.ehviewer.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.res.stringResource
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.collectAsState
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

context(ctx: Context)
expect fun isAuthenticationSupported(): Boolean

/**
 * Returns a function that asks the user to authenticate with [title].
 */
@Composable
expect fun rememberAuthenticator(title: String, onResult: (Boolean) -> Unit): () -> Unit

@Composable
fun SecurityScreen(onError: () -> Unit, modifier: Modifier) {
    val security by Settings.security.collectAsState()
    var locked by remember { mutableStateOf(security) }
    var isAuthenticating by remember { mutableStateOf(false) }
    val title = stringResource(R.string.settings_privacy_require_unlock)
    val authenticate = rememberAuthenticator(title) { success ->
        isAuthenticating = false
        if (success) locked = false else onError()
    }

    // Always called on the main thread
    fun startAuthentication() {
        if (!locked || isAuthenticating) return
        isAuthenticating = true
        authenticate()
    }

    val securityDelay by Settings.securityDelay.collectAsState { it.minutes }
    var leaveTime by remember { mutableStateOf<TimeMark?>(null) }
    LifecycleResumeEffect(Unit) {
        // The iOS authentication prompt can pause the app and resume it after unlocking.
        val leftAt = leaveTime
        leaveTime = null
        if (security && leftAt != null && leftAt.elapsedNow() >= securityDelay) {
            locked = true
        }
        onPauseOrDispose {
            if (!locked) {
                leaveTime = TimeSource.Monotonic.markNow()
            }
        }
    }

    if (locked) {
        val windowInfo = LocalWindowInfo.current
        LaunchedEffect(windowInfo) {
            snapshotFlow { windowInfo.isWindowFocused }.collect {
                if (it) startAuthentication()
            }
        }
        Surface(modifier = modifier.fillMaxSize()) {}
    }
}
