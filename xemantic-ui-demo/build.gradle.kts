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
    // in an application: id("com.xemantic.ui") version "…"
    id("com.xemantic.ui")
}

description = "An application showing how the modules of xemantic-ui are used together"

kotlin {

    // the web variant, made of BeerCSS elements
    js {
        browser()
        binaries.executable()
    }

    // the desktop variant, made of Compose components
    jvm()

    // the iOS variant, made of Compose components: a framework for an Xcode project to embed
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { target ->
        // the debug one only: linking a release framework takes minutes, and more memory than the build is given
        target.binaries.framework(
            listOf(org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType.DEBUG)
        ) {
            baseName = "XemanticUiDemo"
            isStatic = true
        }
    }

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("compose") {
                withJvm()
                group("ios")
            }
        }
    }

    sourceSets {

        commonMain {
            dependencies {
                // in an application: implementation("com.xemantic.ui:xemantic-ui-time:…")
                implementation(project(":xemantic-ui-time"))
                implementation(project(":xemantic-ui-navigation"))
            }
        }

        jsMain {
            dependencies {
                implementation(project(":xemantic-ui-router"))
            }
            // the style sheets and the font generated below are served next to index.html
            resources.srcDir(layout.buildDirectory.dir("generated/xemantic-ui"))
        }

        named("composeMain") {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.material.icons.core)
                implementation(libs.compose.ui)
            }
        }

        jvmTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
                implementation(libs.compose.ui.test)
            }
        }

    }

}

// the web variant is no Compose: its functions are not to be transformed, and need no Compose runtime
composeCompiler {
    targetKotlinPlatforms = setOf(
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.jvm,
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.native
    )
}

compose.desktop {
    application {
        mainClass = "com.xemantic.ui.demo.MainKt"
    }
}

tasks.generateBeerCss {
    version = libs.versions.beerCss
    modules = listOf(
        "settings/dark",
        "settings/global",
        "settings/light",
        "settings/reset",
        "settings/theme",
        "helpers/form",
        "helpers/padding",
        "helpers/responsive",
        "helpers/scroll",
        "helpers/wave",
        "elements/bar",
        "elements/button",
        "elements/card",
        "elements/dialog",
        "elements/icon",
        "elements/list",
        "elements/mainLayout",
        "elements/navigation",
        "elements/overlay",
        "elements/table",
        "elements/typography"
    )
}

tasks.generateMaterialSymbols {
    icons = listOf(
        // of the navigation module
        "menu",
        "menu_open",
        // of the destinations of the demo
        "schedule",
        "explore",
        "build"
    )
    // BeerCSS fills the icon of the active destination
    axes = mapOf("FILL" to "0..1")
    css = layout.buildDirectory.file("generated/xemantic-ui/css/material-symbols.css")
}

tasks.named("jsProcessResources") {
    dependsOn(tasks.generateBeerCss, tasks.generateMaterialSymbols)
}
