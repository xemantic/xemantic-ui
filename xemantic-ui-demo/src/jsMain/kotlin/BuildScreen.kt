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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.code
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.html.tbody
import com.xemantic.kotlin.js.dom.html.td
import com.xemantic.kotlin.js.dom.html.th
import com.xemantic.kotlin.js.dom.html.thead
import com.xemantic.kotlin.js.dom.html.tr

internal val buildScreen: NodeBuilder<*>.() -> Unit = {
    p {
        +"Nothing here is loaded from a third party. "
        +"The style sheet and the icons were prepared at build time, by the tasks of the "
        code { +"com.xemantic.ui" }
        +" gradle plugin, set up in the "
        code { +"build.gradle.kts" }
        +" of the demo:"
    }
    scrollable {
        thead {
            tr {
                th { +"Task" }
                th { +"Prepares" }
                th { +"Holding only" }
            }
        }
        tbody {
            tr {
                td { code { +"generateBeerCssImports" } }
                td { +"the imports of BeerCSS, from its npm package" }
                td { +"the modules the demo lists, and the ones its components are made of" }
            }
            tr {
                td { code { +"generateMaterialSymbols" } }
                td { +"the font of the icons" }
                td { +"the five icons of the navigation" }
            }
        }
    }
    p {
        +"Webpack bundles them with the styles of the demo itself, and minifies them, into the single "
        code { +"main.css" }
        +" served from the origin of the demo."
    }
}
