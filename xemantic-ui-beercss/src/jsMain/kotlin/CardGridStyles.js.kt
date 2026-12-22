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

package com.xemantic.ui.beercss

// what a grid of cards needs on top of BeerCSS: a resource of this module, next to the script in its own tests,
// and collected for the bundler of an application by the collectComponentStyles task of the com.xemantic.ui gradle plugin
@JsModule("./xemantic-ui/xemantic-ui-card-grid.css")
private external object CardGridStyleSheet

/**
 * Brings the `x-ui-card-grid` class into the application, with the grid and the card of [BeerCSS](https://www.beercss.com/)
 * it goes with: a `grid` of this class has its cards as far from each other as
 * [Material 3](https://m3.material.io/components/cards/specs) wants it, 8dp, where the narrowest gap of BeerCSS is twice as wide.
 *
 * ```kotlin
 * cardGridStyles()
 * div("grid x-ui-card-grid") {
 *     article("s12 m6") { … }
 *     article("s12 m6") { … }
 * }
 * ```
 *
 * There is no class for the card: an `article` of BeerCSS has the round corners, 12dp, and the padding, 16dp, of Material 3,
 * as long as it is not given a class changing them, like `round`.
 */
@Suppress("UNUSED_EXPRESSION")
public fun cardGridStyles() {
    beerCss(
        BeerCss.Elements.Card,
        BeerCss.Elements.Grid
    )
    CardGridStyleSheet
}
