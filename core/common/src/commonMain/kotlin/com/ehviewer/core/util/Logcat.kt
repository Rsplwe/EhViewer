package com.ehviewer.core.util

expect enum class LogPriority {
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    ASSERT,
}

expect inline fun logcat(tag: String, priority: LogPriority = LogPriority.DEBUG, crossinline message: () -> String)

expect inline fun Any.logcat(priority: LogPriority = LogPriority.DEBUG, crossinline message: () -> String)

fun logcat(tag: String, throwable: Throwable) {
    logcat(tag, LogPriority.ERROR) { throwable.stackTraceToString() }
}

fun Any.logcat(throwable: Throwable) {
    logcat(LogPriority.ERROR) { throwable.stackTraceToString() }
}
