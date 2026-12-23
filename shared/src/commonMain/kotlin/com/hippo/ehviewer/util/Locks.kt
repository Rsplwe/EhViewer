package com.hippo.ehviewer.util

expect open class SynchronizedObject()

expect inline fun <T> synchronized(lock: SynchronizedObject, block: () -> T): T

expect class ReentrantReadWriteLock()

expect inline fun <T> ReentrantReadWriteLock.read(action: () -> T): T

expect inline fun <T> ReentrantReadWriteLock.write(action: () -> T): T
