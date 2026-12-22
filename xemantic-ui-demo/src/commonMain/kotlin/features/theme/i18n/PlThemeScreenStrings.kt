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

package com.xemantic.ui.demo.features.theme.i18n

import com.xemantic.ui.demo.features.theme.ThemeScreenStrings

val plThemeScreenStrings = ThemeScreenStrings(
    `On the web` = """
        Element u dołu paska nawigacji jest dodany przez `themeSwitcherRailItem(viewModel)`.
        Pokazuje ikonę motywu, na który przełącza, a obok niej nazwę tego motywu, gdy pasek jest rozwinięty.
        W wąskim oknie szuflada przycisku menu ma przełącznik
        dodany przez `themeSwitcherItem(viewModel)`,
        element jej listy pokazujący także nazwę tego motywu.
        Przycisk z samą ikoną, do umieszczenia gdziekolwiek, jest dodawany przez `themeSwitcher(viewModel)`.
        
        Motyw jest na początku tym, który preferuje ta przeglądarka,
        a `viewModel.applyTo(body)` utrzymuje go jako klasę elementu body, skąd odczytuje go BeerCSS.
        Po przełączeniu jest zapamiętany w local storage:
        wystarczy odświeżyć tę stronę, żeby zacząć od niego ponownie.
    """.trimIndent()
)
