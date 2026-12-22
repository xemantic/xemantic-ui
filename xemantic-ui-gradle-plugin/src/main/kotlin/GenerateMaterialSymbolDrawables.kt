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
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.io.File

/**
 * Downloads the [Material Symbols](https://fonts.google.com/icons) of the [icons] as vector drawables,
 * the outlined and the filled one of each, for the `materialSymbol` of `xemantic-ui-icon` to find with Compose:
 * what [GenerateMaterialSymbols] is to the web.
 *
 * The task of the plugin takes the icons of [XemanticUiExtension], and its drawables are resources of the application.
 * A module of components testing them needs the icons only in its tests:
 *
 * ```kotlin
 * val testIcons = tasks.register<GenerateMaterialSymbolDrawables>("generateTestIcons") {
 *     icons = listOf("menu", "arrow_back")
 *     resources = layout.buildDirectory.dir("generated/test-icons")
 * }
 *
 * kotlin.sourceSets.commonTest {
 *     resources.srcDir(testIcons)
 * }
 * ```
 *
 * The drawables are downloaded again only when an input of the task changes.
 */
@CacheableTask
public abstract class GenerateMaterialSymbolDrawables : DefaultTask() {

    /**
     * The names of the icons, as listed on
     * [Material Symbols](https://fonts.google.com/icons), like `dark_mode`.
     */
    @get:Input
    public abstract val icons: ListProperty<String>

    /** The style of the icons: `Outlined` (the default), `Rounded` or `Sharp`. */
    @get:Input
    public abstract val style: Property<String>

    /** Where Google Fonts has the drawables, or a mirror of it. */
    @get:Input
    public abstract val drawablesApi: Property<String>

    /**
     * The resource folder to write the drawables to, each where `materialSymbol` looks for it.
     * The task owns the folder: any other file there is deleted.
     */
    @get:OutputDirectory
    public abstract val resources: DirectoryProperty

    init {
        group = "xemantic-ui"
        style.convention("Outlined")
        drawablesApi.convention("https://fonts.gstatic.com/s/i/short-term/release")
    }

    @TaskAction
    public fun generate() {
        val names = icons.get().toSortedSet()
        requireIconNames(names)
        val folder = resources.get().asFile
        folder.deleteRecursively()
        val drawables = File(folder, DRAWABLES)
        drawables.mkdirs()
        val family = "${drawablesApi.get()}/materialsymbols${style.get().lowercase()}"
        names
            .flatMap { name -> listOf(Triple(name, "default", name), Triple(name, "fill1", "${name}_filled")) }
            .parallelStream()
            .forEach { (name, variant, file) ->
                val xml = httpGet("$family/$name/$variant/24px.xml").decodeToString()
                File(drawables, "$file.xml").writeText(composeDrawable(xml))
            }
    }

}

/** Where the `drawable(…)` of `MaterialSymbol.compose.kt`, in `xemantic-ui-icon`, looks for an icon. */
private const val DRAWABLES = "composeResources/com.xemantic.ui.icon/drawable"

private val tint = Regex("\\s+android:tint=\"[^\"]*\"")

/** The [xml] of a drawable without what Compose does not know: the attributes of an Android theme, and its named colors. */
private fun composeDrawable(xml: String): String = xml
    .replace(tint, "")
    .replace("@android:color/white", "#000000")
    .trimEnd() + "\n"
