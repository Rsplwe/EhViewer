package com.hippo.ehviewer.ui.reader

import androidx.compose.material3.SnackbarHostState
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.withIOContext
import com.ehviewer.core.util.withUIContext
import com.hippo.ehviewer.client.EhUrl
import com.hippo.ehviewer.gallery.Page
import com.hippo.ehviewer.gallery.PageLoader
import com.hippo.ehviewer.util.AppConfig
import com.hippo.ehviewer.util.createDocument
import com.hippo.ehviewer.util.finishDocument
import com.hippo.ehviewer.util.presentShareSheet
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import moe.tarsin.snackbar
import moe.tarsin.string
import okio.Path
import platform.Foundation.NSURL
import platform.Photos.PHAccessLevelAddOnly
import platform.Photos.PHAssetChangeRequest
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusLimited
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIImage
import platform.UIKit.UIPasteboard

context(loader: PageLoader)
private suspend fun provideImage(index: Int): Path? = withIOContext {
    val dir = AppConfig.externalTempDir
    val name = loader.getImageFilename(index)
    if (dir == null || name == null) null else (dir / name).takeIf { loader.save(index, it) }
}

context(_: SnackbarHostState, ctx: Context, _: PageLoader)
actual suspend fun shareImage(page: Page, info: GalleryInfo?) {
    val file = provideImage(page.index) ?: return snackbar(string(R.string.error_cant_save_image)).let { }
    val items = listOfNotNull(
        NSURL.fileURLWithPath(file.toString()),
        info?.run { NSURL(string = EhUrl.getGalleryDetailUrl(gid, token)) },
    )
    withUIContext { presentShareSheet(items) }
}

context(_: SnackbarHostState, ctx: Context, _: PageLoader)
actual suspend fun copy(page: Page) {
    val image = provideImage(page.index)?.let { UIImage.imageWithContentsOfFile(it.toString()) }
    if (image == null) {
        snackbar(string(R.string.error_cant_save_image))
    } else {
        UIPasteboard.generalPasteboard.image = image
        snackbar(string(R.string.copied_to_clipboard))
    }
}

private suspend fun requestPhotoLibraryAccess() = suspendCancellableCoroutine { cont ->
    PHPhotoLibrary.requestAuthorizationForAccessLevel(PHAccessLevelAddOnly) {
        cont.resume(it == PHAuthorizationStatusAuthorized || it == PHAuthorizationStatusLimited)
    }
}

context(_: SnackbarHostState, ctx: Context, loader: PageLoader)
actual suspend fun save(page: Page) {
    if (!requestPhotoLibraryAccess()) {
        snackbar(string(R.string.permission_denied))
        return
    }
    val file = provideImage(page.index)
    val saved = file != null && suspendCancellableCoroutine { cont ->
        PHPhotoLibrary.sharedPhotoLibrary().performChanges(
            { PHAssetChangeRequest.creationRequestForAssetFromImageAtFileURL(NSURL.fileURLWithPath(file.toString())) },
            { success, _ -> cont.resume(success) },
        )
    }
    snackbar(if (saved) string(R.string.image_saved, file.name) else string(R.string.error_cant_save_image))
}

context(_: SnackbarHostState, _: Context, loader: PageLoader)
actual suspend fun saveTo(page: Page) {
    val file = loader.getImageFilename(page.index)?.let { createDocument("image/*", it) }
    if (file != null && withIOContext { loader.save(page.index, file) }) {
        finishDocument(file)
    } else {
        snackbar(string(R.string.error_cant_save_image))
    }
}
