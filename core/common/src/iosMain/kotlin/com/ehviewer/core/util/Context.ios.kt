package com.ehviewer.core.util

actual abstract class Context

private object AppContext : Context()

actual val appCtx: Context = AppContext
