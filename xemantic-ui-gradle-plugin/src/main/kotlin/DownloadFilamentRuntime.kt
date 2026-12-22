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
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.io.File

/**
 * Downloads the WebAssembly of [Filament](https://github.com/google/filament), and the script loading it,
 * which the `filamentView` of `xemantic-ui-filament` renders with on the web.
 *
 * They are the `filament-kmp.wasm` and the `filament-kmp.js` of [filament-kmp](https://github.com/Erkko68/filament-kmp),
 * assets of its release on GitHub, and in none of its libraries. Both have to be of the very version of the library.
 */
@CacheableTask
public abstract class DownloadFilamentRuntime : DefaultTask() {

    /**
     * The version of filament-kmp. The plugin sets it to the one the `js` target of the application depends on:
     * there is nothing to download without it.
     */
    @get:Input
    @get:Optional
    public abstract val version: Property<String>

    /** Where the releases of filament-kmp are, or a mirror of them. */
    @get:Input
    public abstract val releases: Property<String>

    /**
     * The resource folder to write the files to, in the `xemantic-ui-filament` folder of it, where `filamentView` looks for them.
     * The task owns the folder: any other file there is deleted.
     */
    @get:OutputDirectory
    public abstract val resources: DirectoryProperty

    init {
        group = "xemantic-ui"
        releases.convention("https://github.com/Erkko68/filament-kmp/releases/download")
    }

    @TaskAction
    public fun download() {
        val folder = resources.get().asFile
        folder.deleteRecursively()
        folder.mkdirs()
        // the folder is emptied also when Filament is no longer used: an application is not to ship it
        val release = version.orNull ?: return
        require(releaseVersion.matches(release)) { "Not a version of filament-kmp: $release" }
        val runtime = File(folder, "xemantic-ui-filament")
        runtime.mkdirs()
        listOf("filament-kmp.js", "filament-kmp.wasm").forEach { name ->
            File(runtime, name).writeBytes(httpGet("${releases.get()}/$release/$name"))
        }
    }

}

private val releaseVersion = Regex("^[A-Za-z0-9._-]+$")
