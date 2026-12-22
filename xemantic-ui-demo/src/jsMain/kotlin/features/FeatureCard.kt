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
import com.xemantic.kotlin.js.dom.aria.role
import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.event.onKeyDown
import com.xemantic.kotlin.js.dom.html.article
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.navigation.NavigationViewModel

/**
 * A card leading to the screen of a feature, wherever it is clicked, as in the Compose variant:
 * a drawing of the feature at its top, and below it what the feature is called, and what it is.
 *
 * The card itself is what leads there, a link to the keyboard and to a screen reader, with no address of its own:
 * the [navigationViewModel] is told the [feature], and the router of the application puts where it is on the history.
 *
 * @param illustration the drawing, named as the `x-app-illustration-…` class of `css/app.css` is, which has it as a mask.
 * @param feature where the screen is.
 * @param navigationViewModel xemantic-ui-navigation: what moves the user to the [feature], when the card is clicked.
 * The `ripple` of BeerCSS, brought by `main`, tells the card the pointer is over, or the keyboard is at, and that it was clicked.
 *
 * @param klass the classes added to the ones of the card, like the columns it takes of a grid.
 */
fun NodeBuilder<*>.featureCard(
    title: String,
    description: String,
    illustration: String,
    feature: Destination.Feature,
    navigationViewModel: NavigationViewModel<Destination>,
    klass: String
) {
    article("x-app-feature-card fast-ripple no-padding round $klass") {
        role = "link"
        node.tabIndex = 0
        onClick { navigationViewModel.navigate(feature) }
        // a link is followed with Enter
        onKeyDown {
            if (it.key == "Enter") navigationViewModel.navigate(feature)
        }
        // drawn by css/app.css, with no content: told by the title below, and nothing to a screen reader
        div("x-app-illustration x-app-illustration-$illustration round") {}
        div("large-padding") {
            h6 { +title }
            p { +description }
        }
    }
}
