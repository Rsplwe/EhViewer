package com.hippo.ehviewer.util

import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.util.moveToByteArray
import io.ktor.utils.io.pool.DirectByteBufferPool
import io.ktor.utils.io.pool.useInstance
import io.ktor.utils.io.readAvailable

actual typealias ByteBuffer = java.nio.ByteBuffer

actual val ByteBuffer.size get() = limit()

actual fun ByteBuffer.truncate(size: Int) {
    limit(size)
}

actual fun ByteBuffer.moveToStart() {
    rewind()
}

actual fun ByteBuffer.readRemaining() = moveToByteArray()

private val httpContentPool = DirectByteBufferPool(8, 0x80000)

actual suspend fun <T> HttpResponse.useBodyAsByteBuffer(block: suspend (ByteBuffer) -> T): T = httpContentPool.useInstance { buffer ->
    with(bodyAsChannel()) { while (!isClosedForRead) readAvailable(buffer) }
    buffer.flip()
    block(buffer)
}
