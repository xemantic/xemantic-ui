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

description = "A tree of nodes, each a label with the nodes nested under it, shown once the node is expanded"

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

    // the web variant, rendered with the document API of the browser
    js {
        browser()
        binaries.library()
    }

    // where a node being expanded is common code, for the variants rendered with Compose to come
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
                // a node being expanded is a flow
                api(libs.kotlinx.coroutines.core)
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
                // whether all the nodes are expanded is a flow
                implementation(libs.kotlinx.coroutines.test)
            }
        }

        jsMain {
            dependencies {
                api(libs.xemantic.kotlin.js)
                // the modules of BeerCSS the component is made of, and the settings they are written on, see TreeStyles.js.kt
                implementation(project(":xemantic-ui-beercss"))
            }
        }

    }

}
