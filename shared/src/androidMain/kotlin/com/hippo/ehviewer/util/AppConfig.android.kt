package com.hippo.ehviewer.util

import android.os.Build
import android.os.Environment
import com.ehviewer.core.util.appCtx
import okio.Path
import okio.Path.Companion.toOkioPath

actual val externalFilesDir: Path?
    get() {
        if (Environment.MEDIA_MOUNTED == Environment.getExternalStorageState()) {
            return appCtx.getExternalFilesDir(null)?.toOkioPath()?.takeIf { it.ensureDirectory() }
        }
        return null
    }

actual val externalCacheDir: Path?
    get() = appCtx.externalCacheDir?.toOkioPath()

actual val supportedAbi = Build.SUPPORTED_ABIS[0].takeIf { it in ["arm64-v8a", "x86_64", "armeabi-v7a"] } ?: "universal"
