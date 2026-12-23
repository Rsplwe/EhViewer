package com.hippo.ehviewer.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.app.UiModeManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
import android.provider.Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS
import android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.net.toUri
import com.ehviewer.core.files.isDirectory
import com.ehviewer.core.files.list
import com.ehviewer.core.files.mkdirs
import com.ehviewer.core.files.toOkioPath
import com.ehviewer.core.files.toUri
import com.ehviewer.core.files.write
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.res.stringResource
import com.ehviewer.core.util.isAtLeastO
import com.ehviewer.core.util.isAtLeastP
import com.ehviewer.core.util.isAtLeastQ
import com.ehviewer.core.util.isAtLeastS
import com.ehviewer.core.util.isAtLeastT
import com.ehviewer.core.util.launchIO
import com.ehviewer.core.util.logcat
import com.hippo.ehviewer.BuildConfig
import com.hippo.ehviewer.download.downloadLocation
import com.hippo.ehviewer.ui.keepNoMediaFileStatus
import com.hippo.ehviewer.ui.settings.Preference
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.ui.tools.observed
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.jvm.javaio.toInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.asSource
import okio.Path
import okio.Path.Companion.toOkioPath
import splitties.systemservices.connectivityManager
import splitties.systemservices.downloadManager
import splitties.systemservices.uiModeManager

private const val URI_FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

actual fun applyTheme(theme: Int) {
    if (isAtLeastS) {
        val mode = when (theme) {
            AppCompatDelegate.MODE_NIGHT_NO -> UiModeManager.MODE_NIGHT_NO
            AppCompatDelegate.MODE_NIGHT_YES -> UiModeManager.MODE_NIGHT_YES
            else -> UiModeManager.MODE_NIGHT_AUTO
        }
        uiModeManager.setApplicationNightMode(mode)
    }
    AppCompatDelegate.setDefaultNightMode(theme)
}

actual fun imageCacheSize(min: Int, max: Int) = if (isAtLeastO) {
    (OSUtils.totalMemory / 8).toInt().coerceIn(min, max)
} else {
    (OSUtils.appMaxMemory / 3 * 2).toInt()
}

actual val isClipboardNotifiedBySystem = isAtLeastT

actual fun Path.toCoilModel(): Any = toUri()

actual val Path.displayPath
    get() = toUri().displayPath

context(ctx: Context)
actual suspend fun requestNotificationPermission() {
    if (isAtLeastT) {
        requestPermission(Manifest.permission.POST_NOTIFICATIONS)
    }
}

context(ctx: Context)
actual suspend fun pickImage() = pickVisualMedia(ImageOnly)?.toOkioPath()

context(ctx: Context)
actual suspend fun openDocument(mimeType: String) = awaitActivityResult(ActivityResultContracts.GetContent(), mimeType)?.toOkioPath()

context(ctx: Context)
actual suspend fun createDocument(mimeType: String, name: String) = awaitActivityResult(ActivityResultContracts.CreateDocument(mimeType), name)?.toOkioPath()

context(ctx: Context)
actual suspend fun finishDocument(path: Path) = Unit

context(ctx: Context)
actual fun openExternalUrl(url: String, mimeType: String?): Boolean = try {
    ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(url.toUri(), mimeType))
    true
} catch (_: ActivityNotFoundException) {
    false
}

context(ctx: Context)
actual fun enqueueSystemDownload(url: String, name: String) {
    val r = DownloadManager.Request(url.toUri())
    r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, AppConfig.APP_DIRNAME + "/" + name)
    r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    downloadManager.enqueue(r)
}

context(ctx: Context)
actual fun openByDefaultSettings() = with(ctx) {
    try {
        @SuppressLint("InlinedApi")
        val intent = Intent(
            ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
            "package:$packageName".toUri(),
        )
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        val intent = Intent(
            ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:$packageName".toUri(),
        )
        startActivity(intent)
    }
}

actual fun Context.isTagTranslatable() = resources.getBoolean(com.hippo.ehviewer.shared.R.bool.tag_translatable)

actual val Throwable.displayMessage
    get() = message

actual val isNetworkAvailable
    get() = connectivityManager.activeNetwork != null

actual val isActiveNetworkMetered
    get() = connectivityManager.isActiveNetworkMetered

actual val canOpenInternetSettings = isAtLeastQ

context(ctx: Context)
actual fun openInternetSettings() = ctx.startActivity(Intent(ACTION_INTERNET_CONNECTIVITY))

