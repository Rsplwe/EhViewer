package com.hippo.ehviewer.util

import com.ehviewer.core.files.cacheDir
import com.ehviewer.core.files.documentsDir
import com.ehviewer.core.files.mkdirs
import okio.Path

actual val externalFilesDir: Path?
    get() = documentsDir

actual val externalCacheDir: Path?
    get() = cacheDir

actual val supportedAbi = "ios"
