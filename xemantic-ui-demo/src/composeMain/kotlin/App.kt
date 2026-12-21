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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.xemantic.ui.demo.features.FeaturesScreen
import com.xemantic.ui.demo.features.NavigationScreen
import com.xemantic.ui.demo.features.ThemeScreen
import com.xemantic.ui.demo.features.TreeScreen
import com.xemantic.ui.demo.features.TimeScreen
import com.xemantic.ui.demo.home.HomeScreen
import com.xemantic.ui.demo.i18n.translations
import com.xemantic.ui.demo.settings.SettingsScreen
import com.xemantic.ui.i18n.pickLanguage
import com.xemantic.ui.navigation.Navigation
import com.xemantic.ui.navigation.NavigationStrings
import com.xemantic.ui.navigation.NavigationViewModel
import com.xemantic.ui.navigation.i18n.translations
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.storage.localStorage
import com.xemantic.ui.theme.Theme
import com.xemantic.ui.theme.ThemeSwitcherItem
import com.xemantic.ui.theme.ThemeSwitcherRailItem
import com.xemantic.ui.theme.ThemeViewModel
import com.xemantic.ui.theme.animateColorScheme
import com.xemantic.ui.theme.preferred
import com.xemantic.ui.theme.ThemeStrings
import com.xemantic.ui.theme.i18n.translations

/**
 * The demo made of Compose components: the same screens as on the web, of the same destinations.
 *
 * @param storage where the choices of the user are kept: the preferences on the desktop, the user defaults on iOS.
 * @param language the language the demo is shown in until the user chooses one in the settings:
 *   the one the user prefers the most, of the ones it is translated to.
 */
@Composable
fun App(
    // xemantic-ui-storage: what the local storage is to the web demo
    storage: LocalStorage = remember { localStorage("com.xemantic.ui.demo") },
    // xemantic-ui-i18n: picked once, and asked of the translations of each module, and of the demo itself
    language: String = remember { pickLanguage(supported = DemoStrings.translations.languages) }
) {
    // xemantic-ui-theme: the theme chosen before, or the one the system prefers
    val preferred = Theme.preferred
    val themeViewModel = remember(storage) { ThemeViewModel(preferred, storage) }
    val theme by themeViewModel.theme.collectAsState()

    // the language chosen in the settings before, or else the one given: every text below is of the one shown,
    // so all of them are composed again once the user chooses another one
    val languageViewModel = remember(storage, language) {
        LanguageViewModel(DemoStrings.translations.languages, preferred = language, storage)
    }
    val shown by languageViewModel.language.collectAsState()

    val strings = DemoStrings.translations[shown]

    // there is no address bar here, and no history of a browser: the destinations gone through are kept here, home at first
    val backStack = rememberBackStack<Destination>(start = Destination.Home)

    // xemantic-ui-navigation: what the user chooses from, and where the user is.
    // Its items are labeled in one language, so it is made anew in the one chosen, where the user is: at the settings
    val navigation = remember(strings, storage) {
        NavigationViewModel(
            items = Destination.items(strings),
            storage = storage,
            destination = backStack.last(),
            category = Destination::category
        )
    }
    // each destination the user moves to is one more to go back through
    BackStackEffect(backStack, navigation)

    val colors = if (theme == Theme.DARK) DarkColors else LightColors

    MaterialTheme(
        // xemantic-ui-theme: all the colors go to the ones of the theme switched to together, over some time
        colorScheme = animateColorScheme(colors)
    ) {
        Surface(Modifier.fillMaxSize()) {

            // xemantic-ui-navigation: the rail, or the menu button and the drawer, around the screen
            Navigation(
                viewModel = navigation,
                // the filled icon for the destination the user is at, as Material 3 wants it
                icon = { icon, selected -> DestinationIcon(icon, selected) },
                strings = NavigationStrings.translations[shown],
                brand = { Logo() },
                // the top app bar titles each screen, and leads back from a feature to the features
                title = { it.title(strings) },
                // but the home screen, where the logo is in its place
                titleContent = { destination, text -> if (destination == Destination.Home) Logo() else text() },
                // the icons of the bar, and its title, start where the screens below do
                contentMargin = ScreenMargin,
                // xemantic-ui-theme: the switcher is at hand on every screen, at the bottom of the rail,
                // an item of it, naming the theme next to its icon when the rail is expanded
                railActions = {
                    val expanded by navigation.expanded.collectAsState()
                    ThemeSwitcherRailItem(
                        viewModel = themeViewModel,
                        expanded = expanded,
                        strings = ThemeStrings.translations[shown]
                    ) {
                        ThemeIcon(it)
                    }
                },
                // or in the drawer of a small window, where there is room for the name of the theme next to its icon
                drawerActions = {
                    ThemeSwitcherItem(
                        viewModel = themeViewModel,
                        strings = ThemeStrings.translations[shown]
                    ) {
                        ThemeIcon(it)
                    }
                }
            ) {
                // the transitions of Material 3, the same whether the user goes to a destination, or back to it
                val transition = rememberScreenTransition(navigation)
                // Navigation 3 keeps the entry of a screen it shows, with what its content was given then:
                // what changes while the screen stays, like the texts of another language, is a state the content reads
                val screen by rememberUpdatedState(Screen(strings, theme, navigation))
                // Navigation 3: shows the screen of the last destination, its key, and goes back the way of the platform,
                // like the back of Android, or the swipe of iOS, which stays the one of the platform while it follows the finger
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.back(navigation) },
                    transitionSpec = transition,
                    popTransitionSpec = transition
                ) { destination ->
                    NavEntry(destination, metadata = mapOf(DestinationKey to destination)) {
                        ScreenOf(destination, screen.strings, screen.theme, screen.navigation, languageViewModel)
                    }
                }
            }

        }
    }
}

