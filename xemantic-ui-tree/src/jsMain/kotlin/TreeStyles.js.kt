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

package com.xemantic.ui.tree

import com.xemantic.ui.beercss.BeerCss
import com.xemantic.ui.beercss.Expansion
import com.xemantic.ui.beercss.Navigation
import com.xemantic.ui.beercss.beerCss

// what a tree needs on top of BeerCSS: a resource of this module, next to the script in its own tests,
// and collected for the bundler of an application by the collectComponentStyles task of the com.xemantic.ui gradle plugin
@JsModule("./xemantic-ui/xemantic-ui-tree.css")
private external object TreeStyleSheet

/**
 * Brings the style sheets a tree is made of into the style sheet of the application:
 * the settings of [BeerCSS](https://www.beercss.com/), and the modules of it named here, from the `beercss` npm package,
 * and the style sheet of the tree itself, a resource of this module.
 *
 * It is called by what adds a tree: an import is generated only for what is referred to, see [BeerCss].
 */
@Suppress("UNUSED_EXPRESSION")
internal fun treeStyles() {
    beerCss(
        BeerCss.Elements.Expansion,
        // where the row is, the label of a node
        BeerCss.Elements.Navigation
    )
    TreeStyleSheet
}
