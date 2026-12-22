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

import com.xemantic.ui.gradle.GenerateMaterialSymbolDrawables

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.compose)
    id("xemantic.ui.convention")
    // the icons of the tests
    id("com.xemantic.ui")
}

description = "The icons called by their Material Symbols names: of the font on the web, and vector drawables with Compose"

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

    // the variants for Compose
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

        // what the variants for Compose share, the desktop one and the ones of Apple
        val composeMain = create("composeMain") { dependsOn(commonMain.get()) }
        jvmMain.get().dependsOn(composeMain)
        val composeTest = create("composeTest") { dependsOn(commonTest.get()) }
        jvmTest.get().dependsOn(composeTest)
        if (ios || macos) {
            appleMain.get().dependsOn(composeMain)
            appleTest.get().dependsOn(composeTest)
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

        composeMain.dependencies {
            // an icon is an ImageVector
            api(libs.compose.ui)
            implementation(libs.compose.runtime)
            // the icons are vector drawables, resources of the application
            implementation(libs.compose.components.resources)
        }

        composeTest.dependencies {
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui.test)
        }

        jsMain {
            dependencies {
                api(libs.xemantic.kotlin.js)
                // the modules of BeerCSS the component is made of, and the settings they are written on, see IconStyles.js.kt
                implementation(project(":xemantic-ui-beercss"))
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

// the icons the tests draw: the ones of an application are downloaded by its own build
val testIcons = tasks.register<GenerateMaterialSymbolDrawables>("generateTestIcons") {
    description = "Generates the vector drawables of the icons drawn by the tests."
    icons = listOf("star", "arrow_back", "home")
    resources = layout.buildDirectory.dir("generated/test-icons")
}

kotlin.sourceSets.named("composeTest") {
    resources.srcDir(testIcons)
}
