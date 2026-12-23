package com.hippo.ehviewer.util

import com.ehviewer.core.files.writeText
import com.hippo.ehviewer.BuildConfig
import com.hippo.ehviewer.Settings
import kotlin.experimental.ExperimentalNativeApi
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIDevice

object CrashHandler {
    @OptIn(ExperimentalNativeApi::class)
    fun install() {
        val previous = getUnhandledExceptionHook()
        setUnhandledExceptionHook { throwable ->
            if (Settings.saveCrashLog.value) {
                runCatching { saveCrashLog(throwable) }
            }
            previous?.invoke(throwable)
            terminateWithUnhandledException(throwable)
        }
    }

    fun collectInfo() = buildString {
        appendLine("======== PackageInfo ========")
        appendLine("PackageName=${BuildConfig.APPLICATION_ID}")
        appendLine("VersionName=${BuildConfig.VERSION_NAME}")
        appendLine("VersionCode=${BuildConfig.VERSION_CODE}")
        appendLine("CommitSha=${BuildConfig.COMMIT_SHA}")
        appendLine("CommitTime=${AppConfig.commitTime}")
        appendLine()
        appendLine("======== DeviceInfo ========")
        with(UIDevice.currentDevice) {
            appendLine("MODEL=$model")
            appendLine("SYSTEM=$systemName $systemVersion")
        }
        appendLine("MEMORY_TOTAL=${FileUtils.humanReadableByteCount(NSProcessInfo.processInfo.physicalMemory.toLong())}")
        appendLine()
    }

    private fun saveCrashLog(t: Throwable) {
        val dir = AppConfig.externalCrashDir ?: return
        val nowString = ReadableTime.getFilenamableTime()
        (dir / "crash-$nowString.log").writeText("TIME=$nowString\n\n${collectInfo()}======== CrashInfo ========\n${t.stackTraceToString()}\n")
    }
}
