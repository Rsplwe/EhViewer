package com.hippo.ehviewer.util

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.ui.MainActivity
import com.hippo.ehviewer.ui.tools.DialogState
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.CoroutineScope
import okio.Path

expect fun applyTheme(theme: Int)

expect fun imageCacheSize(min: Int, max: Int): Int

/**
 * Whether the system already tells the user that something has been copied to the clipboard.
 */
expect val isClipboardNotifiedBySystem: Boolean

expect fun copyTextToClipboard(text: CharSequence?, isSensitive: Boolean)

context(ctx: Context)
expect fun addTextToClipboard(text: CharSequence?, useToast: Boolean = false)

expect fun Context.getUrlFromClipboard(): String?

context(ctx: Context)
expect fun restartApplication()

context(ctx: Context)
expect fun getLanguages(): Map<String, String>

expect fun getAppLanguage(): String

expect fun setAppLanguage(language: String)

/**
 * Something Coil can load, no matter where the path comes from.
 */
expect fun Path.toCoilModel(): Any

expect val Path.displayPath: String?

expect val Path.displayName: String

expect fun Path.sha1(): String

context(ctx: Context)
expect suspend fun requestNotificationPermission()

context(ctx: Context)
expect suspend fun pickImage(): Path?

context(ctx: Context)
expect suspend fun openDocument(mimeType: String): Path?

/**
 * Lets the user choose where to save a document. The returned path must be passed to [finishDocument] once written.
 */
context(ctx: Context)
expect suspend fun createDocument(mimeType: String, name: String): Path?

context(ctx: Context)
expect suspend fun finishDocument(path: Path)

/**
 * Opens [url] with an external application, returns false if there isn't any.
 */
context(ctx: Context)
expect fun openExternalUrl(url: String, mimeType: String? = null): Boolean

/**
 * Downloads a file outside of the application.
 */
context(ctx: Context)
expect fun enqueueSystemDownload(url: String, name: String)

context(ctx: Context)
expect fun openByDefaultSettings()

expect object AppHelper {
    fun share(from: MainActivity, text: String?): Boolean
}

/**
 * Whether there are tag translations for the language of the application.
 */
expect fun Context.isTagTranslatable(): Boolean

/**
 * The message of this exception without details that are only useful for debugging.
 */
expect val Throwable.displayMessage: String?

expect val isNetworkAvailable: Boolean

expect val isActiveNetworkMetered: Boolean

/**
 * Whether [openInternetSettings] does something.
 */
expect val canOpenInternetSettings: Boolean

context(ctx: Context)
expect fun openInternetSettings()

/**
 * Whether the content can be laid out around a cutout, which is always the case on iOS.
 */
@Composable
expect fun hasDisplayCutout(): Boolean

/**
 * Insets of the system bars even if they are hidden.
 */
@get:Composable
expect val stableSystemBars: WindowInsets

expect val needsEmptyTextFieldWorkaround: Boolean

/**
 * Reports the time to full display once [predicate] returns true.
 */
@Composable
expect fun ReportDrawnWhen(predicate: () -> Boolean)

expect val isHardwareBitmapSupported: Boolean

/**
 * Writes logs and information about the device to [file] in ZIP format.
 */
context(ctx: Context)
expect fun dumpLog(file: Path)

/**
 * Shows the location of downloads and lets the user change it if possible.
 */
@Composable
context(_: Context, _: DialogState, _: CoroutineScope)
expect fun DownloadLocationPreference(onError: () -> Unit)

/**
 * Whether the application is able to replace itself by a newer version.
 */
expect val isSelfUpdateSupported: Boolean

/**
 * Extracts the only file inside an archive downloaded from [response] to [file].
 */
expect suspend fun unzipSingleFile(response: HttpResponse, file: Path)

context(ctx: Context)
expect suspend fun installPackage(file: Path)
