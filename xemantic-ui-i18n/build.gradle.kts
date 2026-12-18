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
    // generates the translations of the strings in the i18n package of the tests
    id("com.xemantic.ui")
}

description = "The language of an application: the ones its user prefers, and the translations of its texts to pick from"

kotlin {

    explicitApi()

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    // the languages of the browser
    js {
        browser()
        binaries.library()
    }

    // the locale of the desktop, and the preferred languages of iOS
    jvm()
    iosArm64()
    iosSimulatorArm64()
    // a spike, not built unless asked for with -Pxemantic.ui.macos=true
    if (providers.gradleProperty("xemantic.ui.macos").orNull == "true") {
        macosArm64()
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
