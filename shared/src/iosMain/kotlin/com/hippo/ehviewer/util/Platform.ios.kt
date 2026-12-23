package com.hippo.ehviewer.util

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import com.ehviewer.core.files.delete
import com.ehviewer.core.files.documentsDir
import com.ehviewer.core.files.exists
import com.ehviewer.core.files.list
import com.ehviewer.core.files.openFileDescriptor
import com.ehviewer.core.files.sendTo
import com.ehviewer.core.files.writeText
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.res.getString
import com.ehviewer.core.ui.res.stringResource
import com.ehviewer.core.ui.util.IosSystemUiController
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.withUIContext
import com.hippo.ehviewer.download.downloadLocation
import com.hippo.ehviewer.jni.archiveFdBatch
import com.hippo.ehviewer.ui.MainActivity
import com.hippo.ehviewer.ui.settings.Preference
import com.hippo.ehviewer.ui.tools.DialogState
import dev.icerock.moko.resources.desc.StringDesc
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import io.ktor.client.statement.HttpResponse
import kotlin.coroutines.resume
import kotlin.system.exitProcess
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import okio.HashingSource
import okio.Path
import okio.Path.Companion.toPath
import okio.blackholeSink
import okio.buffer
import okio.use
import platform.CoreFoundation.CFRelease
import platform.Foundation.NSLocale
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSThread
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Foundation.localizedStringForLocaleIdentifier
import platform.Foundation.preferredLanguages
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.SystemConfiguration.SCNetworkReachabilityCreateWithAddress
import platform.SystemConfiguration.SCNetworkReachabilityFlagsVar
import platform.SystemConfiguration.SCNetworkReachabilityGetFlags
import platform.SystemConfiguration.kSCNetworkReachabilityFlagsConnectionRequired
import platform.SystemConfiguration.kSCNetworkReachabilityFlagsIsWWAN
import platform.SystemConfiguration.kSCNetworkReachabilityFlagsReachable
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIPasteboard
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_sync
import platform.posix.AF_INET
import platform.posix.sockaddr_in

/**
 * Most of UIKit is only available on the main thread, while some callers run in the background.
 */
internal fun <T> runOnMainThread(block: () -> T): T {
    if (NSThread.isMainThread) return block()
    var result: Result<T>? = null
    dispatch_sync(dispatch_get_main_queue()) { result = runCatching(block) }
    return result!!.getOrThrow()
}

// region Presentation

internal val topViewController: UIViewController
    get() {
        var controller = IosSystemUiController.rootViewController!!
        while (true) controller = controller.presentedViewController?.takeUnless { it.isBeingDismissed() } ?: return controller
    }

internal fun presentShareSheet(items: List<Any>) {
    val presenter = topViewController
    val controller = UIActivityViewController(items, null)
    // Required on iPad
    controller.popoverPresentationController?.apply {
        sourceView = presenter.view
        sourceRect = presenter.view.bounds
    }
    presenter.presentViewController(controller, true, null)
}

// Delegates are weakly referenced by UIKit
private val activeDelegates = mutableSetOf<NSObject>()

private class DocumentPickerDelegate(private val onResult: (NSURL?) -> Unit) :
    NSObject(),
    UIDocumentPickerDelegateProtocol {
    private fun finish(url: NSURL?) {
        if (activeDelegates.remove(this)) onResult(url)
    }

    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) = finish(didPickDocumentsAtURLs.firstOrNull() as NSURL?)

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = finish(null)
}

private suspend fun UIDocumentPickerViewController.await() = withUIContext {
    suspendCancellableCoroutine { cont ->
        val delegate = DocumentPickerDelegate { cont.resume(it) }
        activeDelegates += delegate
        this@await.delegate = delegate
        topViewController.presentViewController(this@await, true, null)
    }
}

private class ImagePickerDelegate(private val onResult: (PHPickerResult?) -> Unit) :
    NSObject(),
    PHPickerViewControllerDelegateProtocol {
    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, null)
        if (activeDelegates.remove(this)) onResult(didFinishPicking.firstOrNull() as PHPickerResult?)
    }
}

// endregion

infix fun Path.moveOrCopyTo(target: Path) {
    if (target.exists()) target.delete()
    this sendTo target
}

actual fun applyTheme(theme: Int) {
    IosSystemUiController.rootViewController?.overrideUserInterfaceStyle = when (theme) {
        1 -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        2 -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
        else -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
    }
}

