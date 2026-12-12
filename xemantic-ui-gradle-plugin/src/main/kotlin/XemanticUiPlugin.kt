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


package com.xemantic.ui.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Registers the tasks preparing what a user interface is made of:
 *
 * - `generateMaterialSymbols`, a [GenerateMaterialSymbols] writing its font
 *   into `build/generated/xemantic-ui/fonts`, once its icons are listed:
 *
 * ```kotlin
 * tasks.generateMaterialSymbols {
 *     icons = listOf("menu", "dark_mode", "light_mode")
 * }
 * ```
 *
 * - `generateBeerCss`, a [GenerateBeerCss] writing its style sheet
 *   into `build/generated/xemantic-ui/css`, once its version and modules are given:
 *
 * ```kotlin
 * tasks.generateBeerCss {
 *     version = "5.0.3"
 *     modules = listOf("settings/global", "elements/button")
 * }
 * ```
 */
public class XemanticUiPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        val generatedDir = target.layout.buildDirectory.dir("generated/xemantic-ui")
        target.tasks.register(
            "generateMaterialSymbols",
            GenerateMaterialSymbols::class.java
        ) { task ->
            task.description = "Generates the Material Symbols font holding only the icons in use."
            task.font.convention(
                generatedDir.zip(task.style) { dir, style ->
                    dir.file("fonts/material-symbols-${style.lowercase()}.woff2")
                }
            )
        }
        target.tasks.register(
            "generateBeerCss",
            GenerateBeerCss::class.java
        ) { task ->
            task.description = "Generates the style sheet of only the BeerCSS modules in use."
            task.css.convention(generatedDir.map { it.file("css/beercss.css") })
        }
    }

}
