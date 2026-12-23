package com.hippo.ehviewer.dailycheck

import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.res.getString
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.appCtx
import com.hippo.ehviewer.ui.tools.plainTextFromHtml
import com.hippo.ehviewer.util.postNotification

// Background execution is up to the system, so the check only happens when the application starts
actual fun updateDailyCheckWork(context: Context) = Unit

actual fun showEventNotification(html: String) = postNotification("daily_check", appCtx.getString(R.string.app_name), plainTextFromHtml(html).toString())
