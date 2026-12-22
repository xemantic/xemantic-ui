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

import org.gradle.api.Action
import org.gradle.api.DomainObjectCollection
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.Dependency
import org.gradle.api.attributes.Attribute
import org.gradle.api.file.FileCollection
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskProvider
import java.util.concurrent.Callable

/**
 * Registers the tasks preparing what a user interface is made of:
 *
 * - `generateMaterialSymbols`, a [GenerateMaterialSymbols] writing its font, and the style sheet telling it,
 *   into `build/xemantic-ui/material-symbols`, once the icons are listed, see [XemanticUiExtension]:
 *
 * ```kotlin
 * xemanticUi {
 *     icons = listOf("menu", "dark_mode", "light_mode")
 * }
 * ```
 *
 *   The style sheet is added to what the webpack of the application bundles, so nothing has to import it.
 *
 * - `generateMaterialSymbolDrawables`, a [GenerateMaterialSymbolDrawables] writing the same icons as vector drawables,
 *   for the `materialSymbol` of `xemantic-ui-icon`, into `build/generated/xemantic-ui-material-symbols`:
 *   a resource folder of each JVM and native target of a Kotlin Multiplatform project, or of the `main` source set of a Kotlin JVM project.
 *
 * - `collectComponentStyles`, a [CollectComponentStyles] writing the style sheets of the components of the application
 *   into `build/generated/xemantic-ui/xemantic-ui`: the folder above it is among the resources of an application
 *   with the `js` target, where the scripts of the components import them from.
 *
 * - `downloadFilamentRuntime`, a [DownloadFilamentRuntime] writing the WebAssembly the `filamentView` of `xemantic-ui-filament`
 *   renders with into `build/generated/xemantic-ui-filament`, a resource folder of an application with the `js` target:
 *   of the version of filament-kmp the application depends on, and nothing where it depends on none.
 *
 * - `generateWebpackConfig`, a [GenerateWebpackConfig] writing the scripts of `beercss-order` into `build/xemantic-ui/beercss-order`,
 *   and a config file setting them up, next to the ones of the `webpack.config.d` of the project, into `build/xemantic-ui/webpack.config.d`:
 *   the config directory of each webpack task of Kotlin, so that the modules of BeerCSS are bundled in the order BeerCSS has them in,
 *   followed by the style sheets of the components, and by the ones of the application, which win.
 *   The config file also has the style sheets of a production bundle minified, with the `css-minimizer-webpack-plugin`
 *   npm package, which the plugin adds to the ones of the `js` and the `wasmJs` target of an application.
 *
 * - `generateTranslations`, a [GenerateTranslations] writing the `Translations` of the strings in the `i18n` package
 *   into `build/generated/xemantic-ui-i18n`, a source folder of the `commonMain` source set
 *   of a Kotlin Multiplatform project, or of the `main` one of a Kotlin JVM project.
 * - `generateTestTranslations`, the same for the strings in the `i18n` package of the tests,
 *   into `build/generated/xemantic-ui-i18n-test`, a source folder of the `commonTest` or the `test` source set:
 *   translations to test with, which the application does not ship.
 */
