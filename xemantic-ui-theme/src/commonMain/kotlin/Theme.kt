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

package com.xemantic.ui.theme

import com.xemantic.ui.storage.LocalStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * How an application looks: light, or dark.
 */
public enum class Theme {

    LIGHT,
    DARK;

    /** The theme a switcher offers when this one is on. */
    public val opposite: Theme get() = when (this) {
        LIGHT -> DARK
        DARK -> LIGHT
    }

    /* Needed for platform-specific companion extensions */
    public companion object

}

/**
 * The theme of an application, shared by whatever shows it, and by whatever switches it:
 * it starts as the one the user chose before, or else as the one the platform prefers.
 *
 * @param preferred the theme of the platform, like the color scheme the browser, or the system, is set to:
 *   `Theme.preferred` on the web, and in Compose.
 * @param storage where the choice of the user is kept, to be the theme the application starts with the next time.
 * @param key the key the name of the chosen theme is kept under.
 */
public class ThemeViewModel(
    private val preferred: Theme,
    private val storage: LocalStorage,
    private val key: String = "theme"
) {

    /** The theme chosen according to the storage, or else the preferred one. */
    private fun stored(): Theme = storage[key]?.let { name ->
        Theme.entries.find { it.name == name }
    } ?: preferred

    private val state = MutableStateFlow(stored())

    /**
     * The theme the application is to be shown in: the one of now is its value,
     * and what collects it is given that one at once, and then each theme it changes to.
     */
    public val theme: StateFlow<Theme> = state.asStateFlow()

    /**
     * Shows the application in the [theme], which is the choice of the user, so it is stored.
     */
    public fun choose(theme: Theme) {
        if (theme == state.value) return
        storage[key] = theme.name
        state.value = theme
    }

    /**
     * Switches to the [Theme.opposite] theme.
     */
    public fun toggle() {
        choose(state.value.opposite)
    }

}
