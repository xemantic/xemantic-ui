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

package com.xemantic.ui.demo.home

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.a
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.REPOSITORY
import com.xemantic.ui.demo.common.unlessStill
import com.xemantic.ui.demo.features.filament.HomeScene
import com.xemantic.ui.filament.filamentView
import com.xemantic.ui.icon.icon
import kotlinx.coroutines.CoroutineScope

/**
 * Where the demo starts: the things all the features are illustrated with, what the demo is, and the way to its repository.
 *
 * @param scope what the scene is rendered in, cancelled when the screen is replaced.
 */
fun NodeBuilder<*>.homeScreen(strings: DemoStrings, scope: CoroutineScope) {
    // xemantic-ui-filament: a mere decoration, so nothing to a screen reader
    filamentView(scope, klass = "x-app-home-scene") { engine, scene -> HomeScene(engine, scene).unlessStill() }
    p { +strings.`Introduction on the web` }
    // the call to action: the biggest button of BeerCSS, a plain link, so where it opens is up to the visitor
    a("button extra ripple", href = REPOSITORY) {
        icon("open_in_new")
        span { +strings.`Open on GitHub` }
    }
}
