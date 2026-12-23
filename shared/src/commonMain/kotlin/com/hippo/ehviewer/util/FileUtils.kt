/*
 * Copyright (C) 2015 Hippo Seven
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hippo.ehviewer.util

import com.ehviewer.core.files.delete
import com.ehviewer.core.files.list
import com.ehviewer.core.files.metadataOrNull
import com.ehviewer.core.files.write
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.InternalAPI
import io.ktor.utils.io.rethrowCloseCauseIfNeeded
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong
import okio.Path

object FileUtils {
    // Workaround for filename length limit on some devices
    // https://github.com/FooIbar/EhViewer/issues/2607
    private const val MAX_FILENAME_BYTES = 200

    /**
     * Convert byte to human readable string.
     *
     * @param bytes the bytes to convert
     * @return the human readable string
     */
    fun humanReadableByteCount(bytes: Long): String {
        val units = "KMGTPE"
        var exp = -1
        var result = bytes.toDouble()
        while (result >= 1024.0 && exp < units.length - 1) {
            exp++
            result /= 1024.0
        }
        return if (exp == -1) "$bytes B" else "${result.toFixed(1)} ${units[exp]}iB"
    }

    fun cleanupDirectory(dir: Path?, maxFiles: Int = 10) {
        dir?.list()?.sortedByDescending { it.metadataOrNull()?.lastModifiedAtMillis }?.drop(maxFiles)?.forEach { it.delete() }
    }

    private fun isValidFatFilenameChar(c: Char) = when (c.code) {
        in 0x00..0x1F,
        '"'.code,
        '*'.code,
        '/'.code,
        ':'.code,
        '<'.code,
        '>'.code,
        '?'.code,
        '\\'.code,
        '|'.code,
        0x7F,
        -> false
        else -> true
    }

    /**
     * Mutate the given filename to make it valid for a FAT filesystem,
     * replacing any invalid characters with "_".
     *
     * @param name the original filename
     */
    // From https://cs.android.com/android/platform/superproject/main/+/main:frameworks/base/core/java/android/os/FileUtils.java;l=1142;drc=7b647e4ea0e92f33c19b315eaed364ee067ba0aa
    fun sanitizeFilename(name: String): String {
        // Windows does not support filenames ending with a space or a period
        val name = name.trimEnd(' ', '.')
        check(name.isNotEmpty()) { "Invalid filename" }
        return buildString(name.length) {
            name.forEach {
                if (isValidFatFilenameChar(it)) {
                    append(it)
                } else {
                    append('_')
                }
            }
            if (sizeInBytes > MAX_FILENAME_BYTES) {
                while (sizeInBytes > MAX_FILENAME_BYTES - 3) {
                    deleteAt(length / 2)
                }
                insert(length / 2, "...")
            }
        }
    }

    private val StringBuilder.sizeInBytes
        get() = toString().encodeToByteArray().size

    /**
     * Get extension from filename
     *
     * @param filename the complete filename
     * @return null for can't find extension
     */
    fun getExtensionFromFilename(filename: String?) = filename?.substringAfterLast('.', "")?.ifEmpty { null }

    /**
     * Get name from filename
     *
     * @param filename the complete filename
     * @return null for start with . dot
     */
    fun getNameFromFilename(filename: String?) = filename?.substringBeforeLast('.')?.ifEmpty { null }
}

/**
 * Round half up to the given number of decimal digits.
 */
fun Double.toFixed(digits: Int): String {
    val scale = 10.0.pow(digits).toLong()
    val scaled = (abs(this) * scale).roundToLong()
    val sign = if (this < 0 && scaled != 0L) "-" else ""
    val integer = "$sign${scaled / scale}"
    return if (digits == 0) integer else "$integer.${(scaled % scale).toString().padStart(digits, '0')}"
}

@OptIn(InternalAPI::class)
suspend fun ByteReadChannel.copyTo(file: Path) {
    file.write {
        while (!isClosedForRead) {
            transferFrom(readBuffer)
            awaitContent()
        }
        rethrowCloseCauseIfNeeded()
    }
}
