package com.hippo.ehviewer.client.parser

import com.hippo.ehviewer.util.ByteBuffer

// Implemented in Rust. Each parser replaces the content of [body] with the result in CBOR and returns its size.

expect fun parseFav(body: ByteBuffer, size: Int): Int

expect fun parseLimit(body: ByteBuffer, size: Int): Int

expect fun parseGalleryInfoList(body: ByteBuffer, size: Int): Int

expect fun parseGalleryDetail(body: ByteBuffer, size: Int): Int

expect fun parseGalleryComments(body: ByteBuffer, size: Int): Int

expect fun parseGalleryPreviews(body: ByteBuffer, size: Int): Int

expect fun parseVoteTag(body: ByteBuffer, size: Int): Int

expect fun parseEventPane(body: ByteBuffer, size: Int): Int

expect fun parseTorrent(body: ByteBuffer, size: Int): Int

expect fun parseFavCat(body: ByteBuffer, size: Int): Int

expect fun parseArchives(body: ByteBuffer, size: Int): Int

expect fun parseArchivesWithFunds(body: ByteBuffer, size: Int): Int

expect fun parseArchiveDownloadUrl(body: ByteBuffer, size: Int): Int

expect fun parseProfileUrl(body: ByteBuffer, size: Int): Int

expect fun parseProfile(body: ByteBuffer, size: Int): Int
