package com.hippo.ehviewer

import coil3.ComponentRegistry
import coil3.ImageLoader
import com.hippo.ehviewer.ktor.configureCommon
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createPlatformHttpClient() = HttpClient(Darwin) {
    engine {
        // Pages are supposed to be fresh, and images have their own cache
        configureSession { setURLCache(null) }
    }
    configureCommon()
}

actual fun ComponentRegistry.Builder.addPlatformComponents() = Unit

actual fun ImageLoader.Builder.configurePlatform() = Unit
