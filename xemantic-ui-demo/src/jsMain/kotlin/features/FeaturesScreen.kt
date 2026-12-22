/*
 * His Master's Voice - observing what AI tools put on the wire.
 * Copyright 2026-2026 Kazimierz Pogoda / Xemantic
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.xemantic.ui.demo.features

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.demo.description
import com.xemantic.ui.demo.title
import com.xemantic.ui.navigation.NavigationViewModel

/**
 * The features, a card each, leading to its screen: one below another in a small window,
 * and two next to each other in a wider one.
 *
 * @param navigationViewModel xemantic-ui-navigation: what a card moves the user to its feature with.
 */
fun NodeBuilder<*>.featuresScreen(
    strings: DemoStrings,
    navigationViewModel: NavigationViewModel<Destination>
) {
    // the grid of BeerCSS, of 12 columns
    div("grid") {
        Destination.Feature.entries.forEach { feature ->
            featureCard(
                title = feature.title(strings),
                description = feature.description(strings),
                // src/brand/feature_….svg
                illustration = feature.name.lowercase(),
                feature = feature,
                navigationViewModel = navigationViewModel,
                // all the columns of a small window, half of them otherwise
                klass = "s12 m6 l4"
            )
        }
    }
}
