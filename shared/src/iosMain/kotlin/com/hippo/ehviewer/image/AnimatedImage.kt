package com.hippo.ehviewer.image

import coil3.Canvas
import coil3.Image
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image as SkiaImage

internal const val HEADER_SIZE = 16L
private const val MINIMUM_FRAME_DELAY = 20
private const val DEFAULT_FRAME_DELAY = 100

internal fun isMaybeAnimated(header: ByteArray): Boolean {
    val text = header.decodeToString(0, HEADER_SIZE.toInt())
    return text.startsWith("GIF8") || text.startsWith("RIFF") && text.substring(8).startsWith("WEBPVP8X")
}

/**
 * Decodes the frames of a GIF or WebP on demand. Not thread safe.
 */
class AnimatedImage private constructor(private val codec: Codec) : Image {
    override val width = codec.width
    override val height = codec.height
    override val size = width * height * 4L * 2
    override val shareable = false

    private val canvasBitmap = Bitmap().apply { allocPixels(codec.imageInfo) }
    private var decodedFrame = -1
    private val firstFrame = decodeFrame(0)

    val frameCount = codec.frameCount

    /**
     * How many times to play again after the first time, negative if it should never stop.
     */
    val repetitionCount = codec.repetitionCount

    fun decodeFrame(index: Int): SkiaImage {
        val reusable = decodedFrame != -1 && codec.getFrameInfo(index).requiredFrame == decodedFrame
        if (reusable) {
            codec.readPixels(canvasBitmap, index, decodedFrame)
        } else {
            canvasBitmap.erase(0)
            codec.readPixels(canvasBitmap, index)
        }
        decodedFrame = index
        // Copies the pixels as the bitmap is mutable
        return SkiaImage.makeFromBitmap(canvasBitmap)
    }

    fun frameDuration(index: Int): Int {
        val duration = codec.getFrameInfo(index).duration
        return if (duration < MINIMUM_FRAME_DELAY) DEFAULT_FRAME_DELAY else duration
    }

    override fun draw(canvas: Canvas) {
        canvas.drawImage(firstFrame, 0f, 0f)
    }

    companion object {
        fun fromBytes(bytes: ByteArray): AnimatedImage? {
            val codec = Codec.makeFromData(Data.makeFromBytes(bytes))
            return if (codec.frameCount > 1) AnimatedImage(codec) else null
        }
    }
}
