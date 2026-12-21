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

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.xemantic.ui.navigation.NavigationRailAction
import com.xemantic.ui.theme.i18n.enThemeStrings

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

/**
 * An item of a navigation drawer switching between the light and the dark theme,
 * where there is room for words, like in the drawer of the navigation.
 * It shows the icon and the name of the theme it switches to, and looks like a destination of the drawer.
 *
 * A test finds it by its tag, `x-ui-theme-switcher-item`, unless the [modifier] gives it another one.
 *
 * @param viewModel the theme to switch, and to stay in step with.
 * @param modifier the modifier of the item.
 * @param strings what a theme is called, in English by default,
 *   see [ThemeStrings.translations] [com.xemantic.ui.theme.i18n.translations] for the other languages.
 * @param icon the icon of a theme, drawn by the application.
 */
@Composable
public fun ThemeSwitcherItem(
    viewModel: ThemeViewModel,
    modifier: Modifier = Modifier,
    strings: ThemeStrings = enThemeStrings,
    icon: @Composable (Theme) -> Unit
) {
    val theme by viewModel.theme.collectAsState()
    val offered = theme.opposite
    NavigationDrawerItem(
        label = { Text(strings.label(offered)) },
        // an action, never the place the user is at
        selected = false,
        onClick = { viewModel.toggle() },
        modifier = modifier
            // the padding of a destination of the drawer
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .testTag("x-ui-theme-switcher-item")
            // what a screen reader tells: what the item does, more than the name of the theme tells.
            // It is told instead of the name next to the icon, not with it:
            // a description takes the place of the text, on the desktop and on iOS
            .semantics { contentDescription = strings.switchTo(offered) },
        icon = { icon(offered) }
    )
}

/**
 * What switches between the light and the dark theme at the bottom of the rail of the navigation,
 * a `NavigationRailAction` of `xemantic-ui-navigation`:
 * a round button of the icon of the theme it switches to in the collapsed rail,
 * and an item looking like a destination when the rail is [expanded], where there is room for the name of that theme next to the icon.
 * The icon is above the ones of the destinations, and stays where it is when the rail expands,
 * while the name slides out from under it, fading in, as the labels of the destinations do, and with them:
 *
 * ```kotlin
 * Navigation(
 *     viewModel = navigation,
 *     icon = { /* the icon */ },
 *     railActions = {
 *         val expanded by navigation.expanded.collectAsState()
 *         ThemeSwitcherRailItem(theme, expanded) { /* the icon */ }
 *     }
 * ) {
 *     // the content
 * }
 * ```
 *
 * A test finds it by its tag, `x-ui-theme-switcher-rail-item`, unless the [modifier] gives it another one.
 *
 * @param viewModel the theme to switch, and to stay in step with.
 * @param expanded whether the rail is expanded.
 * @param modifier the modifier of the item.
 * @param strings what a theme is called, and what a screen reader calls the item, in English by default,
 *   see [ThemeStrings.translations] [com.xemantic.ui.theme.i18n.translations] for the other languages.
 * @param icon the icon of a theme, drawn by the application.
 */
@Composable
public fun ThemeSwitcherRailItem(
    viewModel: ThemeViewModel,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    strings: ThemeStrings = enThemeStrings,
    icon: @Composable (Theme) -> Unit
) {
    val theme by viewModel.theme.collectAsState()
    val offered = theme.opposite
    // xemantic-ui-navigation: what an action of the rail looks like, and how it expands with the rail
    NavigationRailAction(
        expanded = expanded,
        onClick = { viewModel.toggle() },
        modifier = modifier
            .testTag("x-ui-theme-switcher-rail-item")
            // what a screen reader tells: what the item does, more than the name of the theme tells.
            // It is told instead of the name next to the icon of the expanded rail, not with it:
            // a description takes the place of the text, on the desktop and on iOS
            .semantics { contentDescription = strings.switchTo(offered) },
        icon = { icon(offered) }
    ) {
        Text(
            text = strings.label(offered),
            maxLines = 1,
            softWrap = false
        )
    }
}