@Composable
actual fun hasDisplayCutout(): Boolean {
    val view = LocalView.current
    return remember(view) { isAtLeastP && view.rootWindowInsets.displayCutout != null }
}

actual val stableSystemBars: WindowInsets
    @Composable
    get() = WindowInsets.systemBarsIgnoringVisibility

actual val needsEmptyTextFieldWorkaround = !isAtLeastP

@Composable
actual fun ReportDrawnWhen(predicate: () -> Boolean) = androidx.activity.compose.ReportDrawnWhen(predicate)

actual val isHardwareBitmapSupported = isAtLeastO

context(ctx: Context)
actual fun dumpLog(file: Path): Unit = with(ctx) {
    val uri = file.toUri()
    grantUriPermission(BuildConfig.APPLICATION_ID, uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    contentResolver.openOutputStream(uri)?.use { outputStream ->
        val files = listOfNotNull(AppConfig.externalParseErrorDir, AppConfig.externalCrashDir).flatMap(Path::list).map(Path::toFile)
        ZipOutputStream(outputStream).use { zipOs ->
            files.forEach { file ->
                if (!file.isFile) return@forEach
                val entry = ZipEntry(file.name)
                zipOs.putNextEntry(entry)
                file.inputStream().use { it.copyTo(zipOs) }
            }
            val logcatEntry = ZipEntry("logcat-" + ReadableTime.getFilenamableTime() + ".txt")
            zipOs.putNextEntry(logcatEntry)
            CrashHandler.collectInfo(zipOs.writer())
            Runtime.getRuntime().exec("logcat -d").inputStream.use { it.copyTo(zipOs) }
        }
    }
}

@Composable
context(_: Context, _: DialogState, _: CoroutineScope)
actual fun DownloadLocationPreference(onError: () -> Unit) {
    var downloadLocationState by ::downloadLocation.observed
    val selectDownloadDirLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
        treeUri?.run {
            launchIO {
                contextOf<Context>().contentResolver.runCatching {
                    persistedUriPermissions.forEach {
                        releasePersistableUriPermission(it.uri, URI_FLAGS)
                    }
                    takePersistableUriPermission(treeUri, URI_FLAGS)
                    val path = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri)).toOkioPath()
                    check(path.isDirectory) { "$path is not a directory" }
                    keepNoMediaFileStatus(path) // Check if the directory is writable
                    downloadLocationState = path
                }.onFailure {
                    logcat(it)
                    onError()
                }
            }
        }
    }
    Preference(
        title = stringResource(id = R.string.settings_download_download_location),
        summary = downloadLocationState.displayPath,
    ) {
        launchIO {
            val defaultDownloadDir = AppConfig.defaultDownloadDir
            if (defaultDownloadDir?.toFile()?.delete() == false) {
                val path = defaultDownloadDir
                awaitConfirmationOrCancel(
                    confirmText = R.string.pick_new_download_location,
                    dismissText = if (downloadLocationState != path) {
                        R.string.reset_download_location
                    } else {
                        R.string.cancel
                    },
                    title = R.string.waring,
                    onCancelButtonClick = {
                        if (downloadLocationState != path) {
                            contextOf<Context>().contentResolver.run {
                                persistedUriPermissions.forEach {
                                    releasePersistableUriPermission(it.uri, URI_FLAGS)
                                }
                            }
                            downloadLocationState = path
                        }
                    },
                ) {
                    Text(stringResource(id = R.string.default_download_dir_not_empty))
                }
            }
            try {
                selectDownloadDirLauncher.launch(null)
            } catch (_: ActivityNotFoundException) {
                // Best effort for devices without DocumentsUI
                if (!isAtLeastQ && requestPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    runCatching {
                        val path = Environment.getExternalStorageDirectory().toOkioPath() / AppConfig.APP_DIRNAME
                        path.mkdirs()
                        check(path.isDirectory) { "$path is not a directory" }
                        keepNoMediaFileStatus(path) // Check if the directory is writable
                        downloadLocationState = path
                        return@launchIO
                    }.onFailure {
                        logcat(it)
                    }
                }
                onError()
            }
        }
    }
}

actual val isSelfUpdateSupported = true

actual suspend fun unzipSingleFile(response: HttpResponse, file: Path) {
    response.bodyAsChannel().toInputStream().use { stream ->
        ZipInputStream(stream).use { zip ->
            zip.nextEntry
            file.write { transferFrom(zip.asSource()) }
        }
    }
}

context(ctx: Context)
actual suspend fun installPackage(file: Path) = installPackage(file.toFile())