public class XemanticUiPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        val xemanticUi = target.extensions.create("xemanticUi", XemanticUiExtension::class.java)
        val generatedDir = target.layout.buildDirectory.dir("generated/xemantic-ui")
        // not in generated/xemantic-ui, a resource folder of an application: webpack bundles the font, through its style sheet
        val materialSymbolsDir = target.layout.buildDirectory.dir("xemantic-ui/material-symbols")
        val materialSymbols = target.tasks.register(
            "generateMaterialSymbols",
            GenerateMaterialSymbols::class.java
        ) { task ->
            task.description = "Generates the Material Symbols font holding only the icons in use."
            task.font.convention(
                materialSymbolsDir.zip(task.style) { dir, style ->
                    dir.file("material-symbols-${style.lowercase()}.woff2")
                }
            )
            task.css.convention(
                materialSymbolsDir.zip(task.style) { dir, style ->
                    dir.file("material-symbols-${style.lowercase()}.css")
                }
            )
            task.icons.convention(xemanticUi.icons)
            // an application without icons: the webpack tasks depend on this one
            val icons = task.icons
            task.onlyIf("icons are listed") { icons.get().isNotEmpty() }
        }
        val drawables = target.tasks.register(
            "generateMaterialSymbolDrawables",
            GenerateMaterialSymbolDrawables::class.java
        ) { task ->
            task.description = "Generates the vector drawables of the Material Symbols in use, for Compose."
            task.icons.convention(xemanticUi.icons)
            task.style.convention(materialSymbols.flatMap { it.style })
            // not in generated/xemantic-ui: a resource folder of the web variant
            task.resources.convention(target.layout.buildDirectory.dir("generated/xemantic-ui-material-symbols"))
        }
        target.addComposeResources(drawables)
        val componentStyles = target.tasks.register(
            "collectComponentStyles",
            CollectComponentStyles::class.java
        ) { task ->
            task.description = "Collects the style sheets of the components in use, for the bundler to find."
            task.styles.convention(generatedDir.map { it.dir("xemantic-ui") })
            task.components.from(target.webComponents())
        }
        target.addComponentStyles(componentStyles)
        val filamentRuntime = target.tasks.register(
            "downloadFilamentRuntime",
            DownloadFilamentRuntime::class.java
        ) { task ->
            task.description = "Downloads the WebAssembly of Filament, for the applications showing 3D scenes on the web."
            task.version.convention(target.filamentVersion())
            // not in generated/xemantic-ui: that one is written to by another task
            task.resources.convention(target.layout.buildDirectory.dir("generated/xemantic-ui-filament"))
        }
        target.addWebResources(target.files(filamentRuntime))
        val webpackConfig = target.tasks.register(
            "generateWebpackConfig",
            GenerateWebpackConfig::class.java
        ) { task ->
            task.description = "Generates the webpack config putting the modules of BeerCSS in order."
            task.configs.from(target.fileTree("webpack.config.d") { tree -> tree.include("*.js") })
            task.styleSheets.from(materialSymbols.flatMap { it.css })
            // not in generated/xemantic-ui: a resource folder of an application
            task.scripts.convention(target.layout.buildDirectory.dir("xemantic-ui/beercss-order"))
            task.configDirectory.convention(target.layout.buildDirectory.dir("xemantic-ui/webpack.config.d"))
        }
        target.tasks.configureEach { task ->
            if (task.isKotlinWebpack()) {
                val configDirectory = webpackConfig.flatMap { it.configDirectory }
                task.inputs.dir(configDirectory)
                    .withPropertyName("xemanticUiWebpackConfig")
                    .withPathSensitivity(PathSensitivity.NAME_ONLY)
                task.inputs.dir(webpackConfig.flatMap { it.scripts })
                    .withPropertyName("xemanticUiBeerCssOrder")
                    .withPathSensitivity(PathSensitivity.NAME_ONLY)
                // the font and its style sheet, bundled though no script imports them
                task.inputs.files(materialSymbols)
                    .withPropertyName("xemanticUiMaterialSymbols")
                    .withPathSensitivity(PathSensitivity.NAME_ONLY)
                task.javaClass
                    .getMethod("webpackConfigApplier", Action::class.java)
                    .invoke(task, WebpackConfigDirectory(configDirectory))
            }
        }
        // the minimizer of the style sheets, which the config file generated requires
        target.configurations.configureEach { configuration ->
            if (configuration.name in WEB_IMPLEMENTATIONS) {
                // later: only then the Kotlin Gradle plugin is sure to be applied, and its webpack tasks are there to be seen.
                // An application has them, bundling or serving it, and a library, with nothing to minify, has none
                configuration.dependencies.addAllLater(
                    target.provider {
                        if (target.isWebApplication()) {
                            listOf(target.devNpm(CSS_MINIMIZER, CSS_MINIMIZER_VERSION))
                        } else {
                            emptyList()
                        }
                    }
                )
            }
        }
        target.registerTranslations(
            name = "generateTranslations",
            description = "Generates the translations of the strings in the i18n package.",
            sources = listOf("src/commonMain/kotlin", "src/main/kotlin"),
            // not in generated/xemantic-ui: a resource folder of an application, with the style sheets of the components
            generated = "generated/xemantic-ui-i18n",
            sourceSets = mapOf(
                "org.jetbrains.kotlin.multiplatform" to "commonMain",
                "org.jetbrains.kotlin.jvm" to "main"
            )
        )
        target.registerTranslations(
            name = "generateTestTranslations",
            description = "Generates the translations of the strings in the i18n package of the tests.",
            sources = listOf("src/commonTest/kotlin", "src/test/kotlin"),
            generated = "generated/xemantic-ui-i18n-test",
            sourceSets = mapOf(
                "org.jetbrains.kotlin.multiplatform" to "commonTest",
                "org.jetbrains.kotlin.jvm" to "test"
            )
        )
    }

}

