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
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.util.zip.ZipException
import java.util.zip.ZipFile

/**
 * Collects the style sheets of the components of an application, for its bundler to find.
 *
 * What a component needs on top of [BeerCSS](https://www.beercss.com/) is a style sheet of its own,
 * the `xemantic-ui/<name>.css` resource of its library, which the script of the component imports as `./xemantic-ui/<name>.css`.
 * A bundler like webpack does not look into the libraries, so the style sheets are written into a folder
 * to be added to the resources of the application:
 *
 * ```kotlin
 * kotlin {
 *     sourceSets {
 *         jsMain {
 *             resources.srcDir(layout.buildDirectory.dir("generated/xemantic-ui"))
 *         }
 *     }
 * }
 *
 * tasks.named("jsProcessResources") {
 *     dependsOn(tasks.collectComponentStyles)
 * }
 * ```
 *
 * The modules of BeerCSS a component is made of need no task: the script of the component imports them
 * from the `beercss` npm package its library depends on.
 */
@CacheableTask
public abstract class CollectComponentStyles : DefaultTask() {

    /**
     * The libraries of the application, each an archive, like a klib, or a folder of classes and resources.
     * The plugin sets them to the runtime classpath of the `js` target, if there is one.
     */
    @get:Classpath
    public abstract val components: ConfigurableFileCollection

    /** The folder to write the style sheets to, which the task owns: any other file there is deleted. */
    @get:OutputDirectory
    public abstract val styles: DirectoryProperty

    init {
        group = "xemantic-ui"
    }

    @TaskAction
    public fun collect() {
        val folder = styles.get().asFile
        folder.listFiles().orEmpty().forEach { it.deleteRecursively() }
        folder.mkdirs()
        components.files
            .flatMap { it.componentStyles() }
            .forEach { (name, css) -> File(folder, name).writeText(css) }
    }

}

private const val FOLDER = "xemantic-ui"

private val styleSheet = Regex("^[A-Za-z0-9._-]+\\.css$")

/**
 * The `xemantic-ui/<name>.css` files of a library: the name of each file, and its text.
 */
private fun File.componentStyles(): List<Pair<String, String>> = when {
    isDirectory -> File(this, FOLDER).listFiles().orEmpty()
        .filter { it.isFile && styleSheet.matches(it.name) }
        .map { it.name to it.readText() }
    isFile -> try {
        ZipFile(this).use { zip ->
            zip.entries().asSequence()
                // the name is checked: an entry of an archive may be named to be written anywhere
                .filter { !it.isDirectory && it.name.startsWith("$FOLDER/") && styleSheet.matches(it.name.removePrefix("$FOLDER/")) }
                .map { it.name.removePrefix("$FOLDER/") to zip.getInputStream(it).bufferedReader().readText() }
                .toList()
        }
    } catch (_: ZipException) {
        emptyList() // not an archive, so no component
    }
    else -> emptyList()
}
