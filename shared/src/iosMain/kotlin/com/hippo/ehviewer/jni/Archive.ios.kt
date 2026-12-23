package com.hippo.ehviewer.jni

import com.hippo.ehviewer.native.eh_archive_fd_batch
import com.hippo.ehviewer.native.eh_close_archive
import com.hippo.ehviewer.native.eh_extract_to_buffer
import com.hippo.ehviewer.native.eh_extract_to_fd
import com.hippo.ehviewer.native.eh_get_extension
import com.hippo.ehviewer.native.eh_need_password
import com.hippo.ehviewer.native.eh_open_archive
import com.hippo.ehviewer.native.eh_provide_password
import com.hippo.ehviewer.native.eh_release_buffer
import com.hippo.ehviewer.util.ByteBuffer
import com.hippo.ehviewer.util.HeapByteBuffer
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.refTo
import kotlinx.cinterop.toCStringArray
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value
import platform.posix.int64_tVar

// The native buffer is copied and released right after extraction
actual fun releaseByteBuffer(buffer: ByteBuffer) = Unit

actual fun openArchive(fd: Int, size: Long, sortEntries: Boolean) = eh_open_archive(fd, size, sortEntries)

actual fun extractToByteBuffer(index: Int): ByteBuffer? = memScoped {
    val size = alloc<int64_tVar>()
    val address = eh_extract_to_buffer(index, size.ptr) ?: return null
    val bytes = address.readBytes(size.value.toInt())
    eh_release_buffer(address)
    HeapByteBuffer(bytes, bytes.size)
}

actual fun extractToFd(index: Int, fd: Int) = eh_extract_to_fd(index, fd)

actual fun getExtension(index: Int) = eh_get_extension(index)!!.toKString()

actual fun needPassword() = eh_need_password()

actual fun providePassword(str: String) = eh_provide_password(str)

actual fun closeArchive() = eh_close_archive()

actual fun archiveFdBatch(fdBatch: IntArray, names: Array<String>, arcFd: Int, size: Int) = memScoped {
    eh_archive_fd_batch(fdBatch.refTo(0), names.toCStringArray(this), arcFd, size)
}