/**
 * Registers a [GenerateTranslations] task of the strings in the `i18n` package of the [sources],
 * writing to the [generated] folder of the build directory: a source folder of the source set
 * named in [sourceSets] for the Kotlin plugin applied.
 */
private fun Project.registerTranslations(
    name: String,
    description: String,
    sources: List<String>,
    generated: String,
    sourceSets: Map<String, String>
) {
    val task = tasks.register(name, GenerateTranslations::class.java) { task ->
        task.description = description
        sources.forEach { folder ->
            task.strings.from(
                fileTree(folder) { tree -> tree.include("**/i18n/*Strings.kt") }
            )
        }
        task.translations.convention(layout.buildDirectory.dir(generated))
    }
    sourceSets.forEach { (kotlinPlugin, sourceSet) ->
        plugins.withId(kotlinPlugin) {
            kotlinSourceSets().named(sourceSet).configure { kotlinSourceSet ->
                val kotlin = kotlinSourceSet.javaClass.getMethod("getKotlin").invoke(kotlinSourceSet)
                (kotlin as SourceDirectorySet).srcDir(task)
            }
        }
    }
}

/**
 * Adds what the [task] writes to the resources of each target Compose may draw on, never to the ones of the web:
 * Compose reads them from the class path on the JVM, and its gradle plugin copies the ones of the source sets
 * next to a framework, or a test, of Apple.
 */
private fun Project.addComposeResources(task: TaskProvider<*>) {
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        val kotlin = extensions.getByName("kotlin")
        (kotlin.call("getTargets") as DomainObjectCollection<*>).all { target ->
            if (target.call("getPlatformType").toString() in COMPOSE_PLATFORMS) {
                (target.call("getCompilations") as DomainObjectCollection<*>).all { compilation ->
                    if (compilation.call("getCompilationName") == "main") {
                        compilation.call("getDefaultSourceSet").resources().srcDir(task)
                    }
                }
            }
        }
    }
    plugins.withId("org.jetbrains.kotlin.jvm") {
        kotlinSourceSets().named("main").configure { it.resources().srcDir(task) }
    }
}

/**
 * Adds the folder above the style sheets of the components to the resources of the web variant of an application,
 * where the bundler finds them as `./xemantic-ui/<name>.css`.
 * Never to the ones of a library, which would ship the style sheets of the components it depends on.
 */
private fun Project.addComponentStyles(task: TaskProvider<CollectComponentStyles>) {
    // built by the task, instead of mapped from its output: that one Gradle maps only once the task is done
    val folder = files(provider { task.get().styles.get().asFile.parentFile }).builtBy(task)
    addWebResources(folder)
}

