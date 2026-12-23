package com.hippo.ehviewer.util

import platform.Foundation.NSRecursiveLock

actual open class SynchronizedObject {
    @PublishedApi
    internal val lock = NSRecursiveLock()
}

actual inline fun <T> synchronized(lock: SynchronizedObject, block: () -> T): T {
    lock.lock.lock()
    try {
        return block()
    } finally {
        lock.lock.unlock()
    }
}

// Critical sections guarded by this are short enough that readers don't need to run in parallel
actual class ReentrantReadWriteLock : SynchronizedObject()

actual inline fun <T> ReentrantReadWriteLock.read(action: () -> T): T = synchronized(this, action)

actual inline fun <T> ReentrantReadWriteLock.write(action: () -> T): T = synchronized(this, action)