// The memory limit of an application is about half of the physical memory
actual fun imageCacheSize(min: Int, max: Int) = (NSProcessInfo.processInfo.physicalMemory.toLong() / 16).coerceIn(min.toLong(), max.toLong()).toInt()

actual val isClipboardNotifiedBySystem = false

actual fun copyTextToClipboard(text: CharSequence?, isSensitive: Boolean) {
    UIPasteboard.generalPasteboard.string = text?.toString()
}

context(ctx: Context)
actual fun addTextToClipboard(text: CharSequence?, useToast: Boolean) {
    copyTextToClipboard(text, false)
    (ctx as? MainActivity)?.showTip(ctx.getString(R.string.copied_to_clipboard), useToast)
}

private var lastChangeCount = -1L

// Reading the pasteboard asks the user for permission, so only do it if there is a new URL
actual fun Context.getUrlFromClipboard(): String? = with(UIPasteboard.generalPasteboard) {
    if (changeCount == lastChangeCount || !hasURLs) return null
    lastChangeCount = changeCount
    URL?.absoluteString
}

// Applications can't start themselves again
context(ctx: Context)
actual fun restartApplication() {
    exitProcess(0)
}

private const val KEY_LANGUAGES = "AppleLanguages"
private val SupportedLanguages = listOf("en", "zh-CN", "zh-HK", "zh-TW", "es", "ja", "ko", "fr", "de", "th", "tr", "nb-NO")

context(ctx: Context)
actual fun getLanguages(): Map<String, String> = buildMap {
    put("system", ctx.getString(R.string.app_language_system))
    SupportedLanguages.forEach { tag ->
        put(tag, NSLocale(localeIdentifier = tag).localizedStringForLocaleIdentifier(tag).replaceFirstChar { it.titlecase() })
    }
}

private const val KEY_APP_LANGUAGE = "app_language"

actual fun getAppLanguage(): String = NSUserDefaults.standardUserDefaults.stringForKey(KEY_APP_LANGUAGE) ?: "system"

actual fun setAppLanguage(language: String) {
    with(NSUserDefaults.standardUserDefaults) {
        if (language == "system") {
            removeObjectForKey(KEY_APP_LANGUAGE)
            removeObjectForKey(KEY_LANGUAGES)
        } else {
            setObject(language, KEY_APP_LANGUAGE)
            setObject(listOf(language), KEY_LANGUAGES)
        }
    }
    restoreAppLanguage()
}

internal fun restoreAppLanguage() {
    val language = getAppLanguage()
    StringDesc.localeType = if (language == "system") StringDesc.LocaleType.System else StringDesc.LocaleType.Custom(language)
}

actual fun Context.isTagTranslatable(): Boolean {
    val language = getAppLanguage().takeUnless { it == "system" } ?: NSLocale.preferredLanguages.firstOrNull() as String?
    return language?.startsWith("zh") == true
}

actual fun Path.toCoilModel(): Any = this

actual val Path.displayPath: String?
    get() {
        val path = toString()
        val documents = documentsDir.toString()
        return if (path.startsWith(documents)) AppConfig.APP_DIRNAME + path.removePrefix(documents) else name
    }

actual val Path.displayName: String
    get() = name

actual fun Path.sha1(): String = HashingSource.sha1(okio.FileSystem.SYSTEM.source(this)).use { source ->
    source.buffer().readAll(blackholeSink())
    source.hash.hex()
}

context(ctx: Context)
actual suspend fun requestNotificationPermission() {
    suspendCancellableCoroutine { cont ->
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, _ -> cont.resume(Unit) }
    }
}

context(ctx: Context)
actual suspend fun pickImage(): Path? {
    val result = withUIContext {
        suspendCancellableCoroutine<PHPickerResult?> { cont ->
            val configuration = PHPickerConfiguration().apply { filter = PHPickerFilter.imagesFilter }
            val delegate = ImagePickerDelegate { cont.resume(it) }
            activeDelegates += delegate
            val controller = PHPickerViewController(configuration)
            controller.delegate = delegate
            topViewController.presentViewController(controller, true, null)
        }
    } ?: return null
    return suspendCancellableCoroutine { cont ->
        // The file is deleted once the callback returns
        result.itemProvider.loadFileRepresentationForTypeIdentifier(UTTypeImage.identifier) { url, _ ->
            val source = url?.path?.toPath()
            cont.resume(source?.let { (AppConfig.tempDir / it.name).also { target -> source moveOrCopyTo target } })
        }
    }
}

