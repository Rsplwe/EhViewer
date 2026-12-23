package com.hippo.ehviewer.download

import com.hippo.ehviewer.util.AppConfig
import com.hippo.ehviewer.util.ensureDirectory
import com.hippo.ehviewer.util.externalFilesDir
import okio.Path

// Apps can't keep access to arbitrary directories, so downloads always go to the Files app folder of this app
actual var downloadLocation: Path
    get() = AppConfig.defaultDownloadDir ?: (externalFilesDir!! / "download").apply { check(ensureDirectory()) }
    set(_) = Unit
