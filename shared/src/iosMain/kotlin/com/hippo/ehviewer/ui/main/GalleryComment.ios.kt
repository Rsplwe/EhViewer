package com.hippo.ehviewer.ui.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import coil3.compose.AsyncImage
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.GalleryComment
import com.ehviewer.core.ui.res.stringResource
import com.hippo.ehviewer.ui.tools.appendHtml
import com.hippo.ehviewer.util.ReadableTime

// {hash}-{size}-{width}-{height}-{format}_{thumb width}.{format}
private val ThumbUrlRegex = "(?:[^-]+-){2}(\\d+)-(\\d+)-[^_]+_([^.]+)".toRegex()

@Composable
actual fun CommentText(
    comment: GalleryComment,
    showDetails: Boolean,
    maxLines: Int,
    ellipsis: Boolean,
    targetUrl: MutableState<String?>,
    onUrlClick: (String) -> Unit,
    modifier: Modifier,
) {
    val linkStyles = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline))
    val link = { url: String -> LinkAnnotation.Clickable(url, linkStyles) { onUrlClick(url) } }
    val images = mutableSetOf<String>()
    val html = buildAnnotatedString { appendHtml(comment.comment, link, images::add) }
    val detailStyle = SpanStyle(MaterialTheme.colorScheme.onSurfaceVariant, 0.8.em, FontWeight.Bold)
    val text = buildAnnotatedString {
        append(html)
        if (!showDetails) return@buildAnnotatedString
        URL_PATTERN.findAll(html.text).forEach { result ->
            val start = result.range.first
            val end = result.range.last + 1
            if (!html.hasLinkAnnotations(start, end)) addLink(link(result.value), start, end)
        }
        if (comment.id != 0L && comment.score != 0) {
            append("  ")
            withStyle(detailStyle) { append(if (comment.score > 0) "+${comment.score}" else "${comment.score}") }
        }
        if (comment.lastEdited != 0L) {
            append("\n\n")
            withStyle(detailStyle) { append(stringResource(R.string.last_edited, ReadableTime.getTimeAgo(comment.lastEdited))) }
        }
    }
    val density = LocalDensity.current
    Text(
        text = text,
        modifier = modifier,
        color = LocalContentColor.current,
        overflow = if (ellipsis) TextOverflow.Ellipsis else TextOverflow.Clip,
        maxLines = maxLines,
        inlineContent = images.associateWith { url ->
            val (width, height) = thumbSize(url)
            val placeholder = with(density) { Placeholder(width.dp.toSp(), height.dp.toSp(), PlaceholderVerticalAlign.TextBottom) }
            InlineTextContent(placeholder) { AsyncImage(model = url, contentDescription = null, modifier = Modifier.fillMaxSize()) }
        },
        style = MaterialTheme.typography.bodyMedium,
    )
}

private fun thumbSize(url: String): Pair<Float, Float> {
    val (width, height, thumbWidth) = ThumbUrlRegex.find(url)?.destructured ?: return 100f to 150f
    val w = (thumbWidth.toIntOrNull() ?: 200) / 2f
    return w to w * height.toInt() / width.toInt()
}
