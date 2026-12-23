package com.hippo.ehviewer.download

import com.ehviewer.core.model.BaseGalleryInfo
import com.ehviewer.core.util.Context

actual object DownloadLauncher {
    context(_: Context)
    actual fun startDownload(info: BaseGalleryInfo, label: String?) = DownloadService.startDownload(info, label)

    context(_: Context)
    actual fun startRangeDownload(gidList: LongArray) = DownloadService.startRangeDownload(gidList)

    context(_: Context)
    actual fun startAllDownload() = DownloadService.startService(DownloadService.ACTION_START_ALL)
}
