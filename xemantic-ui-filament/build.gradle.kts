/*
 * Copyright 2026 Kazimierz Pogoda / Xemantic
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.xemantic.ui.gradle.DownloadFilamentRuntime

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.compose)
    id("xemantic.ui.convention")
    // the WebAssembly of Filament the tests run
    id("com.xemantic.ui")
}

description = "A view of a 3D scene rendered by Google Filament, the scene being common code on the web and with Compose"

kotlin {

    explicitApi()

    // the iOS targets are built by the workflows of GitHub, or when asked for with -Pxemantic.ui.ios=true:
    // a development build is of the web and the JVM only.
    // There is no native macOS target, even when asked for: filament-kmp has none
    val ios = providers.gradleProperty("xemantic.ui.ios").orNull == "true"

    // the dump of the ABI names the iOS targets, so it is checked, and updated, only where they are built
    if (ios) {
        @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
        abiValidation()
    }

    // the web variant, rendered into a canvas
    js {
        browser {
            commonWebpackConfig {
                // the style sheet imported by FilamentStyles.js.kt: put into the document of the tests
                cssSupport {
                    enabled = true
                }
            }
        }
        binaries.library()
        compilerOptions {
            // ES modules, as in an application: the style sheet is an import, not a require
            target = "es2020"
        }
    }

    // the variants for Compose
    jvm()
    if (ios) {
        iosArm64()
        iosSimulatorArm64()
    }

    // the default hierarchy, applied again: wiring a source set by hand, as below, would otherwise cancel it
    applyDefaultHierarchyTemplate()

    sourceSets {

        // what the variants for Compose share, the desktop one and the ones of Apple
        val composeMain = create("composeMain") { dependsOn(commonMain.get()) }
        jvmMain.get().dependsOn(composeMain)
        if (ios) {
            appleMain.get().dependsOn(composeMain)
        }

        commonMain {
            dependencies {
                // the engine, and the scene, are what the content of a view is made with
                api(libs.filament)
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

        composeMain.dependencies {
            // the engine of a view is remembered with it
            api(libs.filament.compose)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
        }

        jsMain {
            dependencies {
                api(libs.xemantic.kotlin.js)
                // a view is rendered in a scope
                api(libs.kotlinx.coroutines.core)
            }
        }

        jvmTest {
            dependencies {
                implementation(libs.compose.foundation)
                implementation(libs.compose.ui.test)
                implementation(compose.desktop.currentOs)
            }
        }

        jsTest {
            dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }

    }

}

// the web variant is no Compose: its functions are not to be transformed, and need no Compose runtime
composeCompiler {
    targetKotlinPlatforms = setOf(
        // the source sets shared by the Compose targets, like composeMain: without it the IDE does not know their composables
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.common,
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.jvm,
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.native
    )
}

// the runtime the tests render with: the one of an application is downloaded by its own build
val testRuntime = tasks.register<DownloadFilamentRuntime>("downloadTestFilamentRuntime") {
    description = "Downloads the WebAssembly of Filament the tests render with."
    version = libs.versions.filamentKmp
    resources = layout.buildDirectory.dir("generated/test-filament")
}

kotlin.sourceSets.named("jsTest") {
    resources.srcDir(testRuntime)
}
