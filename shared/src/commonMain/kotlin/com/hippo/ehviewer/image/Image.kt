package com.hippo.ehviewer.image

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize
import coil3.BitmapImage
import com.hippo.ehviewer.util.ByteBuffer
import okio.Path

/**
 * A decoded page, which is recycled once nobody holds it.
 */
expect class Image {
    val intrinsicSize: IntSize
    val allocationSize: Long
    val hasQrCode: Boolean

    fun pin(): Boolean
    fun unpin(): Boolean

    companion object {
        suspend fun decode(src: ImageSource, checkExtraneousAds: Boolean = false): Image
    }
}

expect fun BitmapImage.toImageBitmap(): ImageBitmap

sealed interface ImageSource : AutoCloseable

interface PathSource : ImageSource {
    val source: Path
    val type: String
}

interface ByteBufferSource : ImageSource {
    val source: ByteBuffer
}

inline fun byteBufferSource(buffer: ByteBuffer, crossinline release: () -> Unit) = object : ByteBufferSource {
    override val source = buffer
    override fun close() = release()
}
