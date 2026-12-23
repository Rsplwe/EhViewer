import com.ehviewer.AppVersion
import com.mikepenz.aboutlibraries.plugin.DuplicateMode
import com.mikepenz.aboutlibraries.plugin.DuplicateRule
import java.util.regex.Pattern
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeLink

private val iosDeploymentTarget = "16.0"

plugins {
    alias(libs.plugins.ehviewer.multiplatform.library.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.aboutlibraries)
    // Copies the resources of core:i18n to the iOS framework
    alias(libs.plugins.moko.resources)
}

abstract class GenerateBuildConfig : DefaultTask() {
    @get:Input
    abstract val fields: MapProperty<String, String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val constants = fields.get().toSortedMap().entries.joinToString("\n") { (name, value) -> "    const val $name = $value" }
        val file = outputDir.file("com/hippo/ehviewer/GeneratedBuildConfig.kt").get().asFile
        file.parentFile.mkdirs()
        file.writeText("package com.hippo.ehviewer\n\ninternal object GeneratedBuildConfig {\n$constants\n}\n")
    }
}

fun git(vararg args: String) = providers.exec {
    commandLine("git", *args)
}.standardOutput.asText.map { it.trim() }

val generateBuildConfig = tasks.register<GenerateBuildConfig>("generateBuildConfig") {
    val snapshot = !hasProperty("release")
    fields.put("SNAPSHOT", "$snapshot")
    fields.put("RAW_VERSION_NAME", "\"${if (snapshot) AppVersion.SNAPSHOT else AppVersion.RELEASE}\"")
    fields.put("VERSION_CODE", "${AppVersion.CODE}")
    fields.put("COMMIT_SHA", git("rev-parse", "--short=7", "HEAD").map { "\"$it\"" })
    fields.put("COMMIT_TIME", git("log", "-1", "--format=%ct").map { "${it}L" })
    fields.put("REPO_NAME", git("remote", "get-url", "origin").map { "\"${it.removeSuffix(".git").removePrefix("https://github.com/").removePrefix("git@github.com:")}\"" })
    outputDir = layout.buildDirectory.dir("generated/buildConfig")
}

val rustDir = rootDir.resolve("app/src/main/rust")
val cppDir = rootDir.resolve("app/src/main/cpp")

val buildRustForIos = tasks.register<Exec>("buildRustForIos") {
    val targetDir = layout.buildDirectory.dir("rust").get().asFile
    inputs.files(fileTree(rustDir) { include("src/**", "Cargo.*") })
    inputs.property("deploymentTarget", iosDeploymentTarget)
    outputs.file(targetDir.resolve("aarch64-apple-ios/release/libehviewer_rust.a"))
    workingDir = rustDir
    environment("IPHONEOS_DEPLOYMENT_TARGET", iosDeploymentTarget)
    // Xcode exports these for the host tools it runs, which confuses build scripts
    environment.remove("SDKROOT")
    commandLine("cargo", "build", "--release", "--locked", "--lib", "--target", "aarch64-apple-ios", "--features", "ios", "--target-dir", targetDir.path)
}

val buildArchiveForIos = tasks.register<Exec>("buildArchiveForIos") {
    val outputDir = layout.buildDirectory.dir("cpp").get().asFile
    val sources = listOf("archive.c", "natsort/strnatcmp.c").map(cppDir::resolve)
    inputs.files(fileTree(cppDir) { include("**/*.c", "**/*.h") }, fileTree("src/nativeInterop/include"))
    inputs.property("deploymentTarget", iosDeploymentTarget)
    outputs.file(outputDir.resolve("libehviewer_archive.a"))
    val script = """
        set -e
        mkdir -p "${'$'}1"; cd "${'$'}1"; rm -f ./*.o libehviewer_archive.a; shift
        xcrun --sdk iphoneos clang -c -O2 -arch arm64 -miphoneos-version-min=$iosDeploymentTarget "${'$'}@"
        xcrun --sdk iphoneos ar rcs libehviewer_archive.a ./*.o
    """.trimIndent()
    commandLine(listOf("sh", "-c", script, "sh", outputDir.path, "-I${file("src/nativeInterop/include")}") + sources.map(File::getPath))
}

kotlin {
    android {
        // Leaves com.hippo.ehviewer.R to the shared resource accessors
        namespace = "com.hippo.ehviewer.shared"
        androidResources.enable = true
    }

    iosArm64 {
        compilations.named("main") {
            cinterops.register("ehviewer") {
                includeDirs(cppDir, rustDir.resolve("include"))
                extraOpts("-libraryPath", layout.buildDirectory.dir("cpp").get().asFile.path)
                extraOpts("-libraryPath", layout.buildDirectory.dir("rust/aarch64-apple-ios/release").get().asFile.path)
                extraOpts("-staticLibrary", "libehviewer_archive.a", "-staticLibrary", "libehviewer_rust.a")
                tasks.named(interopProcessingTaskName) {
                    inputs.files(buildRustForIos, buildArchiveForIos)
                }
            }
        }
        binaries.framework {
            baseName = "Shared"
            binaryOption("bundleId", "moe.tarsin.ehviewer.shared")
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateBuildConfig)
            dependencies {
                api(projects.core.data)
                api(projects.core.i18n)
                api(projects.core.ui)

                implementation(libs.androidx.navigation.compose)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.preference)
                implementation(libs.compose.ui.backhandler)
                implementation(libs.compose.ui.tooling.preview)

                implementation(libs.androidx.datastore)

                // https://developer.android.com/jetpack/androidx/releases/lifecycle
                implementation(libs.androidx.lifecycle.compose)

                // https://developer.android.com/jetpack/androidx/releases/paging
                implementation(libs.androidx.paging.compose)

                // https://developer.android.com/jetpack/androidx/releases/room
                implementation(libs.androidx.room.paging)

                implementation(libs.material.motion.core)
                implementation(libs.material.kolor)

                implementation(libs.aboutlibraries.core)
                implementation(libs.aboutlibraries.compose.m3)

                implementation(libs.reorderable)

                implementation(project.dependencies.platform(libs.arrow.stack))
                implementation(libs.bundles.arrow)

                // https://coil-kt.github.io/coil/changelog/
                implementation(project.dependencies.platform(libs.coil.bom))
                implementation(libs.bundles.coil)

                implementation(libs.telephoto.zoomable)

                implementation(libs.ktor.client.core)

                implementation(libs.bundles.kotlinx.serialization)

                implementation(libs.kotlinx.datetime)
            }
        }
        androidMain {
            dependencies {
                // https://developer.android.com/jetpack/androidx/releases/activity
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.appcompat)
                implementation(libs.androidx.biometric)
                implementation(libs.androidx.browser)
                implementation(libs.androidx.webkit)

                implementation(libs.androidx.core)
                implementation(libs.androidx.core.splashscreen)

                implementation(libs.androidx.lifecycle.process)

                implementation(libs.androidx.work.runtime)

                implementation(libs.bundles.splitties)

                // https://square.github.io/okhttp/changelogs/changelog/
                implementation(project.dependencies.platform(libs.okhttp.bom))
                implementation(libs.ktor.client.okhttp)

                implementation(libs.logcat)

                implementation(libs.accompanist.drawable.painter)

                implementation(libs.coil.gif)

                implementation(libs.kotlinx.coroutines.android)
            }
        }
        iosMain {
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }
    }

    compilerOptions {
        optIn.addAll(
            "coil3.annotation.ExperimentalCoilApi",
            "me.saket.telephoto.ExperimentalTelephotoApi",
        )
    }
}

compose.resources {
    packageOfResClass = "com.hippo.ehviewer.resources"
}

// Resource bundles are named after modules, but tools on Windows can't extract files with colons in their names
tasks.withType<KotlinNativeLink>().configureEach {
    doLast {
        val framework = (this as KotlinNativeLink).outputFile.get()
        framework.listFiles { file -> file.extension == "bundle" && ':' in file.name }?.forEach {
            val target = framework.resolve(it.name.replace(':', '.'))
            target.deleteRecursively()
            check(it.renameTo(target)) { "Failed to rename $it" }
        }
    }
}

aboutLibraries {
    export {
        // Update with ./gradlew :shared:exportLibraryDefinitions
        outputFile = file("src/commonMain/composeResources/files/aboutlibraries.json")
    }
    collect {
        includePlatform = false
    }
    library {
        exclusionPatterns.add(Pattern.compile("org\\.jetbrains\\.(?:compose|androidx)\\..*"))
        duplicationMode = DuplicateMode.MERGE
        duplicationRule = DuplicateRule.GROUP
    }
}
