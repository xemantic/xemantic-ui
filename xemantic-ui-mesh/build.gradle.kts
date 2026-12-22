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

description = "Shapes of a 3D model worked out in common code, like plates with holes and cogs, and written as a glTF binary"

kotlin {

    explicitApi()

    // there are no iOS targets, even when asked for, as openrndr-math has none:
    // so the dump of the ABI is the same in each build, and is always checked
    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    js {
        browser()
        binaries.library()
    }

    jvm()

    sourceSets {

        commonMain {
            dependencies {
                // the points a shape is told by, and the matrices placing it
                api(libs.openrndr.math)
                // the triangles of a face with holes
                implementation(libs.openrndr.shape)
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

    }

}
