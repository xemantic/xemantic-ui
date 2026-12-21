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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.article
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.ui.demo.common.markdown
import com.xemantic.ui.demo.features.beercss.BeerCssScreenStrings

/**
 * xemantic-ui-beercss: what the settings of BeerCSS bring, at work: the colors of the theme, each a card of its class,
 * and the buttons of a module of BeerCSS the demo imports itself, in these colors.
 * All of them change with the theme, as the switcher of the navigation changes the class of the body.
 */
fun NodeBuilder<*>.beerCssScreen(strings: BeerCssScreenStrings) {
    div { markdown(strings.`On the web`) }
    div { markdown(strings.`Colors and elements`) }
    // the grid of BeerCSS, of 12 columns: two cards next to each other in a small window, four otherwise
    div("grid") {
        // the classes of settings/theme, each a color, and the color of what stands on it: named as they are, in no language
        listOf(
            "primary", "secondary", "tertiary", "error",
            "primary-container", "secondary-container", "tertiary-container", "error-container"
        ).forEach { color ->
            article("$color s6 m3") { +color }
        }
    }
    // elements/button: filled with the primary color, outlined, and filled with a container color, named after their classes as well.
    // They do nothing: what is shown is what they look like, in each theme.
    // The row of BeerCSS, of elements/navigation: next to each other, with a space between, and below the grid
    div("row") {
        button("ripple") { +"button" }
        button("border ripple") { +"border" }
        button("fill ripple") { +"fill" }
    }
}
