package com.hippo.ehviewer.app

import com.hippo.ehviewer.AndroidApplication
import com.hippo.ehviewer.BuildConfig as SharedBuildConfig
import com.hippo.ehviewer.util.localeConfigRes

class AndroidApp : AndroidApplication() {
    override fun onCreate() {
        SharedBuildConfig.DEBUG = BuildConfig.DEBUG
        SharedBuildConfig.APPLICATION_ID = BuildConfig.APPLICATION_ID
        SharedBuildConfig.BUILD_TYPE = BuildConfig.BUILD_TYPE
        SharedBuildConfig.VERSION_NAME = BuildConfig.VERSION_NAME
        localeConfigRes = R.xml._generated_res_locale_config
        super.onCreate()
    }
}
