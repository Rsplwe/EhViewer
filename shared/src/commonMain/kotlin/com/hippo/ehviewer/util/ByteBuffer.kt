package com.hippo.ehviewer.util

import io.ktor.client.statement.HttpResponse

/**
 * [java.nio.ByteBuffer] on Android. Native parsers read from it and write their result back in place.
 */
expect abstract class ByteBuffer

expect val ByteBuffer.size: Int

expect fun ByteBuffer.truncate(size: Int)

expect fun ByteBuffer.moveToStart()

expect fun ByteBuffer.readRemaining(): ByteArray

expect suspend fun <T> HttpResponse.useBodyAsByteBuffer(block: suspend (ByteBuffer) -> T): T
