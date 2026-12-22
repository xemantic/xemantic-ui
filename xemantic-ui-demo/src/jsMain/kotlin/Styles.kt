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

import com.xemantic.ui.beercss.BeerCss
import com.xemantic.ui.beercss.Button
import com.xemantic.ui.beercss.Card
import com.xemantic.ui.beercss.Chip
import com.xemantic.ui.beercss.Direction
import com.xemantic.ui.beercss.Grid
import com.xemantic.ui.beercss.Navigation
import com.xemantic.ui.beercss.Padding
import com.xemantic.ui.beercss.Page
import com.xemantic.ui.beercss.Selection
import com.xemantic.ui.beercss.Table
import com.xemantic.ui.beercss.Typography
import com.xemantic.ui.beercss.beerCss

// the styles of the demo itself
@JsModule("./css/app.css")
private external object AppStyleSheet

/**
 * Brings all the style sheets of the demo into the one webpack bundles and minifies, next to the script:
 * each is an import of the script, as the ones of the components are, generated only for what is referred to.
 *
 * An import of an ES module, as the script is compiled to these, where there is no `require`.
 * Webpack has them in the order they are imported in: the `beercss-order` plugin, set up by the gradle plugin,
 * puts the modules of BeerCSS first, in the order BeerCSS has them, then the style sheets of the components,
 * so the styles of the demo come last, and win.
 */
@Suppress("UNUSED_EXPRESSION")
fun styles() {
    // xemantic-ui-beercss: the modules of BeerCSS the demo uses itself, with the settings they are written on:
    // the ones its components are made of are named by the components
    beerCss(
        BeerCss.Helpers.Direction,
        BeerCss.Helpers.Padding,
        BeerCss.Elements.Button,
        BeerCss.Elements.Card,
        BeerCss.Elements.Chip,
        BeerCss.Elements.Grid,
        BeerCss.Elements.Navigation,
        BeerCss.Elements.Page,
        BeerCss.Elements.Selection,
        BeerCss.Elements.Table,
        BeerCss.Elements.Typography
    )
    AppStyleSheet
}
