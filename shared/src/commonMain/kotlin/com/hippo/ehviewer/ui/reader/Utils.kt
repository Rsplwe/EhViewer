package com.hippo.ehviewer.ui.reader

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Stable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FixedScale
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.ui.MainActivity
import eu.kanade.tachiyomi.ui.reader.setting.OrientationType

/**
 * Forces [orientation] until it's called with null, which restores the initial one.
 */
expect fun MainActivity.setOrientation(orientation: OrientationType?)

/**
 * Sets the brightness of the screen. Range is [-75, 100].
 * From -75 to -1 a semi-transparent black view is overlaid with the minimum brightness.
 * From 1 to 100 it sets that value as brightness.
 * 0 sets system brightness and hides the overlay.
 */
expect fun MainActivity.setCustomBrightnessValue(value: Int)

@Stable
fun Alignment.Companion.fromPreferences(value: Int, isRtl: Boolean, isVertical: Boolean) = when (value) {
    1 -> when {
        isVertical -> CenterHorizontally
        isRtl -> AbsoluteAlignment.Right
        else -> AbsoluteAlignment.Left
    }
    2 -> AbsoluteAlignment.Left
    3 -> AbsoluteAlignment.Right
    else -> CenterHorizontally
}

@Stable
fun ContentScale.Companion.fromPreferences(value: Int, srcSize: Size, dstSize: Size) = when (value) {
    2 -> Crop
    3 -> FillWidth
    4 -> FillHeight
    5 -> FixedScale(1 / Inside.computeScaleFactor(srcSize, dstSize).scaleX)
    6 -> if (srcSize.width > srcSize.height) FillHeight else FillWidth
    else -> Fit
}

suspend fun PagerState.performScrollToPage(page: Int) {
    if (Settings.pageTransitions.value) {
        animateScrollToPage(page)
    } else {
        scrollToPage(page)
    }
}

suspend fun PagerState.moveToPrevious() {
    val target = currentPage - 1
    if (target >= 0) {
        performScrollToPage(target)
    }
}

suspend fun PagerState.moveToNext() {
    val target = currentPage + 1
    if (target < pageCount) {
        performScrollToPage(target)
    }
}

suspend fun LazyListState.performScrollBy(value: Float) {
    if (Settings.pageTransitions.value) {
        animateScrollBy(value)
    } else {
        scrollBy(value)
    }
}

suspend fun LazyListState.scrollUp() {
    performScrollBy(-scrollDistance)
}

suspend fun LazyListState.scrollDown() {
    performScrollBy(scrollDistance)
}

private val LazyListState.scrollDistance
    get() = layoutInfo.viewportSize.height * SCROLL_FRACTION

const val SCROLL_FRACTION = 0.75f
