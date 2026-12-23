package com.hippo.ehviewer.ui.tools

import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy

actual fun secureDialogProperties() = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn)
