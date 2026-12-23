package com.hippo.ehviewer.util

import com.ehviewer.core.files.cacheDir
import com.ehviewer.core.files.exists
import com.ehviewer.core.files.filesDir
import com.ehviewer.core.files.isDirectory
import com.ehviewer.core.files.mkdirs
import com.hippo.ehviewer.BuildConfig
import com.hippo.ehviewer.client.parser.ParserUtils
import okio.Path

fun Path.ensureDirectory() = if (exists()) isDirectory else mkdirs().let { true }

/**
 * Directories visible to the user, or null if they are currently unavailable.
 */
expect val externalFilesDir: Path?

expect val externalCacheDir: Path?

expect val supportedAbi: String

object AppConfig {
    const val APP_DIRNAME = "EhViewer"
    private const val DOWNLOAD = "download"
    private const val TEMP = "temp"
    private const val PARSE_ERROR = "parse_error"
    private const val CRASH = "crash"
    private const val TAG_TRANSLATIONS = "tag-translations"

    val isBenchmark = "nonMinified" in BuildConfig.BUILD_TYPE || "benchmark" in BuildConfig.BUILD_TYPE

    fun matchVariant(name: String) = supportedAbi in name

    val commitTime = ParserUtils.formatDate(BuildConfig.COMMIT_TIME * 1000)

    private fun getDirInExternalAppDir(filename: String, create: Boolean = true) = externalFilesDir?.let { dir ->
        (dir / filename).takeIf { if (create) it.ensureDirectory() else it.isDirectory }
    }

    val defaultDownloadDir
        get() = getDirInExternalAppDir(DOWNLOAD, false)
    val externalTempPersistDir
        get() = getDirInExternalAppDir(TEMP)
    val externalParseErrorDir
        get() = getDirInExternalAppDir(PARSE_ERROR)
    val externalCrashDir
        get() = getDirInExternalAppDir(CRASH)
    val tagTranslationsDir
        get() = (filesDir / TAG_TRANSLATIONS).apply { check(ensureDirectory()) }

    // Following locations will be clear on app startup
    val tempDir
        get() = (cacheDir / TEMP).apply { check(ensureDirectory()) }
    val externalTempDir
        get() = externalCacheDir?.let { it / TEMP }?.apply { check(ensureDirectory()) }
}
