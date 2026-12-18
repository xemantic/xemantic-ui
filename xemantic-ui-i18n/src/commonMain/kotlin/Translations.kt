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
package com.xemantic.ui.i18n

/**
 * The translations of something to several languages: of a text, or of all the texts of a component,
 * held by a class with a property for each of them.
 *
 * ```kotlin
 * class GreetingStrings(val hello: String, val bye: String)
 *
 * val greetingTranslations = Translations(
 *     "en" to GreetingStrings(hello = "Hello", bye = "Bye"),
 *     "pl" to GreetingStrings(hello = "Cześć", bye = "Pa")
 * )
 *
 * val language = pickLanguage(supported = greetingTranslations.languages)
 * val strings = greetingTranslations[language]
 * ```
 *
 * A text missing in a translation does not compile, and none is looked up by a name which could be mistyped.
 * What is translated knows nothing about the languages: a component is given the strings to show.
 *
 * @param translations the translations by their language, a [BCP 47](https://www.rfc-editor.org/info/bcp47) tag,
 *   the first of them being the [default] one.
 * @throws IllegalArgumentException if there is no translation, or more than one of a language.
 */
public class Translations<out T>(
    vararg translations: Pair<String, T>
) {

    private val byLanguage: Map<String, T> = translations.toMap()

    /** The languages translated to, the one of the [default] translation first. */
    public val languages: List<String> = translations.map { it.first }

    init {
        require(translations.isNotEmpty()) { "No translation given" }
        val known = mutableSetOf<String>()
        languages.forEach { language ->
            require(known.add(language.normalized())) { "More than one translation of: $language" }
        }
    }

    /** The translation given when there is none of a language, and the one to start with: the first one. */
    public val default: T = translations.first().second

    /**
     * The translation of the [language], or of the language it is a regional variant of,
     * as [pickLanguage] finds it, or else the [default] one.
     */
    public operator fun get(language: String): T = byLanguage.getValue(
        pickLanguage(supported = languages, preferred = listOf(language))
    )

}
