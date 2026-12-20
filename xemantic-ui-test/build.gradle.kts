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
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.compose)
    id("xemantic.ui.convention")
}

description = "What the tests of a Compose user interface find its nodes with: a path of test tags"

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

    // the targets rendered with Compose: on the web a CSS selector is the path already
    jvm()
    if (ios) {
        iosArm64()
        iosSimulatorArm64()
    }
    if (macos) {
        macosArm64()
    }

    sourceSets {

        commonMain {
            dependencies {
                // the finders and the matchers of Compose, which the ones of this module stand next to
                api(libs.compose.ui.test)
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.ui)
            }
        }

    }

}
