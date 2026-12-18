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

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    // the local storage of the browser
    js {
        browser()
        binaries.library()
    }

    // the preferences of the user on the desktop, and the user defaults on iOS
    jvm()
    iosArm64()
    iosSimulatorArm64()
    // a spike, not built unless asked for with -Pxemantic.ui.macos=true
    if (providers.gradleProperty("xemantic.ui.macos").orNull == "true") {
        macosArm64()
    }

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("compose") {
                withJvm()
                group("apple")
            }
        }
    }

    sourceSets {

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

    }

}
