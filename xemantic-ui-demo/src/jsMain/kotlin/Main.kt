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

import com.xemantic.kotlin.js.browser.pageScope
import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.ui.beercss.beerCssRipple
import com.xemantic.ui.demo.features.beercss.BeerCssScreenStrings
import com.xemantic.ui.demo.features.beercss.i18n.translations
import com.xemantic.ui.demo.features.filament.FilamentScreenStrings
import com.xemantic.ui.demo.features.filament.i18n.translations
import com.xemantic.ui.demo.features.navigation.NavigationScreenStrings
import com.xemantic.ui.demo.features.navigation.i18n.translations
import com.xemantic.ui.demo.features.theme.ThemeScreenStrings
import com.xemantic.ui.demo.features.theme.i18n.translations
import com.xemantic.ui.demo.features.time.TimeScreenStrings
import com.xemantic.ui.demo.features.time.i18n.translations
import com.xemantic.ui.demo.i18n.translations
import com.xemantic.ui.i18n.pickLanguage
import com.xemantic.ui.navigation.NavigationStrings
import com.xemantic.ui.navigation.browserNavigationViewModel
import com.xemantic.ui.navigation.i18n.translations
import com.xemantic.ui.navigation.router
import com.xemantic.ui.storage.browserLocalStorage
import com.xemantic.ui.theme.ThemeStrings
import com.xemantic.ui.theme.applyTo
import com.xemantic.ui.theme.browserThemeViewModel
import com.xemantic.ui.theme.i18n.translations
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import com.xemantic.kotlin.js.dom.element.set

fun main() {

    // the style sheets of the demo itself: the ones of its components are brought by the components
    styles()

    // xemantic-ui-beercss: the ripple of whatever is of the ripple class, the items of the navigation and the cards of the features,
    // also of what is added to the document later. Once, here: it is a script next to its style sheet, not brought by the components
    beerCssRipple()

    val body = document.body!!

    // xemantic-ui-i18n: the language chosen in the settings before, or else the one the browser prefers the most,
    // of the ones the demo is translated to.
    // xemantic-ui-storage: the choice is kept in the local storage of the browser
    val languageViewModel = LanguageViewModel(
        languages = DemoStrings.translations.languages,
        preferred = pickLanguage(supported = DemoStrings.translations.languages),
        storage = browserLocalStorage()
    )
    // picked once, and asked of the translations of each module, and of the demo itself
    val language = languageViewModel.language.value
    // what a screen reader pronounces the page in, and a browser offers to translate it from
    document.documentElement!!["lang"] = language

    // xemantic-ui-i18n: the translations of the demo itself, in the language picked
    val strings = DemoStrings.translations[language]

    // xemantic-ui-navigation: where the user is: at what the routes find where the page was loaded at.
    // xemantic-ui-storage: the rail is as expanded as the user left it, according to the local storage of the browser
    val navigationViewModel = browserNavigationViewModel(
        routes = Routes,
        category = Destination::category
    )

    // xemantic-ui-theme: the theme chosen before, or the one the browser prefers
    val themeViewModel = browserThemeViewModel()

    // what the application collects in, cancelled when the page is gone for good
    val scope = pageScope()

    // xemantic-ui-router: the links of the navigation, and the history, move the user without a reload,
    // and where the demo moves the user itself is put on the history, to go back from
    navigationViewModel.router(Routes, scope)

    // the demo is made of the texts of one language: once another one is chosen, the page is loaded again,
    // at the address it is at, to start in that one, which the storage tells by then
    languageViewModel.language
        .drop(1) // the language of now, which the demo is shown in
        .onEach { window.location.reload() }
        .launchIn(scope)

    // the theme is kept as the BeerCSS class of the body
    themeViewModel.applyTo(body, scope)

    body {
        app(
            strings = strings,
            timeScreenStrings = TimeScreenStrings.translations[language],
            navigationScreenStrings = NavigationScreenStrings.translations[language],
            themeScreenStrings = ThemeScreenStrings.translations[language],
            filamentScreenStrings = FilamentScreenStrings.translations[language],
            beerCssScreenStrings = BeerCssScreenStrings.translations[language],
            navigationViewModel = navigationViewModel,
            themeViewModel = themeViewModel,
            languageViewModel = languageViewModel,
            // xemantic-ui-i18n: the translations of each module, in the language picked
            navigationStrings = NavigationStrings.translations[language],
            themeStrings = ThemeStrings.translations[language],
            scope = scope
        )
    }
}