/**
 * The colors of the light theme: made once, as a color scheme made anew would be another one to animate to.
 */
internal val LightColors = lightColorScheme()

/**
 * The colors of the dark theme.
 */
internal val DarkColors = darkColorScheme()

/**
 * What is left before a screen, and after it: where Material 3 has the icons of the items of the navigation drawer,
 * so the menu button of a small window, above the screen, is in line with both.
 */
private val ScreenMargin = 28.dp

/**
 * What the screen of a destination is shown with, which changes while the user stays there.
 */
private class Screen(
    val strings: DemoStrings,
    val theme: Theme,
    val navigation: NavigationViewModel<Destination>
)

/**
 * What is shown at the [destination]: the screen itself, titled by the top app bar of the navigation.
 */
@Composable
private fun ScreenOf(
    // the destination of this screen, not where the user is: the one left is still shown while the next one comes in
    destination: Destination,
    strings: DemoStrings,
    theme: Theme,
    navigation: NavigationViewModel<Destination>,
    languageViewModel: LanguageViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenMargin, vertical = 16.dp)
            .widthIn(max = 840.dp)
            .testTag("screen:$destination"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (destination) {
            Destination.Home -> HomeScreen(strings)
            Destination.Features -> FeaturesScreen(strings, theme) { navigation.navigate(it) }
            Destination.Feature.TIME -> TimeScreen()
            Destination.Feature.NAVIGATION -> NavigationScreen()
            Destination.Feature.THEME -> ThemeScreen()
            Destination.Feature.TREE -> TreeScreen()
            Destination.Settings -> SettingsScreen(strings, languageViewModel)
            // no address leads here, and no card to BeerCSS, so nothing does: the web demo alone shows them
            Destination.Feature.BEERCSS,
            is Destination.NotFound -> Text(destination.description(strings))
        }
    }
}

/**
 * The icon of a theme, what `light_mode` and `dark_mode` of Material Symbols are to the web demo.
 */
@Composable
private fun ThemeIcon(theme: Theme) {
    // the switcher tells a screen reader what it does
    Icon(if (theme == Theme.DARK) Icons.Default.DarkMode else Icons.Default.LightMode, contentDescription = null)
}

/**
 * An item of the navigation names a Material Symbols icon, which is a font on the web.
 * Here the closest of the icons coming with Compose is drawn for it.
 */
@Composable
private fun DestinationIcon(icon: String, selected: Boolean) {
    val imageVector = when (icon) {
        "home" -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        "widgets" -> if (selected) Icons.Filled.Widgets else Icons.Outlined.Widgets
        "settings" -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
        // an item added without an icon here fails the first test showing the navigation
        else -> error("There is no icon called $icon")
    }
    // the label of the item stands next to its icon
    Icon(imageVector, contentDescription = null)
}
