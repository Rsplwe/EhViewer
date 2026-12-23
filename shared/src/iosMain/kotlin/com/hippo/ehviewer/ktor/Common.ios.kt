package com.hippo.ehviewer.ktor

import platform.UIKit.UIDevice

private val SafariVersion = UIDevice.currentDevice.systemVersion.split('.').take(2).joinToString(".")

actual val MOBILE_USER_AGENT = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/$SafariVersion Mobile/15E148 Safari/604.1"

actual val DESKTOP_USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/$SafariVersion Safari/605.1.15"

actual val isCronetAvailable = false
