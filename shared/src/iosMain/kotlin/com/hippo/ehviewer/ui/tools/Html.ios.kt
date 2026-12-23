package com.hippo.ehviewer.ui.tools

import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

private val TokenRegex = Regex("<(/?)([a-zA-Z0-9]+)([^>]*)>|&(#x?[0-9a-fA-F]+|[a-zA-Z]+);|[^<&]+|.", RegexOption.DOT_MATCHES_ALL)
private val HrefRegex = Regex("href=[\"']([^\"']*)")
private val SrcRegex = Regex("src=[\"']([^\"']*)")
private val WhitespaceRegex = Regex("\\s+")
private val VoidTags = setOf("br", "img", "hr")
private val Entities = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "apos" to "'", "nbsp" to "\u00A0", "times" to "×")

private fun decodeEntity(name: String) = when {
    name.startsWith("#x", ignoreCase = true) -> name.drop(2).toIntOrNull(16)?.let(::codePointToString)
    name.startsWith("#") -> name.drop(1).toIntOrNull()?.let(::codePointToString)
    else -> Entities[name]
} ?: "&$name;"

private fun codePointToString(codePoint: Int) = if (codePoint < 0x10000) {
    codePoint.toChar().toString()
} else {
    val offset = codePoint - 0x10000
    charArrayOf((0xD800 + (offset shr 10)).toChar(), (0xDC00 + (offset and 0x3FF)).toChar()).concatToString()
}

private fun unescape(text: String) = text.replace(Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z]+);")) { decodeEntity(it.groupValues[1]) }

private fun styleOf(tag: String, attributes: String) = when (tag) {
    "b", "strong" -> SpanStyle(fontWeight = FontWeight.Bold)
    "i", "em" -> SpanStyle(fontStyle = FontStyle.Italic)
    "u" -> SpanStyle(textDecoration = TextDecoration.Underline)
    "s", "del", "strike" -> SpanStyle(textDecoration = TextDecoration.LineThrough)
    "span" -> when {
        "line-through" in attributes -> SpanStyle(textDecoration = TextDecoration.LineThrough)
        "underline" in attributes -> SpanStyle(textDecoration = TextDecoration.Underline)
        "bold" in attributes -> SpanStyle(fontWeight = FontWeight.Bold)
        "italic" in attributes -> SpanStyle(fontStyle = FontStyle.Italic)
        else -> SpanStyle()
    }
    else -> SpanStyle()
}

/**
 * Supports the subset of HTML used by comments. Links become annotations created by [link],
 * images become inline contents with their URL as id.
 */
internal fun AnnotatedString.Builder.appendHtml(html: String, link: ((String) -> LinkAnnotation)? = null, onImage: ((String) -> Unit)? = null) {
    val openTags = ArrayDeque<Pair<String, Int>>()
    TokenRegex.findAll(html).forEach { token ->
        val (closing, rawTag, attributes, entity) = token.destructured
        val tag = rawTag.lowercase()
        when {
            entity.isNotEmpty() -> append(decodeEntity(entity))
            tag.isEmpty() -> append(token.value.replace(WhitespaceRegex, " "))
            closing.isNotEmpty() -> if (openTags.any { it.first == tag }) {
                while (true) {
                    val (name, index) = openTags.removeLast()
                    pop(index)
                    if (name == tag) break
                }
            }
            tag == "br" -> append('\n')
            tag == "img" -> if (onImage != null) {
                SrcRegex.find(attributes)?.let {
                    val src = unescape(it.groupValues[1])
                    appendInlineContent(src)
                    onImage(src)
                }
            }
            tag !in VoidTags -> {
                val href = if (tag == "a") HrefRegex.find(attributes)?.let { unescape(it.groupValues[1]) } else null
                openTags += tag to if (href != null && link != null) pushLink(link(href)) else pushStyle(styleOf(tag, attributes))
            }
        }
    }
    while (openTags.isNotEmpty()) pop(openTags.removeLast().second)
}

actual fun annotatedStringFromHtml(html: String) = buildAnnotatedString { appendHtml(html, { LinkAnnotation.Url(it) }) }

actual fun plainTextFromHtml(html: String): CharSequence = buildAnnotatedString { appendHtml(html) }.text