context(ctx: Context)
actual suspend fun openDocument(mimeType: String): Path? {
    val url = withUIContext { UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeItem), asCopy = true) }.await()
    return url?.path?.toPath()
}

context(ctx: Context)
actual suspend fun createDocument(mimeType: String, name: String): Path? = AppConfig.tempDir / FileUtils.sanitizeFilename(name)

context(ctx: Context)
actual suspend fun finishDocument(path: Path) {
    val url = NSURL.fileURLWithPath(path.toString())
    withUIContext { UIDocumentPickerViewController(forExportingURLs = listOf(url), asCopy = true) }.await()
    path.delete()
}

context(ctx: Context)
actual fun openExternalUrl(url: String, mimeType: String?): Boolean {
    val nsUrl = NSURL(string = url)
    return runOnMainThread {
        with(UIApplication.sharedApplication) {
            canOpenURL(nsUrl).also { if (it) openURL(nsUrl, emptyMap<Any?, Any>(), null) }
        }
    }
}

// Safari handles downloads
context(ctx: Context)
actual fun enqueueSystemDownload(url: String, name: String) {
    openExternalUrl(url)
}

context(ctx: Context)
actual fun openByDefaultSettings() {
    openExternalUrl(UIApplicationOpenSettingsURLString)
}

actual object AppHelper {
    actual fun share(from: MainActivity, text: String?): Boolean {
        presentShareSheet(listOf(NSURL(string = text.orEmpty())))
        return true
    }
}

// The message contains the whole user info of the error, which leaves no space for anything else on the screen
actual val Throwable.displayMessage: String?
    get() = generateSequence(this) { it.cause }.firstNotNullOfOrNull { it as? DarwinHttpRequestException }?.origin?.localizedDescription ?: message

// Checks the default route instead of a host, which would block on DNS
private fun reachabilityFlags(): UInt = memScoped {
    val address = alloc<sockaddr_in>().apply {
        sin_len = sizeOf<sockaddr_in>().toUByte()
        sin_family = AF_INET.toUByte()
    }
    val reachability = SCNetworkReachabilityCreateWithAddress(null, address.ptr.reinterpret()) ?: return 0u
    val flags = alloc<SCNetworkReachabilityFlagsVar>()
    val success = SCNetworkReachabilityGetFlags(reachability, flags.ptr)
    CFRelease(reachability)
    if (success) flags.value else 0u
}

actual val isNetworkAvailable: Boolean
    get() = reachabilityFlags().let { it and kSCNetworkReachabilityFlagsReachable != 0u && it and kSCNetworkReachabilityFlagsConnectionRequired == 0u }

actual val isActiveNetworkMetered: Boolean
    get() = reachabilityFlags() and kSCNetworkReachabilityFlagsIsWWAN != 0u

actual val canOpenInternetSettings = false

context(ctx: Context)
actual fun openInternetSettings() = Unit

@Composable
actual fun hasDisplayCutout() = false

actual val stableSystemBars: WindowInsets
    @Composable
    get() = WindowInsets.systemBars

actual val needsEmptyTextFieldWorkaround = false

@Composable
actual fun ReportDrawnWhen(predicate: () -> Boolean) = Unit

actual val isHardwareBitmapSupported = false

context(ctx: Context)
actual fun dumpLog(file: Path) {
    val info = (AppConfig.tempDir / "info.txt").apply { writeText(CrashHandler.collectInfo()) }
    val files = listOfNotNull(AppConfig.externalParseErrorDir, AppConfig.externalCrashDir).flatMap(Path::list) + info
    val sources = files.map { it.openFileDescriptor("r") }
    try {
        file.openFileDescriptor("rw").use { target ->
            archiveFdBatch(sources.map { it.fd }.toIntArray(), files.map { it.name }.toTypedArray(), target.fd, files.size)
        }
    } finally {
        sources.forEach { it.close() }
    }
}

// The folder of this application in the Files app is the only persistent location available
@Composable
context(_: Context, _: DialogState, _: CoroutineScope)
actual fun DownloadLocationPreference(onError: () -> Unit) = Preference(
    title = stringResource(id = R.string.settings_download_download_location),
    summary = downloadLocation.displayPath,
)

actual val isSelfUpdateSupported = false

actual suspend fun unzipSingleFile(response: HttpResponse, file: Path): Unit = error("Unsupported")

context(ctx: Context)
actual suspend fun installPackage(file: Path): Unit = error("Unsupported")
