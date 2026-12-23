package com.hippo.ehviewer.jni

import com.hippo.ehviewer.util.ByteBuffer

expect fun releaseByteBuffer(buffer: ByteBuffer)

expect fun openArchive(fd: Int, size: Long, sortEntries: Boolean): Int

expect fun extractToByteBuffer(index: Int): ByteBuffer?

expect fun extractToFd(index: Int, fd: Int): Boolean

expect fun getExtension(index: Int): String

expect fun needPassword(): Boolean

expect fun providePassword(str: String): Boolean

expect fun closeArchive()

expect fun archiveFdBatch(fdBatch: IntArray, names: Array<String>, arcFd: Int, size: Int)
