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

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.work.DisableCachingByDefault
import java.io.File
import java.util.zip.ZipFile

private val beerCssModule = Regex("^[a-z]+/[A-Za-z0-9]+$")

/**
 * A task working with the modules of [BeerCSS](https://www.beercss.com/) an application uses:
 * the ones it lists itself, and the ones its components are made of.
 */
@DisableCachingByDefault(because = "Abstract: what is done with the modules, and whether it is worth caching, is up to the task")
public abstract class BeerCssModulesTask : DefaultTask() {

    /**
     * The modules the application uses itself, as the paths of their files in the `dist/cdn` folder of BeerCSS,
     * without the `.min.css` extension, like `elements/button`.
     * The `settings/font` module refers to the whole icon fonts,
     * leave it out in favor of the font of [GenerateMaterialSymbols].
     */
    @get:Input
    public abstract val modules: ListProperty<String>

    /**
     * The libraries of the application, where a component tells the modules it is made of
     * in a `xemantic-ui/<name>.beercss` file: a module per line, a line starting with `#` being a comment.
     * The plugin sets them to the runtime classpath of the `js` target, if there is one.
     */
    @get:Classpath
    public abstract val components: ConfigurableFileCollection

    init {
        group = "xemantic-ui"
    }

    /**
     * The [modules] and the ones of the [components], each of them once, in the order BeerCSS has them
     * in its own style sheet: a rule of a module is written to win, or to lose, against the ones of the modules around it.
     */
    @get:Internal
    protected val modulesInUse: List<String>
        get() {
            val modules = (modules.get() + components.files.flatMap { it.beerCssModules() }).distinct()
            require(modules.isNotEmpty()) {
                "No modules of BeerCSS in use, list them in the modules property of the task"
            }
            modules.filterNot { beerCssModule.matches(it) }.let { invalid ->
                require(invalid.isEmpty()) {
                    "Not the modules of BeerCSS, like elements/button: ${invalid.joinToString()}"
                }
            }
            return modules.sortedWith(beerCssOrder)
        }

}

/**
 * The modules told by the `xemantic-ui/<name>.beercss` files of a library,
 * which is an archive, like a klib, or a folder of classes and resources.
 */
private fun File.beerCssModules(): List<String> = when {
    isDirectory -> File(this, "xemantic-ui").listFiles().orEmpty()
        .filter { it.isFile && it.name.endsWith(".beercss") }
        .sortedBy { it.name }
        .flatMap { it.readLines() }
    isFile -> try {
        ZipFile(this).use { zip ->
            zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.startsWith("xemantic-ui/") && it.name.endsWith(".beercss") }
                .sortedBy { it.name }
                .flatMap { zip.getInputStream(it).bufferedReader().readLines() }
                .toList()
        }
    } catch (_: java.util.zip.ZipException) {
        emptyList() // not an archive, so no component
    }
    else -> emptyList()
}.map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }

/**
 * The modules in the order of the `src/cdn/beer.css` file of BeerCSS 5.0.3, which is not always the one of the alphabet.
 */
private val beerCssModules = listOf(
    "settings/dark",
    "settings/font",
    "settings/global",
    "settings/light",
    "settings/reset",
    "settings/theme",
    "helpers/alignment",
    "helpers/blur",
    "helpers/color",
    "helpers/direction",
    "helpers/elevate",
    "helpers/form",
    "helpers/margin",
    "helpers/opacity",
    "helpers/padding",
    "helpers/position",
    "helpers/responsive",
    "helpers/ripple",
    "helpers/scroll",
    "helpers/shadow",
    "helpers/size",
    "helpers/space",
    "helpers/wave",
    "helpers/zoom",
    "elements/badge",
    "elements/bar",
    "elements/button",
    "elements/card",
    "elements/chip",
    "elements/dialog",
    "elements/divider",
    "elements/expansion",
    "elements/field",
    "elements/grid",
    "elements/icon",
    "elements/layout",
    "elements/list",
    "elements/mainLayout",
    "elements/media",
    "elements/menu",
    "elements/navigation",
    "elements/overlay",
    "elements/page",
    "elements/progress",
    "elements/shape",
    "elements/selection",
    "elements/slider",
    "elements/snackbar",
    "elements/table",
    "elements/tab",
    "elements/tooltip",
    "elements/typography"
)

/**
 * A module BeerCSS did not have yet comes after the ones of its kind, by the alphabet.
 */
private val beerCssOrder: Comparator<String> = compareBy<String>(
    { module -> listOf("settings", "helpers", "elements").indexOf(module.substringBefore('/')).let { if (it < 0) 3 else it } },
    { module -> beerCssModules.indexOf(module).let { if (it < 0) Int.MAX_VALUE else it } },
    { module -> module }
)
