package com.hippo.ehviewer.util

import kotlin.concurrent.read as readImpl
import kotlin.concurrent.write as writeImpl

actual typealias SynchronizedObject = Any

actual inline fun <T> synchronized(lock: SynchronizedObject, block: () -> T): T = kotlin.synchronized(lock, block)

actual typealias ReentrantReadWriteLock = java.util.concurrent.locks.ReentrantReadWriteLock

actual inline fun <T> ReentrantReadWriteLock.read(action: () -> T): T = readImpl(action)

actual inline fun <T> ReentrantReadWriteLock.write(action: () -> T): T = writeImpl(action)
