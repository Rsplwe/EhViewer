@file:JvmName("ArchiveKt")

package com.hippo.ehviewer.jni

import com.hippo.ehviewer.util.ByteBuffer

actual external fun releaseByteBuffer(buffer: ByteBuffer)
actual external fun openArchive(fd: Int, size: Long, sortEntries: Boolean): Int
actual external fun extractToByteBuffer(index: Int): ByteBuffer?
actual external fun extractToFd(index: Int, fd: Int): Boolean
actual external fun getExtension(index: Int): String
actual external fun needPassword(): Boolean
actual external fun providePassword(str: String): Boolean
actual external fun closeArchive()
actual external fun archiveFdBatch(fdBatch: IntArray, names: Array<String>, arcFd: Int, size: Int)
