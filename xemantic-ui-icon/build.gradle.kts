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

description = "An icon of the Material Symbols font, hidden from a screen reader, or told to it by a label"

kotlin {

    explicitApi()

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    // the web variant, rendered with the document API of the browser
    js {
        browser {
            commonWebpackConfig {
                // the modules of BeerCSS imported by IconStyles.js.kt: put into the document of the tests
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

    sourceSets {

        jsMain {
            dependencies {
                api(libs.xemantic.kotlin.js)
                // the settings of BeerCSS, which the modules below are written on
                implementation(project(":xemantic-ui-beercss"))
                // the modules of BeerCSS are imported from it, see IconStyles.js.kt
                npm("beercss", libs.versions.beerCss.get())
            }
        }

        jsTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

    }

}
