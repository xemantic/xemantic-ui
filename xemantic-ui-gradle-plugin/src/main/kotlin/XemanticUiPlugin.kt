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
import org.gradle.api.attributes.Attribute
import org.gradle.api.file.FileCollection
import org.gradle.api.provider.Provider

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
 *
 * - `generateBeerCssImports`, a [GenerateBeerCssImports] writing the imports of the same modules
 *   into `build/generated/xemantic-ui/css`, for an application bundled with webpack.
 *
 * Both add the modules the components of the application are made of, the ones of xemantic-ui telling theirs.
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
            task.components.from(target.webComponents())
        }
        target.tasks.register(
            "generateBeerCssImports",
            GenerateBeerCssImports::class.java
        ) { task ->
            task.description = "Generates the style sheet importing only the BeerCSS modules in use from the npm package."
            task.css.convention(generatedDir.map { it.file("css/beercss-imports.css") })
            task.components.from(target.webComponents())
        }
    }

}

/**
 * The libraries of the web variant of an application, where its components tell what they are made of,
 * if the project has the `js` target of Kotlin.
 *
 * They are asked for as packed: a module of the same build comes as a folder of its compiled code otherwise,
 * without its resources.
 */
private fun Project.webComponents(): Provider<FileCollection> = provider {
    configurations.findByName("jsRuntimeClasspath")
        ?.incoming
        ?.artifactView { view ->
            view.attributes { attributes ->
                attributes.attribute(Attribute.of("org.jetbrains.kotlin.klib.packaging", String::class.java), "packed")
            }
        }
        ?.files
        ?: files()
}
