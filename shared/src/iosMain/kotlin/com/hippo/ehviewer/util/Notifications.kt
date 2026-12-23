package com.hippo.ehviewer.util

import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

/**
 * Replaces the previous notification with the same [id]. Ignored by the system without permission.
 */
fun postNotification(id: String, title: String, text: String) {
    val content = UNMutableNotificationContent().apply {
        setTitle(title)
        setBody(text)
    }
    UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(UNNotificationRequest.requestWithIdentifier(id, content, null), null)
}
