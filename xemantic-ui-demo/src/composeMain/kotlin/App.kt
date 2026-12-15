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

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import com.xemantic.ui.i18n.pickLanguage
import com.xemantic.ui.navigation.Destination
import com.xemantic.ui.navigation.Navigation
import com.xemantic.ui.navigation.NavigationStrings
import com.xemantic.ui.navigation.NavigationViewModel
import com.xemantic.ui.navigation.i18n.translations
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.storage.localStorage
import com.xemantic.ui.theme.Theme
import com.xemantic.ui.theme.ThemeSwitcher
import com.xemantic.ui.theme.ThemeViewModel
import com.xemantic.ui.theme.ThemeStrings
import com.xemantic.ui.theme.i18n.translations

/**
 * The demo made of Compose components: the same screens as on the web, at the same locations.
 *
 * @param storage where the choices of the user are kept: the preferences on the desktop, the user defaults on iOS.
 * @param language the language the demo is shown in: the one the user prefers the most, of the ones it is translated to.
 */
@Composable
fun App(
    // xemantic-ui-storage: what the local storage is to the web demo
    storage: LocalStorage = remember { localStorage("com.xemantic.ui.demo") },
    // xemantic-ui-i18n: picked once, and asked of the translations of each module, and of the demo itself
    language: String = remember { pickLanguage(supported = DemoStrings.translations.languages) }
) {
    // xemantic-ui-theme: the theme chosen before, or the one the system prefers
    val preferred = if (isSystemInDarkTheme()) Theme.DARK else Theme.LIGHT
    val themeViewModel = remember(storage) { ThemeViewModel(preferred, storage) }
    val theme by themeViewModel.theme.collectAsState()

    val strings = DemoStrings.translations[language]

    // xemantic-ui-navigation: where the user is, at home at first
    val navigation = remember(strings, storage) {
        NavigationViewModel(Screen.destinations(strings), storage)
    }

    MaterialTheme(
        colorScheme = if (theme == Theme.DARK) darkColorScheme() else lightColorScheme()
    ) {
        Surface(Modifier.fillMaxSize()) {

            // there is no address bar here, and no history of a browser: the locations gone through are kept here
            val backStack = rememberBackStack(navigation)

            // xemantic-ui-navigation: the rail, or the menu button and the drawer, around the screen
            Navigation(
                viewModel = navigation,
                icon = { DestinationIcon(it) },
                strings = NavigationStrings.translations[language],
                brand = { Text("xemantic-ui") }
            ) {
                // Navigation 3: shows the screen at the last location, and goes back the way of the platform,
                // like the back of Android, or the swipe of iOS
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.back(navigation) }
                ) { location ->
                    NavEntry(location) {
                        ScreenAt(location, strings, language, navigation, themeViewModel)
                    }
                }
            }

        }
    }
}

/**
 * What is shown at the [location]: its title next to the theme switcher, and below them the screen itself.
 */
@Composable
private fun ScreenAt(
    location: String,
    strings: DemoStrings,
    language: String,
    navigation: NavigationViewModel,
    themeViewModel: ThemeViewModel
) {
    // the screen of this location, not of where the user is: the one left is still shown while the next one comes in
    val screen = Screen.at(location)
    val feature = Screen.Feature.at(location)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .widthIn(max = 840.dp)
            .testTag("screen:$location"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = strings.titleAt(location),
                // what the h3 is to the web demo: a title looking like one is not yet one to a screen reader
                modifier = Modifier.weight(1f).semantics { heading() }.testTag("title"),
                style = MaterialTheme.typography.headlineMedium
            )
            ThemeSwitcher(
                viewModel = themeViewModel,
                modifier = Modifier.testTag("theme-switcher"),
                strings = ThemeStrings.translations[language]
            ) {
                Icon(if (it == Theme.DARK) Icons.Default.DarkMode else Icons.Default.LightMode, contentDescription = null)
            }
        }
        when (feature) {
            TIME -> TimeScreen()
            NAVIGATION -> NavigationScreen()
            THEME -> ThemeScreen()
            TREE -> TreeScreen()
            null -> when (screen) {
                HOME -> HomeScreen(strings) { navigation.navigate(it) }
                FEATURES -> FeaturesScreen(strings) { navigation.navigate(it) }
                null -> Text(strings.`There is nothing at`(location))
            }
        }
    }
}

/**
 * A section names a Material Symbols icon, which is a font on the web.
 * Here the closest of the icons coming with Compose is drawn for it:
 * a section added without one does not compile.
 */
private val Screen.imageVector: ImageVector get() = when (this) {
    HOME -> Icons.Default.Home
    FEATURES -> Icons.AutoMirrored.Filled.List
}

@Composable
private fun DestinationIcon(destination: Destination) {
    // each destination of the demo is the one of a section
    val screen = Screen.entries.first { it.path == destination.href }
    // the label of the destination stands next to its icon
    Icon(screen.imageVector, contentDescription = null)
}
