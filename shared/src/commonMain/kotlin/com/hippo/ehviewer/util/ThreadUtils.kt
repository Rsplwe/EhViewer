package com.hippo.ehviewer.util

import com.ehviewer.core.mainthread.checkNotMainThread
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking

fun <T> runAssertingNotMainThread(block: suspend CoroutineScope.() -> T) = checkNotMainThread().run { runBlocking(block = block) }
