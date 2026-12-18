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

description = "An instant of time displayed where it is read, and kept as it is for the machine"

kotlin {

    explicitApi()

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    // the web variant, rendered with the document API of the browser
    js {
        browser()
        binaries.library()
    }

    // the variants rendered with Compose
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

        jsMain {
            dependencies {
                api(libs.xemantic.kotlin.js)
            }
        }

        named("composeMain") {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.ui)
            }
        }

        jvmTest {
            dependencies {
                implementation(libs.compose.ui.test)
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
