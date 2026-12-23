package com.hippo.ehviewer.ui.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalWindowInfo
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.gallery.Page
import com.hippo.ehviewer.gallery.PageLoader
import com.hippo.ehviewer.gallery.PageStatus
import kotlin.collections.map
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.scan

sealed interface PageSlot {
    val start: Int

    data class Single(val page: Page) : PageSlot {
        override val start = page.index
    }

    data class Double(val first: Page, val second: Page) : PageSlot {
        override val start = first.index
    }
}

@Composable
fun rememberPagerSlots(pageLoader: PageLoader, isWebtoon: Boolean): State<List<PageSlot>> {
    val mode by Settings.doublePageMode.collectAsState()
    val offset by Settings.doublePageOffset.collectAsState()
    val landscape = with(LocalWindowInfo.current.containerSize) { width > height }
    val doublePage by rememberUpdatedState(!isWebtoon && (mode == 1 || mode == 2 && landscape))
    val spreads by remember(pageLoader) { pageLoader.spreadSet }.collectAsState(emptySet())
    return remember { derivedStateOf { slotPages(pageLoader.pages, doublePage, offset, spreads) } }
}

private val PageLoader.spreadSet
    get() = pages.map { page ->
        page.statusFlow.map { page.index to it.isSpread }
    }.merge().scan(emptySet<Int>()) { acc, (index, isSpread) ->
        if (isSpread && index !in acc) acc + index else acc
    }

private val PageStatus.isSpread
    get() = this is PageStatus.Ready && with(image.intrinsicSize) { width > height }

private fun slotPages(pages: List<Page>, doublePage: Boolean, offset: Boolean, spreads: Set<Int>) = buildList {
    var index = 0
    while (index < pages.size) {
        val aligned = if (offset) index % 2 == 1 else index % 2 == 0
        val paired = doublePage && aligned && index < pages.size - 1 && index !in spreads && index + 1 !in spreads
        add(if (paired) PageSlot.Double(pages[index], pages[index + 1]) else PageSlot.Single(pages[index]))
        index += if (paired) 2 else 1
    }
}

fun List<PageSlot>.slotOf(page: Int) = indexOfLast { it.start <= page }
