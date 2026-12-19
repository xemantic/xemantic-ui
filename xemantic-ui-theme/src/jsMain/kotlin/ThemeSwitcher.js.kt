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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.aria.role
import com.xemantic.kotlin.js.dom.element.minusAssign
import com.xemantic.kotlin.js.dom.element.plusAssign
import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.html.a
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.li
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.ui.icon.icon
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.storage.browserLocalStorage
import kotlinx.browser.window
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLLIElement

/** The name of the [Material Symbols](https://fonts.google.com/icons) icon standing for this theme. */
public val Theme.icon: String get() = when (this) {
    LIGHT -> "light_mode"
    DARK -> "dark_mode"
}

/**
 * The theme the browser prefers, which is the one of the system usually: [Theme.LIGHT] unless it asks for the dark one.
 */
public val Theme.Companion.preferred: Theme
    get() = if (window.matchMedia("(prefers-color-scheme: dark)").matches) DARK else LIGHT

/**
 * The theme of an application in a browser: the one chosen in this browser before, or else the one it prefers.
 * It follows the storage for as long as the page lives: a theme chosen in another tab showing the application
 * is the theme of this one at once.
 *
 * @param storage where the choice of the user is kept, the local storage by default.
 * @param key the key the name of the chosen theme is kept under.
 */
public fun browserThemeViewModel(
    storage: LocalStorage = browserLocalStorage(),
    key: String = "theme"
): ThemeViewModel = ThemeViewModel(
    preferred = Theme.preferred,
    storage = storage,
    key = key
)

/**
 * Keeps the [element] marked with the class [BeerCSS](https://www.beercss.com/) reads the theme from, `light` or `dark`.
 *
 * @param element the element to mark, the `body` by default, as BeerCSS wants it.
 * @param scope the scope the theme is collected in, the one of the page by default.
 * @return the marking, which stops when cancelled.
 */
public fun ThemeViewModel.applyTo(
    element: HTMLElement,
    scope: CoroutineScope
) {
    // the settings of BeerCSS are what reads the class
    themeStyles()
    theme.onEach { theme ->
        element -= theme.opposite.name.lowercase()
        element += theme.name.lowercase()
    }.launchIn(scope)
}

/**
 * Adds a button switching between the light and the dark theme. It shows the icon of the theme it switches to:
 *
 * ```kotlin
 * val theme = browserThemeViewModel()
 * theme.applyTo() // the body
 * document.body!! + {
 *     themeSwitcher(theme)
 * }
 * ```
 *
 * The modules of BeerCSS it is made of are imported by this module from the `beercss` npm package,
 * for the bundler of the application to take into its style sheet, see [themeStyles].
 * The icons it needs are `light_mode` and `dark_mode`.
 *
 * @param viewModel the theme to switch, and to stay in step with.
 * @param strings what a screen reader calls the button, in English by default,
 *   see [ThemeStrings.translations][com.xemantic.ui.theme.i18n.translations] for the other languages.
 * @param scope the scope the theme is collected in, the one of the page by default.
 * @return the button added.
 */
public fun NodeBuilder<*>.themeSwitcher(
    viewModel: ThemeViewModel,
    strings: ThemeStrings,
    scope: CoroutineScope
): HTMLButtonElement = button("circle transparent") {
    themeStyles()
    // xemantic-ui-icon: hidden from a screen reader, which is told the label of the button
    val symbol = icon(viewModel.theme.value.opposite.icon)
    viewModel.theme.onEach { theme ->
        val target = theme.opposite
        aria.label = strings.switchTo(target)
        symbol.textContent = target.icon
    }.launchIn(scope)
    onClick { viewModel.toggle() }
}

/**
 * Adds an item (`li`) of a BeerCSS list switching between the light and the dark theme,
 * where there is room for words, like in the drawer of the navigation.
 * It shows the icon and the name of the theme it switches to:
 *
 * ```kotlin
 * navigation(
 *     destinations = destinations,
 *     actions = { themeSwitcher(theme) },
 *     drawerActions = { themeSwitcherItem(theme) }
 * )
 * ```
 *
 * It looks like a destination of the drawer, and is a button to a screen reader, and to the keyboard.
 *
 * @param viewModel the theme to switch, and to stay in step with.
 * @param strings what a theme is called, in English by default,
 *   see [ThemeStrings.translations][com.xemantic.ui.theme.i18n.translations] for the other languages.
 * @param scope the scope the theme is collected in, the one of the page by default.
 * @return the item added.
 */
public fun NodeBuilder<*>.themeSwitcherItem(
    viewModel: ThemeViewModel,
    strings: ThemeStrings,
    scope: CoroutineScope
): HTMLLIElement = li("wave round") {
    themeStyles()
    // an only link takes the whole item, as round as its item, like a destination of the drawer.
    // It is no button element, which BeerCSS would give the shape and the color of one
    a("round") {
        role = "button"
        node.tabIndex = 0
        onClick { viewModel.toggle() }
        // hidden from a screen reader, which is told the name of the theme next to it
        val symbol = icon(viewModel.theme.value.opposite.icon)
        val label = span()
        viewModel.theme.onEach { theme ->
            val target = theme.opposite
            symbol.textContent = target.icon
            label.textContent = strings.label(target)
        }.launchIn(scope)
        // a handler of the element, not the keyDowns flow: that one listens as passive, where preventDefault is ignored
        node.onkeydown = { event ->
            if (event.key == "Enter" || event.key == " ") {
                event.preventDefault() // Space scrolls the page
                viewModel.toggle()
            }
        }
    }
}
