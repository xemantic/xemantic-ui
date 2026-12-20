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

package com.xemantic.ui.demo.features

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * xemantic-ui-theme: what to look at, as the switcher itself is part of the navigation.
 */
@Composable
fun ThemeScreen() {
    Text(
        "The item at the bottom of the navigation rail is a ThemeSwitcherRailItem(viewModel, expanded). " +
                "It shows the icon of the theme it switches to, and the name of that theme next to it once the rail is expanded. " +
                "In a narrow window the drawer of the menu button has a ThemeSwitcherItem(viewModel) instead."
    )
    Text(
        "The theme starts as the one the system prefers, and the color scheme of the demo follows it. " +
                "Once switched, it is kept in the storage of the application: start the demo again to start with it."
    )
}
