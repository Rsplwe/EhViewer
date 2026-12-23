package com.hippo.ehviewer.util

import com.ehviewer.core.files.filesDir
import com.ehviewer.core.model.GalleryInfo
import com.hippo.ehviewer.Settings

fun detectAds(index: Int, size: Int) = index > size - 10 && Settings.stripExtraneousAds.value

val GalleryInfo.hasAds
    get() = simpleTags?.any { "extraneous ads" in it } == true

val AdsPlaceholderFile = filesDir / "AdsPlaceholder"
