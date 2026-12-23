package com.hippo.ehviewer.ui

import com.ehviewer.core.util.Context
import com.hippo.ehviewer.util.openExternalUrl
import com.hippo.ehviewer.util.runOnMainThread
import com.hippo.ehviewer.util.topViewController
import platform.Foundation.NSURL
import platform.SafariServices.SFSafariViewController

context(ctx: Context)
actual fun openBrowser(url: String) {
    if (url.isEmpty()) return
    if (url.startsWith("http://") || url.startsWith("https://")) {
        runOnMainThread {
            topViewController.presentViewController(SFSafariViewController(uRL = NSURL(string = url)), true, null)
        }
    } else {
        openExternalUrl(url)
    }
}
