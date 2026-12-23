package com.hippo.ehviewer.ui.main

import android.graphics.Typeface
import android.text.Html
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.style.URLSpan
import androidx.annotation.ColorInt
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.buildSpannedString
import androidx.core.text.getSpans
import androidx.core.text.inSpans
import androidx.core.text.parseAsHtml
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.GalleryComment
import com.ehviewer.core.ui.res.stringResource
import com.hippo.ehviewer.ui.legacy.CoilImageGetter
import com.hippo.ehviewer.ui.legacy.LinkifyTextView
import com.hippo.ehviewer.util.ReadableTime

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
    val textColor = LocalContentColor.current.toArgb()
    val linkTextColor = MaterialTheme.colorScheme.primary.toArgb()
    val redrawSignal = remember { mutableStateOf(Unit, neverEqualPolicy()) }
    val imageGetter = CoilImageGetter { redrawSignal.value = Unit }
    val commentText = if (showDetails) processComment(comment, imageGetter) else comment.comment.parseAsHtml(imageGetter = imageGetter)
    AndroidView(
        factory = { context ->
            LinkifyTextView(context) { targetUrl.value = it }.apply {
                setTextColor(textColor)
                setLinkTextColor(linkTextColor)
                this.maxLines = maxLines
                if (ellipsis) ellipsize = TextUtils.TruncateAt.END
            }
        },
        modifier = modifier,
    ) { view ->
        view.text = commentText
        redrawSignal.value
    }
}

private inline fun SpannableStringBuilder.withSpans(
    @ColorInt color: Int,
    builderAction: SpannableStringBuilder.() -> Unit,
) = inSpans(
    RelativeSizeSpan(0.8f),
    StyleSpan(Typeface.BOLD),
    ForegroundColorSpan(color),
    builderAction = builderAction,
)

@Composable
private fun processComment(
    comment: GalleryComment,
    imageGetter: Html.ImageGetter,
) = comment.comment.parseAsHtml(imageGetter = imageGetter).let { text ->
    buildSpannedString {
        append(text)
        URL_PATTERN.findAll(text).forEach { result ->
            val start = result.range.first
            val end = result.range.last + 1
            if (getSpans<URLSpan>(start, end).isEmpty()) {
                setSpan(URLSpan(result.groupValues[0]), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        val color = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
        if (comment.id != 0L && comment.score != 0) {
            val score = comment.score
            val scoreString = if (score > 0) "+$score" else score.toString()
            append("  ")
            withSpans(color) {
                append(scoreString)
            }
        }
        if (comment.lastEdited != 0L) {
            append("\n\n")
            withSpans(color) {
                append(
                    stringResource(
                        R.string.last_edited,
                        ReadableTime.getTimeAgo(comment.lastEdited),
                    ),
                )
            }
        }
    }
}
