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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.aria.role
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.kotlin.js.dom.html.main
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.ui.demo.features.beerCssScreen
import com.xemantic.ui.demo.features.beercss.BeerCssScreenStrings
import com.xemantic.ui.demo.features.featuresScreen
import com.xemantic.ui.demo.features.filament.FilamentScreenStrings
import com.xemantic.ui.demo.features.filamentScreen
import com.xemantic.ui.demo.features.navigation.NavigationScreenStrings
import com.xemantic.ui.demo.features.navigationScreen
import com.xemantic.ui.demo.features.theme.ThemeScreenStrings
import com.xemantic.ui.demo.features.time.TimeScreenStrings
import com.xemantic.ui.demo.features.themeScreen
import com.xemantic.ui.demo.features.timeScreen
import com.xemantic.ui.demo.features.treeScreen
import com.xemantic.ui.demo.home.homeScreen
import com.xemantic.ui.demo.settings.settingsScreen
import com.xemantic.ui.navigation.NavigationStrings
import com.xemantic.ui.navigation.NavigationTransition
import com.xemantic.ui.navigation.NavigationViewModel
import com.xemantic.ui.navigation.navigation
import com.xemantic.ui.navigation.screens
import com.xemantic.ui.theme.ThemeStrings
import com.xemantic.ui.theme.ThemeViewModel
import com.xemantic.ui.theme.themeSwitcherItem
import com.xemantic.ui.theme.themeSwitcherRailItem
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineScope

/**
 * Adds the demo made of BeerCSS elements: the navigation, and next to it the screen of the destination the [navigationViewModel] is at,
 * replaced each time the user moves.
 *
 * @param strings xemantic-ui-i18n: the texts of the demo itself.
 * @param timeScreenStrings xemantic-ui-i18n: the texts of the time screen, kept next to it.
 * @param navigationScreenStrings xemantic-ui-i18n: the texts of the navigation screen, kept next to it.
 * @param themeScreenStrings xemantic-ui-i18n: the texts of the theme screen, kept next to it.
 * @param filamentScreenStrings xemantic-ui-i18n: the texts of the Filament screen, kept next to it.
 * @param beerCssScreenStrings xemantic-ui-i18n: the texts of the BeerCSS screen, kept next to it.
 * @param navigationViewModel xemantic-ui-navigation: where the user is.
 * @param themeViewModel xemantic-ui-theme: the theme of the demo, which the switcher changes.
 * @param languageViewModel the language of the demo, which the settings screen changes:
 *   the [strings], and all the other ones, are of one language, so what adds the demo adds it anew in the one chosen.
 * @param navigationStrings xemantic-ui-navigation: what a screen reader calls the parts of the navigation.
 * @param themeStrings xemantic-ui-theme: what a screen reader calls the theme switcher.
 * @param scope what the demo collects in, cancelled when the page is closed.
 */
fun NodeBuilder<*>.app(
    strings: DemoStrings,
    timeScreenStrings: TimeScreenStrings,
    navigationScreenStrings: NavigationScreenStrings,
    themeScreenStrings: ThemeScreenStrings,
    filamentScreenStrings: FilamentScreenStrings,
    beerCssScreenStrings: BeerCssScreenStrings,
    navigationViewModel: NavigationViewModel<Destination>,
    themeViewModel: ThemeViewModel,
    languageViewModel: LanguageViewModel,
    navigationStrings: NavigationStrings,
    themeStrings: ThemeStrings,
    scope: CoroutineScope
) {

    // xemantic-ui-navigation: the rail, or the menu button and the drawer, next to the main element
    navigation(
        viewModel = navigationViewModel,
        // what the user chooses from, labeled in the language of the demo
        items = Destination.items(strings),
        // each item is a link to where its destination is on the web
        routes = Routes,
        scope = scope,
        strings = navigationStrings,
        // xemantic-ui-theme: the switcher is at hand on every screen, at the bottom of the rail,
        // an item of it, naming the theme next to its icon when the rail is expanded
        railActions = {
            themeSwitcherRailItem(
                viewModel = themeViewModel,
                strings = themeStrings,
                expanded = navigationViewModel.expanded,
                scope = scope
            )
        },
        // or, in a narrow window, in the drawer, where there is room for the name of the theme next to its icon
        drawerActions = {
            themeSwitcherItem(
                viewModel = themeViewModel,
                strings = themeStrings,
                scope = scope
            )
        },
        // the top app bar titles each screen, and leads back from a feature to the features
        title = { it.title(strings) }
    ) {
        // the logo, drawn by css/app.css, an image to a screen reader
        h6 {
            span("x-app-logo") {
                role = "img"
                aria.label = "xemantic-ui demo"
            }
        }
    }
    main("responsive") {
        // the destination of the screen shown, none before the first one
        var left: Destination? = null
        // xemantic-ui-navigation: the screen of the destination the view model is at, replaced when the user moves,
        // and given a scope cancelled when it is replaced
        screens(navigationViewModel, scope) { destination, screenScope ->
            document.title = "${destination.title(strings)} — xemantic-ui demo"
            // xemantic-ui-navigation: how the screen comes in is told by what the destination is to the one left,
            // as in the Compose demo: fading in at the top level, and also moving in when the user goes below a destination,
            // from the right, or back from there, from the left
            val side = when (left?.let { navigationViewModel.transition(from = it, to = destination) }) {
                NavigationTransition.FORWARD -> " right"
                NavigationTransition.BACKWARD -> " left"
                else -> ""
            }
            left = destination
            // each screen is a BeerCSS page of its own, replacing the one before: titled by the top app bar of the navigation
            div("page active$side") {
                when (destination) {
                    Destination.Home -> homeScreen(strings, screenScope)
                    Destination.Features -> featuresScreen(strings, navigationViewModel)
                    Destination.Feature.TIME -> timeScreen(timeScreenStrings)
                    Destination.Feature.NAVIGATION -> navigationScreen(navigationScreenStrings)
                    Destination.Feature.THEME -> themeScreen(themeScreenStrings)
                    Destination.Feature.TREE -> treeScreen(screenScope)
                    Destination.Feature.FILAMENT -> filamentScreen(filamentScreenStrings, strings, screenScope)
                    Destination.Feature.BEERCSS -> beerCssScreen(beerCssScreenStrings)
                    Destination.Settings -> settingsScreen(strings, languageViewModel)
                    is Destination.NotFound -> p { +destination.description(strings) }
                }
            }
        }
    }

}
