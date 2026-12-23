package com.hippo.ehviewer.ui

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.res.getString
import com.ehviewer.core.util.Context

private val intent = CustomTabsIntent.Builder().apply { setShowTitle(true) }.build()

context(ctx: Context)
actual fun openBrowser(url: String) {
    if (url.isEmpty()) return
    try {
        intent.launchUrl(ctx, url.toUri())
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(ctx, ctx.getString(R.string.no_browser_installed), Toast.LENGTH_LONG).show()
    }
}
