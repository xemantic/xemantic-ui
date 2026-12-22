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

val enThemeScreenStrings = ThemeScreenStrings(
    `On the web` = """
        The item at the bottom of the navigation rail is added by `themeSwitcherRailItem(viewModel)`.
        It shows the icon of the theme it switches to, and the name of that theme next to it once the rail is expanded.
        In a narrow window the drawer of the menu button has the one
        added by `themeSwitcherItem(viewModel)`,
        an item of its list showing also the name of that theme.
        A button of the icon alone, to be put anywhere, is added by `themeSwitcher(viewModel)`.
        
        The theme starts as the one this browser prefers,
        and is kept as the class of the body, where BeerCSS reads it, by `viewModel.applyTo(body)`.
        Once switched, it is kept in the local storage:
        reload this page to start with it again.
    """.trimIndent()
)
