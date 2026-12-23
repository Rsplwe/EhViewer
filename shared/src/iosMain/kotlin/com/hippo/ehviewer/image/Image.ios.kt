package com.hippo.ehviewer.image

import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.unit.IntSize
import coil3.BitmapImage
import coil3.Image as CoilImage
import coil3.asImage
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.SuccessResult
import coil3.request.maxBitmapSize
import coil3.size.Precision
import coil3.size.Scale
import coil3.size.Size
import coil3.size.SizeResolver
import com.ehviewer.core.files.read
import com.ehviewer.core.util.appCtx
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.ktbuilder.execute
import com.hippo.ehviewer.ktbuilder.imageRequest
import com.hippo.ehviewer.native.eh_detect_border
import com.hippo.ehviewer.native.eh_has_qr_code
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.decrementAndFetch
import kotlin.concurrent.atomics.updateAndFetch
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.interpretCPointer
import kotlinx.cinterop.refTo
import kotlinx.cinterop.useContents
import kotlinx.io.readByteArray
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.IRect
import platform.UIKit.UIScreen

private const val CROP_THRESHOLD = 0.75f
private const val RATIO_THRESHOLD = 2

actual class Image private constructor(
    image: CoilImage,
    actual val hasQrCode: Boolean,
) {
    private val refcnt = AtomicInt(1)

    actual fun pin() = refcnt.updateAndFetch { if (it != 0) it + 1 else 0 } != 0

    actual fun unpin() = (refcnt.decrementAndFetch() == 0).also { if (it) recycle() }

    actual val intrinsicSize = IntSize(image.width, image.height)
    actual val allocationSize = image.size

    var innerImage: CoilImage? = image
        private set

    // Pixels are freed by the garbage collector as a frame that is still being rendered may refer to them
    private fun recycle() {
        innerImage = null
    }

    actual companion object {
        private val sizeResolver by lazy {
            val targetSize = UIScreen.mainScreen.nativeBounds.useContents { minOf(size.width, size.height) }.toInt() * 4 / 3
            SizeResolver(Size(targetSize, targetSize))
        }

        private suspend fun decodeStatic(src: ImageSource): Bitmap {
            val request = with(appCtx) {
                imageRequest {
                    when (src) {
                        is PathSource -> data(src.source)
                        is ByteBufferSource -> data(src.source.array)
                    }
                    size(sizeResolver)
                    scale(Scale.FILL)
                    precision(Precision.INEXACT)
                    maxBitmapSize(Size.ORIGINAL)
                    memoryCachePolicy(CachePolicy.DISABLED)
                }
            }
            return when (val result = request.execute()) {
                is SuccessResult -> (result.image as BitmapImage).bitmap
                is ErrorResult -> throw result.throwable
            }
        }

        private fun decodeAnimated(src: ImageSource): AnimatedImage? {
            val bytes = when (src) {
                is PathSource -> if (src.source.read { request(HEADER_SIZE) && isMaybeAnimated(peek().readByteArray(HEADER_SIZE.toInt())) }) {
                    src.source.read { readByteArray() }
                } else {
                    return null
                }
                is ByteBufferSource -> src.source.array.takeIf { it.size >= HEADER_SIZE && isMaybeAnimated(it) } ?: return null
            }
            return AnimatedImage.fromBytes(bytes)
        }

        actual suspend fun decode(src: ImageSource, checkExtraneousAds: Boolean): Image {
            val image = decodeAnimated(src)?.let { Image(it, false) } ?: run {
                val bitmap = decodeStatic(src)
                val hasQrCode = checkExtraneousAds && hasQrCode(bitmap)
                val cropped = if (Settings.cropBorder.value && !hasQrCode) cropBorder(bitmap) else bitmap
                Image(cropped.setImmutable().asImage(), hasQrCode)
            }
            src.close()
            return image
        }
    }
}

private val Bitmap.pixels
    get() = peekPixels()?.takeIf { it.rowBytes == width * 4 }?.let { interpretCPointer<UByteVar>(it.addr) }

private fun hasQrCode(bitmap: Bitmap) = eh_has_qr_code(bitmap.pixels, bitmap.width.toUInt(), bitmap.height.toUInt())

private fun cropBorder(bitmap: Bitmap): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (maxOf(width, height) / minOf(width, height) >= RATIO_THRESHOLD) return bitmap
    val rect = IntArray(4)
    val pixels = bitmap.pixels ?: return bitmap
    if (!eh_detect_border(pixels, width.toUInt(), height.toUInt(), rect.refTo(0))) return bitmap
    val (left, top, right, bottom) = rect
    if (right - left <= width * CROP_THRESHOLD || bottom - top <= height * CROP_THRESHOLD) return bitmap
    return Bitmap().takeIf { bitmap.extractSubset(it, IRect.makeLTRB(left, top, right, bottom)) } ?: bitmap
}

actual fun BitmapImage.toImageBitmap() = bitmap.asComposeImageBitmap()
