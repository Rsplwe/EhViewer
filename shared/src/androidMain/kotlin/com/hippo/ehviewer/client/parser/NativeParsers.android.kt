@file:JvmName("NativeParsers")

package com.hippo.ehviewer.client.parser

import com.hippo.ehviewer.util.ByteBuffer

actual external fun parseFav(body: ByteBuffer, size: Int): Int

actual external fun parseLimit(body: ByteBuffer, size: Int): Int

actual external fun parseGalleryInfoList(body: ByteBuffer, size: Int): Int

actual external fun parseGalleryDetail(body: ByteBuffer, size: Int): Int

actual external fun parseGalleryComments(body: ByteBuffer, size: Int): Int

actual external fun parseGalleryPreviews(body: ByteBuffer, size: Int): Int

actual external fun parseVoteTag(body: ByteBuffer, size: Int): Int

actual external fun parseEventPane(body: ByteBuffer, size: Int): Int

actual external fun parseTorrent(body: ByteBuffer, size: Int): Int

actual external fun parseFavCat(body: ByteBuffer, size: Int): Int

actual external fun parseArchives(body: ByteBuffer, size: Int): Int

actual external fun parseArchivesWithFunds(body: ByteBuffer, size: Int): Int

actual external fun parseArchiveDownloadUrl(body: ByteBuffer, size: Int): Int

actual external fun parseProfileUrl(body: ByteBuffer, size: Int): Int

actual external fun parseProfile(body: ByteBuffer, size: Int): Int
