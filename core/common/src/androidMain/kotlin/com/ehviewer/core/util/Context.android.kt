package com.ehviewer.core.util

actual typealias Context = android.content.Context

actual val appCtx: Context
    get() = splitties.init.appCtx
