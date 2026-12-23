package com.ehviewer.core.util

import logcat.logcat as logcatImpl

actual typealias LogPriority = logcat.LogPriority

actual inline fun logcat(tag: String, priority: LogPriority, crossinline message: () -> String) {
    logcatImpl(tag, priority, message)
}

actual inline fun Any.logcat(priority: LogPriority, crossinline message: () -> String) {
    logcatImpl(priority, message = message)
}
