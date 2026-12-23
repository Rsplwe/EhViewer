package com.hippo.ehviewer.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.GalleryComment
import com.ehviewer.core.ui.res.dimensionResource
import com.ehviewer.core.ui.res.stringResource
import com.hippo.ehviewer.util.ReadableTime

@Composable
fun GalleryCommentCard(
    modifier: Modifier = Modifier,
    comment: GalleryComment,
    onCardClick: () -> Unit,
    onUserClick: () -> Unit,
    onUrlClick: (String) -> Unit,
    maxLines: Int = Int.MAX_VALUE,
    ellipsis: Boolean = false,
    showDetails: Boolean = false,
) = with(comment) {
    val targetUrl = remember { mutableStateOf<String?>(null) }
    Card(
        onClick = {
            targetUrl.value?.also {
                onUrlClick(it)
                targetUrl.value = null
            } ?: onCardClick()
        },
        modifier = modifier,
    ) {
        val margin = dimensionResource(id = com.hippo.ehviewer.R.dimen.keyline_margin)
        Row(
            modifier = Modifier.padding(horizontal = margin, vertical = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.titleSmall) {
                val userText = if (uploader) stringResource(id = R.string.comment_user_uploader, user.orEmpty()) else user.orEmpty()
                Text(
                    text = userText,
                    modifier = Modifier.clickable(onClick = onUserClick),
                )
                Text(
                    text = ReadableTime.getTimeAgo(time),
                )
            }
        }
        CommentText(
            comment = comment,
            showDetails = showDetails,
            maxLines = maxLines,
            ellipsis = ellipsis,
            targetUrl = targetUrl,
            onUrlClick = onUrlClick,
            modifier = Modifier.padding(start = margin, end = margin, bottom = 8.dp),
        )
    }
}

val URL_PATTERN = Regex("(http|https)://[a-z0-9A-Z%-]+(\\.[a-z0-9A-Z%-]+)+(:\\d{1,5})?(/[a-zA-Z0-9-_~:#@!&',;=%/*.?+$\\[\\]()]+)?/?")

/**
 * Renders the HTML of [comment], followed by its score and last edit time if [showDetails] is true.
 *
 * The implementation either reports clicks on links through [onUrlClick], or stores the touched one
 * in [targetUrl] and lets the click pass through to the card.
 */
@Composable
expect fun CommentText(
    comment: GalleryComment,
    showDetails: Boolean,
    maxLines: Int,
    ellipsis: Boolean,
    targetUrl: MutableState<String?>,
    onUrlClick: (String) -> Unit,
    modifier: Modifier = Modifier,
)
