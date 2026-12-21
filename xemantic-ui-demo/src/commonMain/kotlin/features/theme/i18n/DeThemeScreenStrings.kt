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

val deThemeScreenStrings = ThemeScreenStrings(
    `On the web` = """
        Der Eintrag unten in der Navigationsleiste wird von `themeSwitcherRailItem(viewModel)` hinzugefügt.
        Er zeigt das Symbol des Designs, zu dem er wechselt, und daneben dessen Namen, sobald die Leiste ausgeklappt ist.
        In einem schmalen Fenster hat die Schublade der Menüschaltfläche den Eintrag,
        hinzugefügt von `themeSwitcherItem(viewModel)`,
        einen Eintrag ihrer Liste, der auch den Namen dieses Designs zeigt.
        Eine Schaltfläche nur mit dem Symbol, die überall stehen kann, wird von `themeSwitcher(viewModel)` hinzugefügt.
        
        Das Design ist anfangs das, welches dieser Browser bevorzugt,
        und wird von `viewModel.applyTo(body)` als Klasse des Body gehalten, wo BeerCSS es liest.
        Einmal gewechselt, bleibt es im Local Storage erhalten:
        Nach dem Neuladen dieser Seite ist es wieder da.
    """.trimIndent()
)