/** Adds the [folder] to the resources of the web variant of an application, and never to the ones of a library. */
private fun Project.addWebResources(folder: FileCollection) {
    // told only when the resources are asked for: the binaries of the target are declared after its source set is there
    val resources = files(Callable { if (isWebApplication()) folder else files() })
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        kotlinSourceSets().configureEach { sourceSet ->
            if (sourceSet.call("getName") == "jsMain") {
                sourceSet.resources().srcDir(resources)
            }
        }
    }
}

/**
 * The version of filament-kmp the `js` target of the project depends on, if it does, and usually through `xemantic-ui-filament`:
 * its WebAssembly fits only the libraries of the very same version.
 */
private fun Project.filamentVersion(): Provider<String> = provider {
    configurations.findByName("jsRuntimeClasspath")
        ?.incoming
        ?.resolutionResult
        ?.allComponents
        ?.firstNotNullOfOrNull { component ->
            component.moduleVersion?.takeIf { it.group == FILAMENT_GROUP }?.version
        }
}

/** Whether the project bundles a web application, unlike a library: only then Kotlin has registered the webpack tasks. */
private fun Project.isWebApplication(): Boolean = tasks.names.any { it.endsWith(WEBPACK_TASK) }

/** The `KotlinPlatformType`s of the targets `xemantic-ui-icon` has a Compose variant for. */
private val COMPOSE_PLATFORMS = setOf("jvm", "native")

/** The resources of a source set of Kotlin. */
private fun Any?.resources() = call("getResources") as SourceDirectorySet

/** Calls a [getter] of the Kotlin Gradle plugin, without its types. */
private fun Any?.call(getter: String): Any? = this!!.javaClass.getMethod(getter).invoke(this)

/**
 * Whether a task is a webpack task of Kotlin, bundling or serving an application, told without the types of the Kotlin Gradle plugin.
 * The webpack of the tests is none: Karma runs it, with the `webpack.config.d` of the project only.
 */
private fun Task.isKotlinWebpack(): Boolean = generateSequence<Class<*>>(javaClass) { it.superclass }
    .any { it.name == "org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack" }

/** The configurations of what the web targets of Kotlin are made of, the npm packages of their webpack included. */
private val WEB_IMPLEMENTATIONS = setOf("jsMainImplementation", "wasmJsMainImplementation")

/** The group of the libraries of filament-kmp. */
private const val FILAMENT_GROUP = "io.github.erkko68.filament"

/** What the name of a task of Kotlin bundling an application ends with, like `jsBrowserProductionWebpack`. */
private const val WEBPACK_TASK = "Webpack"

/**
 * An npm package of the tooling only, like `devNpm(name, version)` of a build script,
 * made without the types of the Kotlin Gradle plugin.
 */
private fun Project.devNpm(name: String, version: String): Dependency {
    val devNpm = dependencies.extensions.getByName("devNpm")
    // the method of its interface: the class implementing it is not public
    val invoke = generateSequence<Class<*>>(devNpm.javaClass) { it.superclass }
        .flatMap { type -> type.interfaces.asSequence() }
        .firstNotNullOf { type ->
            runCatching { type.getMethod("invoke", String::class.java, String::class.java) }.getOrNull()
        }
    return invoke.invoke(devNpm, name, version) as Dependency
}

/**
 * The source sets of Kotlin, found without the types of the Kotlin Gradle plugin:
 * this plugin depends on nothing but Gradle, to be applied next to any version of Kotlin.
 */
private fun Project.kotlinSourceSets(): NamedDomainObjectContainer<*> {
    val kotlin = extensions.getByName("kotlin")
    return kotlin.javaClass.getMethod("getSourceSets").invoke(kotlin) as NamedDomainObjectContainer<*>
}

/**
 * The libraries of the web variant of an application, where its components have their style sheets,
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
