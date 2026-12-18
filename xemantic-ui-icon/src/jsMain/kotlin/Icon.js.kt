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

package com.xemantic.ui.icon

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.hidden
import com.xemantic.kotlin.js.dom.aria.role
import com.xemantic.kotlin.js.dom.html.i
import com.xemantic.kotlin.js.dom.html.labelled
import org.w3c.dom.HTMLElement

/**
 * Adds an icon of the [Material Symbols](https://fonts.google.com/icons) font, as [BeerCSS](https://www.beercss.com/)
 * wants it: an `i` element holding the name of the icon, which the font draws as the icon.
 *
 * ```kotlin
 * button {
 *     icon("settings") // next to its meaning, told by the text
 *     +"Settings"
 * }
 * icon("warning", label = "Warning") // the only thing telling it
 * ```
 *
 * The name is a text a screen reader would read out, like "dark underscore mode":
 *
 * - an icon without a [label] is hidden from it (`aria-hidden`), as what stands next to it tells the same,
 *   or the element it is in has a label of its own, like a button of only an icon,
 * - an icon with a [label] is an image (`role="img"`) called by the label, for where nothing else tells what it means.
 *
 * The modules of BeerCSS it is made of, the settings and `elements/icon`, are imported by this module
 * from the `beercss` npm package, for the bundler of the application to take into its style sheet, see [iconStyles].
 * The font has to hold the icon, see the `GenerateMaterialSymbols` task of that plugin.
 *
 * @param name the name of the icon, like `dark_mode`. Another icon is shown by changing the text of the element.
 * @param label what the icon means, told to a screen reader, or `null` for an icon which is only a decoration.
 * @param klass the classes of the element, like the `fill` or `large` of BeerCSS.
 * @return the element added.
 */
public fun NodeBuilder<*>.icon(
    name: String,
    label: String? = null,
    klass: String? = null
): HTMLElement = i(klass) {
    iconStyles()
    if (label == null) {
        aria.hidden = true
    } else {
        role = "img"
        labelled(label)
    }
    +name
}
