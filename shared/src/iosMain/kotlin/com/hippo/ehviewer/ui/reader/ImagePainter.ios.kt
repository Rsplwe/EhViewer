package com.hippo.ehviewer.ui.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.RememberObserver
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asSkiaColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.layout.onVisibilityChanged
import coil3.BitmapImage
import com.ehviewer.core.util.unreachable
import com.hippo.ehviewer.image.AnimatedImage
import com.hippo.ehviewer.image.Image
import com.hippo.ehviewer.image.toImageBitmap
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect

private class AnimatedImagePainter(private val image: AnimatedImage) :
    Painter(),
    RememberObserver {
    private val paint = Paint()
    private var frame by mutableStateOf(image.decodeFrame(0))
    private var scope: CoroutineScope? = null
    val visible = MutableStateFlow(true)

    override val intrinsicSize = Size(image.width.toFloat(), image.height.toFloat())

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        paint.colorFilter = colorFilter?.asSkiaColorFilter()
        return true
    }

    override fun DrawScope.onDraw() = drawIntoCanvas {
        it.skiaCanvas.drawImageRect(frame, Rect.makeWH(size.width, size.height), paint)
    }

    private suspend fun play() {
        var index = 0
        var repeated = 0
        while (true) {
            val duration = image.frameDuration(index).milliseconds
            if (++index == image.frameCount) {
                if (image.repetitionCount in 0..repeated) return
                repeated++
                index = 0
            }
            val next = withContext(Dispatchers.Default) { image.decodeFrame(index) }
            delay(duration)
            visible.first { it }
            frame = next
        }
    }

    override fun onRemembered() {
        if (scope == null) {
            scope = CoroutineScope(Dispatchers.Main + Job()).apply { launch { play() } }
        }
    }

    override fun onForgotten() {
        scope?.cancel()
        scope = null
    }

    override fun onAbandoned() = onForgotten()
}

actual fun Image.toPainter(): Painter = when (val image = innerImage) {
    is BitmapImage -> BitmapPainter(image.toImageBitmap(), filterQuality = FilterQuality.Medium)
    is AnimatedImage -> AnimatedImagePainter(image)
    else -> unreachable()
}

@Composable
actual fun Modifier.animationVisibility(painter: Painter) = if (painter is AnimatedImagePainter) {
    onVisibilityChanged(minDurationMs = 33, minFractionVisible = 0.5f) { painter.visible.value = it }
} else {
    this
}
