package com.hippo.ehviewer.ui.tools

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.core.text.parseAsHtml

actual fun annotatedStringFromHtml(html: String) = AnnotatedString.fromHtml(html)

actual fun plainTextFromHtml(html: String): CharSequence = html.parseAsHtml()
