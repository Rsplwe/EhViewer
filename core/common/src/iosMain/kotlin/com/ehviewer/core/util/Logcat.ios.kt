package com.ehviewer.core.util

import platform.Foundation.NSLog

actual enum class LogPriority {
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    ASSERT,
}

@PublishedApi
internal fun log(tag: String, priority: LogPriority, message: String) = NSLog("%s", "${priority.name.first()}/$tag: $message")

actual inline fun logcat(tag: String, priority: LogPriority, crossinline message: () -> String) = log(tag, priority, message())

actual inline fun Any.logcat(priority: LogPriority, crossinline message: () -> String) = log(this::class.simpleName.orEmpty(), priority, message())
