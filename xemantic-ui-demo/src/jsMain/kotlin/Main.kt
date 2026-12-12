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
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h3
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.main
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.ui.navigation.navigation
import com.xemantic.ui.router.Router
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement

/**
 * What a screen shows on the web. The screens share a single page: the router moves between them without reloading it.
 */
private val Screen.content: NodeBuilder<*>.() -> Unit
    get() = when (this) {
        Screen.TIME -> timeScreen
        Screen.NAVIGATION -> navigationScreen
        Screen.BUILD -> buildScreen
    }

/**
 * Tells webpack what the script depends on, like a style sheet to bundle.
 */
private external fun require(module: String): dynamic

fun main() {

    // all the style sheets of the demo, bundled and minified by webpack
    require("./css/demo.css")

    val body = document.body!!

    // BeerCSS is light, unless told to be dark
    if (window.matchMedia("(prefers-color-scheme: dark)").matches) {
        body.classList.add("dark")
    }

    lateinit var main: HTMLElement

    // xemantic-ui-navigation: the rail, or the menu button and the drawer, next to the main element
    val navigation = NodeBuilder(body).run {
        navigation(
            destinations = Screen.destinations
        ) {
            h6 { +"xemantic-ui" }
        }.also {
            main = main("responsive")
        }
    }

    fun show(location: String) {
        val screen = Screen.at(location)
        val title = screen.title
        navigation.current = location
        document.title = "$title — xemantic-ui demo"
        // each screen is a BeerCSS page of its own, replacing the one before, and fading in
        main {
            div("page active") {
                h3 { +title }
                if (screen != null) {
                    screen.content(this)
                } else {
                    p {
                        +"There is nothing at "
                        code { +location.substringBefore('#').substringBefore('?') }
                        +"."
                    }
                }
            }
        }
    }

    // xemantic-ui-router: the links of the navigation, and the history, change the location without a reload
    val router = Router { location -> show(location) }
    show(router.location)

}
