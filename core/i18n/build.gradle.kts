plugins {
    alias(libs.plugins.ehviewer.multiplatform.library)
    alias(libs.plugins.moko.resources)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(libs.moko.resources)
                api(libs.moko.resources.compose)
            }
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    // Leaves com.ehviewer.core.i18n.R to the shared accessor
    android {
        namespace = "com.ehviewer.core.i18n.res"
    }

    multiplatformResources {
        resourcesPackage = "com.ehviewer.core.i18n"
    }
}
