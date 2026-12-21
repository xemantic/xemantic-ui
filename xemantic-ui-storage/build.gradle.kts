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
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    id("xemantic.ui.convention")
}

description = "What an application keeps on the device of its user, the local storage of the browser being the measure: a map of texts"

kotlin {

    explicitApi()

    // the iOS targets are built by the workflows of GitHub, or when asked for with -Pxemantic.ui.ios=true:
    // a development build is of the web and the JVM only
    val ios = providers.gradleProperty("xemantic.ui.ios").orNull == "true"
    // the native macOS target, a spike, is not built unless asked for with -Pxemantic.ui.macos=true
    val macos = providers.gradleProperty("xemantic.ui.macos").orNull == "true"

    // the dump of the ABI names the iOS targets, so it is checked, and updated, only where they are built
    if (ios) {
        @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
        abiValidation()
    }

    // the local storage of the browser
    js {
        browser()
        binaries.library()
    }

    // the preferences of the user on the desktop, and the user defaults on iOS
    jvm()
    if (ios) {
        iosArm64()
        iosSimulatorArm64()
    }
    if (macos) {
        macosArm64()
    }

    // the default hierarchy, applied again: wiring a source set by hand, as below, would otherwise cancel it
    applyDefaultHierarchyTemplate()

    sourceSets {

        // what the variants rendered with Compose share, the desktop one and the ones of Apple
        val composeMain = create("composeMain") { dependsOn(commonMain.get()) }
        jvmMain.get().dependsOn(composeMain)
        if (ios || macos) {
            appleMain.get().dependsOn(composeMain)
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

    }

}
