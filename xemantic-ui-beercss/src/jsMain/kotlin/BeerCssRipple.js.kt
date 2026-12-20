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

@JsModule("beercss/dist/cdn/helpers/ripple.css")
private external object HelpersRipple

// the script of the ripple: the style sheet alone tints what the pointer is over, and the ripple of a click is drawn by this one
@JsModule("beercss/dist/cdn/helpers/ripple.js")
private external object Ripple {
    fun updateAllRipples()
}

/**
 * Brings the ripple of [BeerCSS](https://www.beercss.com/) into the application: an element of the `ripple` class
 * (or `fast-ripple`, `slow-ripple`) is tinted while the pointer is over it, or the keyboard is at it,
 * and a ripple spreads over it from where it is clicked.
 *
 * The only helper of BeerCSS which is a script next to its style sheet: the tint is of the style sheet,
 * and the ripple is drawn by the script, which has the `body` listen for the clicks of whatever is of the class,
 * also of what is added to the document later.
 * So it is not brought by each component, as the other modules are, see [beerCssSettings], which it is written on,
 * but once by the application, when it starts, with the `body` there:
 *
 * ```kotlin
 * fun main() {
 *     beerCssRipple()
 *     …
 * }
 * ```
 *
 * The web components rippling, like the navigation of `xemantic-ui-navigation`, only mark their elements with the class:
 * without this call they are neither tinted, nor do they ripple.
 * Calling it again does nothing.
 *
 * The ripple is an element added to the one clicked, and clipped by itself, not by that one:
 * it is as round as the element only where BeerCSS has it inherit the corners.
 */
@Suppress("UNUSED_EXPRESSION")
public fun beerCssRipple() {
    beerCssSettings()
    HelpersRipple
    Ripple.updateAllRipples()
}
