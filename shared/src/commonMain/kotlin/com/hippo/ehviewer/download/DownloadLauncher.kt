package com.hippo.ehviewer.download

import com.ehviewer.core.model.BaseGalleryInfo
import com.ehviewer.core.util.Context

/**
 * Starts downloads in a way that lets them outlive the user interface as long as the platform permits.
 */
expect object DownloadLauncher {
    context(_: Context)
    fun startDownload(info: BaseGalleryInfo, label: String? = null)

    context(_: Context)
    fun startRangeDownload(gidList: LongArray)

    context(_: Context)
    fun startAllDownload()
}
