@file:Suppress("ktlint:standard:property-naming")

package com.hippo.ehviewer

/**
 * Build constants shared by all platforms. Values that depend on the build variant are filled in by
 * the entry point of each platform before anything else runs.
 */
object BuildConfig {
    const val SNAPSHOT = GeneratedBuildConfig.SNAPSHOT
    const val RAW_VERSION_NAME = GeneratedBuildConfig.RAW_VERSION_NAME
    const val VERSION_CODE = GeneratedBuildConfig.VERSION_CODE
    const val COMMIT_SHA = GeneratedBuildConfig.COMMIT_SHA
    const val COMMIT_TIME = GeneratedBuildConfig.COMMIT_TIME
    const val REPO_NAME = GeneratedBuildConfig.REPO_NAME

    var DEBUG = false
    var APPLICATION_ID = ""
    var BUILD_TYPE = ""
    var VERSION_NAME = RAW_VERSION_NAME
}
