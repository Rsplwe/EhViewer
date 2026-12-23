package com.hippo.ehviewer.util

import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes

private const val MIN_CAPACITY = 0x80000

actual abstract class ByteBuffer {
    abstract val array: ByteArray
    var position = 0
    abstract var limit: Int
}

class HeapByteBuffer(override val array: ByteArray, override var limit: Int) : ByteBuffer()

actual val ByteBuffer.size get() = limit

actual fun ByteBuffer.truncate(size: Int) {
    limit = size
    position = minOf(position, size)
}

actual fun ByteBuffer.moveToStart() {
    position = 0
}

actual fun ByteBuffer.readRemaining() = array.copyOfRange(position, limit).also { position = limit }

actual suspend fun <T> HttpResponse.useBodyAsByteBuffer(block: suspend (ByteBuffer) -> T): T {
    val body = bodyAsBytes()
    // Leave room for the result of native parsers
    return block(HeapByteBuffer(body.copyOf(maxOf(body.size, MIN_CAPACITY)), body.size))
}
