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

import android.app.assist.AssistContent
import android.content.ContentResolver.SCHEME_CONTENT
import android.content.ContentResolver.SCHEME_FILE
import android.content.Intent
import android.content.pm.verify.domain.DomainVerificationManager
import android.content.pm.verify.domain.DomainVerificationUserState.DOMAIN_STATE_NONE
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ehviewer.core.files.toOkioPath
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.LabeledCheckbox
import com.ehviewer.core.ui.res.stringResource
import com.ehviewer.core.util.isAtLeastR
import com.ehviewer.core.util.isAtLeastS
import com.hippo.ehviewer.EhApplication
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.download.DownloadService
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.util.findActivity
import com.hippo.ehviewer.util.getParcelableExtraCompat
import eu.kanade.tachiyomi.util.view.setSecureScreen
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow

actual class MainActivity : AppCompatActivity() {

    private var shareUrl: String? = null

    @Composable
    actual fun ProvideAssistContent(url: String) {
        val urlState by rememberUpdatedState(url)
        DisposableEffect(urlState) {
            shareUrl = urlState
            onDispose {
                shareUrl = null
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intentChannel.trySend(intent)
    }

    private val mutableTipFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
    actual val tipFlow: Flow<String> = mutableTipFlow
    private val intentChannel = Channel<Intent>(capacity = 4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    actual val requestFlow: Flow<ExternalRequest> = intentChannel.receiveAsFlow().mapNotNull { it.toRequest() }

    private fun Intent.toRequest(): ExternalRequest? = when (action) {
        Intent.ACTION_VIEW -> data?.let { uri ->
            when (uri.scheme) {
                SCHEME_FILE -> ExternalRequest.OpenFile(uri.path!!)
                SCHEME_CONTENT -> ExternalRequest.OpenFile(uri.toString())
                else -> ExternalRequest.OpenUrl(uri.toString())
            }
        }
        Intent.ACTION_SEND -> {
            val type = type
            if ("text/plain" == type) {
                getStringExtra(Intent.EXTRA_TEXT)?.let { ExternalRequest.SearchText(it) }
            } else if (type != null && type.startsWith("image/")) {
                getParcelableExtraCompat<Uri>(Intent.EXTRA_STREAM)?.let { ExternalRequest.SearchImage(it.toOkioPath()) }
            } else {
                null
            }
        }
        DownloadService.ACTION_START_DOWNLOADSCENE -> {
            val args = getBundleExtra(DownloadService.ACTION_START_DOWNLOADSCENE_ARGS)!!
            if (args.getString(DownloadService.KEY_ACTION) == DownloadService.ACTION_CLEAR_DOWNLOAD_SERVICE) {
                DownloadService.clear()
            }
            ExternalRequest.ShowDownloads
        }
        else -> null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { !EhApplication.initialized }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // https://issuetracker.google.com/204791558
        // Fix system bars insets still exist in fullscreen mode on API < 30
        @Suppress("DEPRECATION")
        if (!isAtLeastR) {
            with(window.decorView) {
                systemUiVisibility = systemUiVisibility and View.SYSTEM_UI_FLAG_LAYOUT_STABLE.inv()
            }
        }
        setContent {
            MD3Content {
                context(this@MainActivity) {
                    MainScreen()
                }
            }
        }

        if (savedInstanceState == null) {
            if (intent.action != Intent.ACTION_MAIN) {
                onNewIntent(intent)
            }
        }
    }

    actual fun showTip(message: String, useToast: Boolean) {
        if (useToast || !mutableTipFlow.tryEmit(message)) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    actual fun setSecureScreen(enabled: Boolean) = window.setSecureScreen(enabled)

    actual fun moveToBackground() {
        moveTaskToBack(true)
    }

    override fun onProvideAssistContent(outContent: AssistContent?) {
        super.onProvideAssistContent(outContent)
        shareUrl?.let { outContent?.webUri = it.toUri() }
    }
}

@Composable
actual fun currentActivity(): MainActivity = with(LocalContext.current) { remember { findActivity() } }

context(_: DialogState)
actual suspend fun MainActivity.checkAppLinkVerify() {
    if (isAtLeastS && !Settings.appLinkVerifyTip) {
        val manager = getSystemService(DomainVerificationManager::class.java)
        val packageName = packageName
        val userState = manager.getDomainVerificationUserState(packageName) ?: return
        val hasUnverified = userState.hostToStateMap.values.any { it == DOMAIN_STATE_NONE }
        if (hasUnverified) {
            var checked by mutableStateOf(false)
            awaitConfirmationOrCancel(
                confirmText = R.string.open_settings,
                title = R.string.app_link_not_verified_title,
                onCancelButtonClick = {
                    if (checked) Settings.appLinkVerifyTip = true
                },
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.app_link_not_verified_message),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LabeledCheckbox(
                        modifier = Modifier.fillMaxWidth(),
                        checked = checked,
                        onCheckedChange = { checked = it },
                        label = stringResource(id = R.string.dont_show_again),
                        indication = null,
                    )
                }
            }
            if (checked) {
                Settings.appLinkVerifyTip = true
            }
            try {
                val intent = Intent(
                    android.provider.Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                    "package:$packageName".toUri(),
                )
                startActivity(intent)
            } catch (_: Throwable) {
                val intent = Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    "package:$packageName".toUri(),
                )
                startActivity(intent)
            }
        }
    }
}
