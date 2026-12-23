package com.hippo.ehviewer.ui.tools

import androidx.compose.ui.text.AnnotatedString

expect fun annotatedStringFromHtml(html: String): AnnotatedString

expect fun plainTextFromHtml(html: String): CharSequence
