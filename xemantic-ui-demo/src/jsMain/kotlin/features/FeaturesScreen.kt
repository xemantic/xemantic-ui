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
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.Screen
import com.xemantic.ui.demo.common.linkCard
import com.xemantic.ui.demo.description
import com.xemantic.ui.demo.title

/**
 * The list of the features, each leading to its screen.
 */
fun NodeBuilder<*>.featuresScreen(strings: DemoStrings) {
    Screen.Feature.entries.forEach { feature ->
        linkCard(feature.title(strings), feature.path, feature.description(strings))
    }
}
