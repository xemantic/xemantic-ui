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
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.demo.common.markdown
import com.xemantic.ui.demo.common.unlessStill
import com.xemantic.ui.demo.features.filament.FeatureScene
import com.xemantic.ui.demo.features.filament.FilamentScreenStrings
import com.xemantic.ui.demo.features.filament.locomotiveScene
import com.xemantic.ui.demo.title
import com.xemantic.ui.filament.filamentView
import kotlinx.coroutines.CoroutineScope

/**
 * xemantic-ui-filament: an illustration of each feature, and a locomotive, each a scene of common code under a sky of its own.
 *
 * @param demoStrings what the features are called.
 * @param scope what the scenes are rendered in, cancelled when the screen is replaced.
 */
fun NodeBuilder<*>.filamentScreen(
    strings: FilamentScreenStrings,
    demoStrings: DemoStrings,
    scope: CoroutineScope
) {
    div { markdown(strings.`On the web`) }
    // the grid of BeerCSS, of 12 columns: all of them of a small window, half of them otherwise
    div("grid") {
        Destination.Feature.entries.forEach { feature ->
            article("round s12 m6 l6") {
                // told by the title below, so nothing to a screen reader
                filamentView(scope) { engine, scene ->
                    FeatureScene(feature, engine, scene).unlessStill()
                }
                h6 { +feature.title(demoStrings) }
            }
        }
        // as long as it is, it takes all the columns
        article("round s12") {
            filamentView(scope) { engine, scene -> locomotiveScene(engine, scene).unlessStill() }
            h6 { +demoStrings.Locomotive }
        }
    }
}
