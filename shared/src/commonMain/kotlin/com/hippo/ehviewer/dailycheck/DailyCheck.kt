package com.hippo.ehviewer.dailycheck

import com.ehviewer.core.util.Context
import com.ehviewer.core.util.logcat
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.EhEngine
import kotlin.time.Clock

private const val TAG = "DailyCheckWork"

/**
 * (Re)schedules the periodic check according to the settings.
 */
expect fun updateDailyCheckWork(context: Context)

expect fun showEventNotification(html: String)

fun notifyEvent(html: String) {
    if (Settings.hideHvEvents.value && html.contains("You have encountered a monster!")) {
        return
    }
    showEventNotification(html)
}

val today
    get() = (Clock.System.now().epochSeconds / 86400).toInt()

suspend fun checkDawn() = runCatching {
    if (Settings.hasSignedIn.value && Settings.lastDawnDays != today) {
        EhEngine.getNews(true)?.let {
            Settings.lastDawnDays = today
            notifyEvent(it)
        }
    }
}.onFailure {
    logcat(TAG, it)
}
