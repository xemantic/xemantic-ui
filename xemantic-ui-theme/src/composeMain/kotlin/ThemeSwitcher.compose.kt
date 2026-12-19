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

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.xemantic.ui.theme.i18n.enThemeStrings

/**
 * The theme the system prefers: [Theme.LIGHT] unless it is set to the dark one.
 */
public val Theme.Companion.preferred: Theme
    @Composable
    @ReadOnlyComposable
    get() = if (isSystemInDarkTheme()) Theme.DARK else Theme.LIGHT

/**
 * A button switching between the light and the dark theme. It shows the icon of the theme it switches to.
 *
 * A test finds it by its tag, `x-ui-theme-switcher`, unless the [modifier] gives it another one.
 *
 * @param viewModel the theme to switch, and to stay in step with.
 * @param modifier the modifier of the button.
 * @param strings what a screen reader calls the button, in English by default,
 *   see [ThemeStrings.translations] [com.xemantic.ui.theme.i18n.translations] for the other languages.
 * @param icon the icon of a theme, drawn by the application.
 */
@Composable
public fun ThemeSwitcher(
    viewModel: ThemeViewModel,
    modifier: Modifier = Modifier,
    strings: ThemeStrings = enThemeStrings,
    icon: @Composable (Theme) -> Unit
) {
    val theme by viewModel.theme.collectAsState()
    val offered = theme.opposite
    IconButton(
        onClick = { viewModel.toggle() },
        modifier = modifier
            .testTag("x-ui-theme-switcher")
            .semantics { contentDescription = strings.switchTo(offered) }
    ) {
        icon(offered)
    }
}
