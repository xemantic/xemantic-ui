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
    // the mocks of the tests: applied to the test source sets only, with its runtime added to them
    alias(libs.plugins.mokkery)
    // generates the translations of the strings in the i18n package
    id("com.xemantic.ui")
}

description = "The light or the dark theme of an application: the one preferred, the one chosen, and the button switching between them"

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

    // the variants rendered with Compose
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
        val composeTest = create("composeTest") { dependsOn(commonTest.get()) }
        jvmTest.get().dependsOn(composeTest)
        if (ios || macos) {
            appleMain.get().dependsOn(composeMain)
            appleTest.get().dependsOn(composeTest)
        }

        commonMain {
            dependencies {
                // where the chosen theme is kept
                api(project(":xemantic-ui-storage"))
                // the texts of the switcher, and their translations
                api(project(":xemantic-ui-i18n"))
                // the theme is a flow
                api(libs.kotlinx.coroutines.core)
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }

        jsMain {
            dependencies {
                api(libs.xemantic.kotlin.js)
                // the modules of BeerCSS the component is made of, and the settings they are written on, see ThemeStyles.js.kt
                implementation(project(":xemantic-ui-beercss"))
                // the icon of the switcher, hidden from a screen reader
                implementation(project(":xemantic-ui-icon"))
            }
        }

        composeMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            // the action of the rail the rail item of the switcher is: the web variant is a link of BeerCSS, and needs no navigation
            implementation(project(":xemantic-ui-navigation"))
        }

        composeTest.dependencies {
            implementation(libs.compose.ui.test)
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
