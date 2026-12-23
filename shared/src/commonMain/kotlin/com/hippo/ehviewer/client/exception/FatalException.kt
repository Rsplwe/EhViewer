package com.hippo.ehviewer.client.exception

import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import dev.icerock.moko.resources.StringResource

sealed class FatalException : EhException {
    constructor(message: String) : super(message)
    constructor(messageId: StringResource) : super(messageId)
}

class IpBannedException(message: String) : FatalException(message)
class InsufficientGpException : FatalException(R.string.insufficient_gp)
class QuotaExceededException : FatalException(R.string.error_509)
