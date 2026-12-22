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

package com.xemantic.ui.demo

import com.xemantic.ui.storage.LocalStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The language the demo is shown in, shared by what shows the demo, and by the settings screen, which changes it:
 * it starts as the one the user chose before, or else as the preferred one.
 * What the theme view model of xemantic-ui-theme is to the theme, kept by the demo itself:
 * an application is made of the texts of one language, so what shows it starts again in the one chosen.
 *
 * @param languages xemantic-ui-i18n: the languages the demo is translated to, which the user chooses from.
 * @param preferred the language to show the demo in until the user chooses one:
 *   the one the platform prefers the most, of the ones it is translated to.
 * @param storage xemantic-ui-storage: where the choice of the user is kept, to be the language the demo starts in the next time.
 * @param key the key the chosen language is kept under.
 */
class LanguageViewModel(
    val languages: List<String>,
    preferred: String,
    private val storage: LocalStorage,
    private val key: String = "language"
) {

    /**
     * The language the demo is to be shown in: the one of now is its value,
     * and what collects it is given that one at once, and then each language it changes to.
     */
    val language: StateFlow<String>
        // the choice according to the storage, unless the demo is no longer translated to it
        field = MutableStateFlow(storage[key]?.takeIf { it in languages } ?: preferred)

    /**
     * Shows the demo in the [language], which is the choice of the user, so it is stored.
     *
     * @throws IllegalArgumentException if the demo is not translated to the [language].
     */
    fun choose(language: String) {
        require(language in languages) { "No translation to: $language" }
        if (language == this.language.value) return
        storage[key] = language
        this.language.value = language
    }

}

/**
 * What a language the demo is translated to calls itself, which is how it is offered to a user:
 * the one looking for it may not read the language the demo is shown in.
 */
fun languageName(
    language: String
): String = when (language) {
    "en" -> "English"
    "de" -> "Deutsch"
    "pl" -> "Polski"
    // a language translated to without a name here fails the test of the names
    else -> language
}
