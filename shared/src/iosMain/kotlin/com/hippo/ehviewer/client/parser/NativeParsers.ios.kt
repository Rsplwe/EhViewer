package com.hippo.ehviewer.client.parser

import com.hippo.ehviewer.native.eh_last_error
import com.hippo.ehviewer.native.eh_parse_archive_url
import com.hippo.ehviewer.native.eh_parse_archives
import com.hippo.ehviewer.native.eh_parse_archives_with_funds
import com.hippo.ehviewer.native.eh_parse_comments
import com.hippo.ehviewer.native.eh_parse_event_pane
import com.hippo.ehviewer.native.eh_parse_fav
import com.hippo.ehviewer.native.eh_parse_fav_cat
import com.hippo.ehviewer.native.eh_parse_gallery_detail
import com.hippo.ehviewer.native.eh_parse_gallery_info_list
import com.hippo.ehviewer.native.eh_parse_limit
import com.hippo.ehviewer.native.eh_parse_previews
import com.hippo.ehviewer.native.eh_parse_profile
import com.hippo.ehviewer.native.eh_parse_profile_url
import com.hippo.ehviewer.native.eh_parse_torrent
import com.hippo.ehviewer.native.eh_parse_vote_tag
import com.hippo.ehviewer.util.ByteBuffer
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned

private inline fun parse(body: ByteBuffer, size: Int, parser: (CPointer<UByteVar>, Int, Int) -> Int): Int {
    val result = body.array.usePinned { parser(it.addressOf(0).reinterpret(), size, body.array.size) }
    if (result < 0) throw RuntimeException(eh_last_error()?.toKString())
    return result
}

actual fun parseFav(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_fav)

actual fun parseLimit(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_limit)

actual fun parseGalleryInfoList(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_gallery_info_list)

actual fun parseGalleryDetail(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_gallery_detail)

actual fun parseGalleryComments(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_comments)

actual fun parseGalleryPreviews(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_previews)

actual fun parseVoteTag(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_vote_tag)

actual fun parseEventPane(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_event_pane)

actual fun parseTorrent(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_torrent)

actual fun parseFavCat(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_fav_cat)

actual fun parseArchives(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_archives)

actual fun parseArchivesWithFunds(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_archives_with_funds)

actual fun parseArchiveDownloadUrl(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_archive_url)

actual fun parseProfileUrl(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_profile_url)

actual fun parseProfile(body: ByteBuffer, size: Int) = parse(body, size, ::eh_parse_profile)
