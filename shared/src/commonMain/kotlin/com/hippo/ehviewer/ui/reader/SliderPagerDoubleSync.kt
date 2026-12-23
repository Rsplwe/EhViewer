package com.hippo.ehviewer.ui.reader

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.ehviewer.core.ui.component.IntSliderState
import com.hippo.ehviewer.gallery.PageLoader
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

@Stable
class SliderPagerDoubleSync(
    private val lazyListState: LazyListState,
    private val pagerState: PagerState,
    private val pageLoader: PageLoader,
    private val slots: State<List<PageSlot>>,
) {
    private var sliderFollowPager by mutableStateOf(true)
    val slider = IntSliderState(pageLoader.startPage + 1, 1..pageLoader.size)

    fun sliderScrollTo(index: Int) {
        sliderFollowPager = false
        slider.value = index
    }

    fun reset() {
        sliderFollowPager = true
    }

    fun currentPageFlow(webtoon: Boolean) = if (webtoon) {
        snapshotFlow {
            with(lazyListState.layoutInfo) {
                visibleItemsInfo.lastOrNull { it.offset <= maxOf(viewportStartOffset, viewportEndOffset - it.size) }?.index
            }
        }.filterNotNull()
    } else {
        snapshotFlow { pagerState.currentPage }.map { slots.value.getOrNull(it)?.start ?: pageLoader.startPage }.distinctUntilChanged()
    }

    @Composable
    fun Sync(webtoon: Boolean, onPageSelected: () -> Unit) {
        val currentIndexFlow = remember(webtoon) {
            val initialIndex = slider.value - 1
            sliderFollowPager = if (webtoon) {
                lazyListState.firstVisibleItemIndex == initialIndex
            } else {
                (slots.value.getOrNull(pagerState.currentPage)?.start ?: initialIndex) == initialIndex
            }
            currentPageFlow(webtoon)
        }
        LaunchedEffect(slots.value, webtoon) {
            if (sliderFollowPager && !webtoon && slots.value.none { it.start == pageLoader.startPage }) {
                pagerState.requestScrollToPage(slots.value.slotOf(pageLoader.startPage))
            }
        }
        if (sliderFollowPager) {
            LaunchedEffect(currentIndexFlow) {
                currentIndexFlow.drop(1).collect { index ->
                    slider.value = index + 1
                    pageLoader.startPage = index
                    onPageSelected()
                }
            }
        } else {
            LaunchedEffect(webtoon) {
                snapshotFlow { slots.value.slotOf(slider.value - 1) }.collectLatest { slot ->
                    if (webtoon) {
                        lazyListState.scrollToItem(slot)
                    } else {
                        pagerState.animateScrollToPage(slot)
                    }
                    pageLoader.startPage = slots.value[slot].start
                }
            }
        }
    }
}

@Stable
@Composable
fun rememberSliderPagerDoubleSyncState(
    lazyListState: LazyListState,
    pagerState: PagerState,
    pageLoader: PageLoader,
    slots: State<List<PageSlot>>,
): SliderPagerDoubleSync = remember {
    SliderPagerDoubleSync(lazyListState, pagerState, pageLoader, slots)
}
