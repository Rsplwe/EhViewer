package com.ehviewer.core.files

import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.io.Sink
import kotlinx.io.Source
import kotlinx.io.buffered
import kotlinx.io.files.Path as IoPath
import kotlinx.io.files.SystemFileSystem as IoFileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSLibraryDirectory
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.posix.O_CREAT
import platform.posix.O_RDONLY
import platform.posix.O_RDWR
import platform.posix.O_TRUNC
import platform.posix.O_WRONLY
import platform.posix.close
import platform.posix.errno
import platform.posix.fstat
import platform.posix.open
import platform.posix.stat
import platform.posix.strerror

actual inline fun <T> Path.read(f: Source.() -> T) = IoFileSystem.source(IoPath(toString())).buffered().use(f)

actual inline fun <T> Path.write(f: Sink.() -> T) = IoFileSystem.sink(IoPath(toString())).buffered().use(f)

private fun userDirectory(directory: NSSearchPathDirectory) = (NSSearchPathForDirectoriesInDomains(directory, NSUserDomainMask, true).first() as String).toPath()

// Visible to the user in the Files app
val documentsDir by lazy { userDirectory(NSDocumentDirectory) }

actual val cacheDir by lazy { userDirectory(NSCachesDirectory) }

actual val filesDir by lazy {
    (userDirectory(NSLibraryDirectory) / "Application Support").also { it.mkdirs() }
}

actual class FileDescriptor(actual val fd: Int) : AutoCloseable {
    actual val statSize: Long
        get() = memScoped {
            val stat = alloc<stat>()
            check(fstat(fd, stat.ptr) == 0) { "fstat failed: ${strerror(errno)?.toKString()}" }
            stat.st_size
        }

    actual override fun close() {
        close(fd)
    }
}

actual fun Path.openFileDescriptor(mode: String): FileDescriptor {
    val flags = when (mode) {
        "r" -> O_RDONLY
        "w", "wt" -> O_WRONLY or O_CREAT or O_TRUNC
        "rw" -> O_RDWR or O_CREAT
        else -> error("Unsupported mode: $mode")
    }
    val fd = open(toString(), flags, 0x1A4) // 0644
    if (fd < 0) throw IOException("Failed to open $this: ${strerror(errno)?.toKString()}")
    return FileDescriptor(fd)
}
