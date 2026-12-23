package com.hippo.ehviewer.download

import com.ehviewer.core.database.model.DownloadInfo
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.BaseGalleryInfo
import com.ehviewer.core.ui.res.getString
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.appCtx
import com.hippo.ehviewer.client.EhUtils
import com.hippo.ehviewer.client.exception.FatalException
import com.hippo.ehviewer.client.exception.InsufficientGpException
import com.hippo.ehviewer.client.exception.IpBannedException
import com.hippo.ehviewer.client.exception.QuotaExceededException
import com.hippo.ehviewer.util.postNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.UIKit.UIApplication
import platform.UIKit.UIBackgroundTaskIdentifier
import platform.UIKit.UIBackgroundTaskInvalid

/**
 * Downloads run inside the process. The system suspends it shortly after it enters background,
 * and downloads continue once the user comes back.
 */
actual object DownloadLauncher : DownloadManager.DownloadListener {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var backgroundTask: UIBackgroundTaskIdentifier = UIBackgroundTaskInvalid

    private fun launch(action: suspend DownloadManager.() -> Unit) {
        scope.launch {
            DownloadManager.setDownloadListener(this@DownloadLauncher)
            beginBackgroundTask()
            DownloadManager.action()
            endBackgroundTaskIfIdle()
        }
    }

    private suspend fun beginBackgroundTask() = withContext(Dispatchers.Main) {
        if (backgroundTask == UIBackgroundTaskInvalid) {
            backgroundTask = UIApplication.sharedApplication.beginBackgroundTaskWithName("download", ::endBackgroundTask)
        }
    }

    private fun endBackgroundTask() {
        UIApplication.sharedApplication.endBackgroundTask(backgroundTask)
        backgroundTask = UIBackgroundTaskInvalid
    }

    private suspend fun endBackgroundTaskIfIdle() = withContext(Dispatchers.Main) {
        if (DownloadManager.isIdle && backgroundTask != UIBackgroundTaskInvalid) endBackgroundTask()
    }

    context(_: Context)
    actual fun startDownload(info: BaseGalleryInfo, label: String?) = launch { startDownload(info, label) }

    context(_: Context)
    actual fun startRangeDownload(gidList: LongArray) = launch { startRangeDownload(gidList) }

    context(_: Context)
    actual fun startAllDownload() = launch { startAllDownload() }

    override fun onFatal(error: FatalException) {
        val (title, text) = when (error) {
            is IpBannedException -> R.string.error_ip_banned to error.message
            is InsufficientGpException -> R.string.insufficient_funds to error.message
            is QuotaExceededException -> R.string.stat_509_alert_title to appCtx.getString(R.string.stat_509_alert_text)
        }
        postNotification("download_fatal", appCtx.getString(title), text.orEmpty())
    }

    override fun onStart(info: DownloadInfo) = Unit

    override fun onDownload(info: DownloadInfo) = Unit

    override fun onFinish(info: DownloadInfo) {
        val line = if (info.state == DownloadInfo.STATE_FINISH) R.string.stat_download_done_line_succeeded else R.string.stat_download_done_line_failed
        postNotification("download_${info.gid}", appCtx.getString(R.string.stat_download_done_title), appCtx.getString(line, EhUtils.getSuitableTitle(info)))
        scope.launch { endBackgroundTaskIfIdle() }
    }

    override fun onCancel(info: DownloadInfo) {
        scope.launch { endBackgroundTaskIfIdle() }
    }
}
