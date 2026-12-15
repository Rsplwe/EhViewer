package eu.kanade.tachiyomi.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.ehviewer.core.model.GalleryPreview
import com.ehviewer.core.ui.component.IntSliderState
import com.hippo.ehviewer.ui.main.DEFAULT_RATIO
import com.hippo.ehviewer.ui.main.EhPreviewItem
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

private val animationSpec = tween<IntOffset>(200)

private val previewHeight = 96.dp
private val previewWidth = previewHeight * DEFAULT_RATIO

@Composable
context(navigator: DestinationsNavigator)
fun BoxScope.ReaderAppBars(
    visible: Boolean,
    title: String,
    isRtl: Boolean,
    showSeekBar: Boolean,
    slider: IntSliderState,
    totalPages: Int,
    previews: LazyPagingItems<GalleryPreview>?,
    onSliderValueChange: (Int) -> Unit,
    onClickSettings: () -> Unit,
) {
    val backgroundColor = BottomAppBarDefaults.containerColor.copy(alpha = if (isSystemInDarkTheme()) 0.9f else 0.95f)

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBarsIgnoringVisibility.only(WindowInsetsSides.Horizontal)).align(Alignment.TopStart),
        enter = slideInVertically(initialOffsetY = { -it }, animationSpec = animationSpec),
        exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = animationSpec),
    ) {
        TopAppBar(
            title = { Text(text = title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor),
            navigationIcon = { NavigationIcon() },
        )
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBarsIgnoringVisibility.only(WindowInsetsSides.Horizontal)).align(Alignment.BottomStart),
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = animationSpec),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = animationSpec),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showSeekBar && totalPages > 1) {
                if (previews != null) {
                    GalleryPreviewRow(isRtl, previews, slider, onSliderValueChange, backgroundColor)
                }
                ChapterNavigator(
                    isRtl = isRtl,
                    slider = slider,
                    totalPages = totalPages,
                    onSliderValueChange = onSliderValueChange,
                    containerColor = backgroundColor,
                )
            }
            BottomReaderBar(onClickSettings = onClickSettings, containerColor = backgroundColor)
        }
    }
}

@Composable
private fun GalleryPreviewRow(
    isRtl: Boolean,
    previews: LazyPagingItems<GalleryPreview>,
    slider: IntSliderState,
    onSliderValueChange: (Int) -> Unit,
    containerColor: Color,
) = CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
    val page = slider.value - 1
    val state = rememberLazyListState(initialFirstVisibleItemIndex = page)
    LaunchedEffect(page) {
        state.animateScrollToItem(page)
    }
    BoxWithConstraints {
        LazyRow(
            state = state,
            contentPadding = PaddingValues(horizontal = (maxWidth - previewWidth) / 2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                count = previews.itemCount,
                key = previews.itemKey(key = { it.position }),
                contentType = previews.itemContentType(),
            ) { index ->
                val item = previews[index]
                EhPreviewItem(
                    item,
                    index,
                    modifier = Modifier.height(previewHeight),
                    onClick = { onSliderValueChange(index + 1) },
                    label = {
                        Badge(containerColor = containerColor, contentColor = MaterialTheme.colorScheme.onSurface) {
                            Text(text = "${it + 1}")
                        }
                    },
                )
            }
        }
    }
}
