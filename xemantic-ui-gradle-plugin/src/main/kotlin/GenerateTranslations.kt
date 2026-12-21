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
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.SkipWhenEmpty
import org.gradle.api.tasks.TaskAction

/**
 * Writes the `Translations` of the texts of an application, see `xemantic-ui-i18n`, out of the languages
 * they are in: each a property named after its language and type, in a file of its own, in the `i18n` package.
 *
 * ```kotlin
 * // i18n/EnAppStrings.kt
 * val enAppStrings = AppStrings(Settings = "Settings")
 *
 * // i18n/PlAppStrings.kt
 * val plAppStrings = AppStrings(Settings = "Ustawienia")
 * ```
 *
 * Of these the task writes `AppTranslations.kt`, to the same package and of the same visibility,
 * so that a language is added to an application by adding its file, and nothing else:
 *
 * ```kotlin
 * private val appTranslations: Translations<AppStrings> = Translations(
 *     "en" to enAppStrings,
 *     "pl" to plAppStrings
 * )
 *
 * val AppStrings.Companion.translations: Translations<AppStrings> get() = appTranslations
 * ```
 *
 * They are asked for as `AppStrings.translations`, an extension of the companion object of the strings,
 * so the class of the strings has to declare one, be it empty: `companion object`.
 *
 * The language is the part of the name before the type, a regional variant being written as `ptBrAppStrings`, for `pt-BR`.
 * The translations of each type of strings found are written to a file of their own.
 */
@CacheableTask
public abstract class GenerateTranslations : DefaultTask() {

    /**
     * The Kotlin source files of the strings, one for each language: by default every `*Strings.kt`
     * of an `i18n` folder in `src/commonMain/kotlin`, or in `src/main/kotlin`.
     * The `generateTestTranslations` task takes the ones in `src/commonTest/kotlin`, or in `src/test/kotlin`.
     */
    @get:InputFiles
    @get:SkipWhenEmpty
    @get:IgnoreEmptyDirectories
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    public abstract val strings: ConfigurableFileCollection

    /**
     * The language of the translation given when there is none of the language asked for,
     * the first one of the translations: `en` by default. Without strings in this language,
     * the default one is the first of the others by the alphabet.
     */
    @get:Input
    public abstract val defaultLanguage: Property<String>

    /** The folder to write the Kotlin source files of the translations to, a source folder of their own. */
    @get:OutputDirectory
    public abstract val translations: DirectoryProperty

    init {
        group = "xemantic-ui"
        defaultLanguage.convention("en")
    }

    @TaskAction
    public fun generate() {
        val dir = translations.get().asFile
        // the translations of the strings no longer there
        dir.deleteRecursively()
        strings.files
            .sortedBy { it.name }
            .map { languageStrings(it.name, it.readText()) }
            .groupBy { it.packageName to it.type }
            .forEach { (key, ofType) ->
                val (packageName, type) = key
                val packageDir = dir.resolve(packageName.orEmpty().replace("`", "").replace('.', '/'))
                packageDir.mkdirs()
                packageDir
                    .resolve(translationsName(type).replaceFirstChar { it.uppercase() } + ".kt")
                    .writeText(translationsSource(ofType, defaultLanguage.get(), path))
            }
    }

}
