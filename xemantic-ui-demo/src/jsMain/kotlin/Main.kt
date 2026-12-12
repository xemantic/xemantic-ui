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
import com.xemantic.kotlin.js.dom.html.article
import com.xemantic.kotlin.js.dom.html.code
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h3
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.main
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.html.table
import com.xemantic.kotlin.js.dom.html.tbody
import com.xemantic.kotlin.js.dom.html.td
import com.xemantic.kotlin.js.dom.html.th
import com.xemantic.kotlin.js.dom.html.thead
import com.xemantic.kotlin.js.dom.html.tr
import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.ui.navigation.Destination
import com.xemantic.ui.navigation.navigation
import com.xemantic.ui.router.Router
import com.xemantic.ui.time.time
import com.xemantic.ui.time.toLocalDateTime
import com.xemantic.ui.time.toLocalTime
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLTableElement
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * A page of the demo: where the navigation leads to, and what is shown there.
 */
private class Page(
    val destination: Destination,
    val content: NodeBuilder<HTMLElement>.() -> Unit
)

/**
 * The pages share a single document: the router moves between them without reloading it.
 */
private val pages = listOf(
    Page(Destination("Time", "/", "schedule")) { timePage() },
    Page(Destination("Navigation", "/navigation", "explore")) { navigationPage() },
    Page(Destination("Build", "/build", "build")) { buildPage() }
)

fun main() {

    val body = document.body!!

    // BeerCSS is light, unless told to be dark
    if (window.matchMedia("(prefers-color-scheme: dark)").matches) {
        body.classList.add("dark")
    }

    lateinit var main: HTMLElement

    // xemantic-ui-navigation: the rail, or the menu button and the drawer, next to the main element
    val navigation = NodeBuilder(body).run {
        navigation(
            destinations = pages.map { it.destination }
        ) {
            h6 { +"xemantic-ui" }
        }.also {
            main = main("responsive")
        }
    }

    fun show(location: String) {
        // the location without the query and the fragment, which no page of the demo depends on
        val path = location.substringBefore('#').substringBefore('?')
        val page = pages.find { it.destination.href == path }
        val title = page?.destination?.label ?: "Not found"
        navigation.current = location
        document.title = "$title — xemantic-ui demo"
        main {
            h3 { +title }
            if (page != null) {
                page.content(this)
            } else {
                p {
                    +"There is nothing at "
                    code { +path }
                    +"."
                }
            }
        }
    }

    // xemantic-ui-router: the links of the navigation, and the history, change the location without a reload
    val router = Router { location -> show(location) }
    show(router.location)

}

/**
 * A table scrolling on its own when wider than a small screen, instead of the whole page.
 */
private fun NodeBuilder<HTMLElement>.scrollable(
    rows: NodeBuilder<HTMLTableElement>.() -> Unit
) {
    div("scroll") {
        table("stripes") { rows(this) }
    }
}

/**
 * xemantic-ui-time: the same instants, told in each of the ways the module offers.
 */
private fun NodeBuilder<HTMLElement>.timePage() {
    val now = Clock.System.now()
    p {
        +"Each cell is a "
        code { +"<time>" }
        +" element added by "
        code { +"time(instant)" }
        +", telling the instant in the time zone of this browser. "
        +"Hover over one to see the instant itself, in UTC, which is also its "
        code { +"datetime" }
        +" attribute."
    }
    scrollable {
        thead {
            tr {
                th { +"Instant" }
                th { code { +"toLocalDay()" } }
                th { code { +"toLocalTime()" } }
                th { code { +"toLocalDateTime()" } }
            }
        }
        tbody {
            listOf(
                "now" to now,
                "3 hours ago" to now - 3.hours,
                "yesterday" to now - 1.days,
                "last week" to now - 7.days,
                "the first Kotlin release" to Instant.parse("2016-02-15T12:00:00Z")
            ).forEach { (label, instant) ->
                tr {
                    td { +label }
                    td { time(instant) }
                    td { time(instant, text = instant.toLocalTime()) }
                    td { time(instant, text = instant.toLocalDateTime()) }
                }
            }
        }
    }
}

/**
 * xemantic-ui-navigation: what to look at, as the navigation itself is around the page.
 */
private fun NodeBuilder<HTMLElement>.navigationPage() {
    p {
        +"The navigation of this demo is added by a single call of "
        code { +"navigation(destinations)" }
        +". Change the width of the window to see both of its forms:"
    }
    article("border") {
        h6 { +"Medium and large screens" }
        p { +"A navigation rail on the left, the active destination marked on it." }
    }
    article("border") {
        h6 { +"Small screens, up to 600 pixels" }
        p {
            +"A top app bar with a menu button, opening a navigation drawer. "
            +"The drawer closes when a destination is chosen, with the button taking the place of the menu button, "
            +"with a click next to it, or with the Escape key."
        }
    }
    p {
        +"The pages of this demo share a single document. A "
        code { +"Router" }
        +" follows the links of the navigation, and the back and forward buttons of the browser, "
        +"without reloading it, and tells the new location, which is where the active destination is moved to, by setting "
        code { +"navigation.current" }
        +". Each location can still be loaded directly: try reloading this page."
    }
}

/**
 * xemantic-ui-gradle-plugin: nothing to call here, it did its part before the demo started.
 */
private fun NodeBuilder<HTMLElement>.buildPage() {
    p {
        +"Nothing on this page is loaded from a third party. "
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
                th { +"Served from the origin of the demo" }
                th { +"Holding only" }
            }
        }
        tbody {
            tr {
                td { code { +"generateBeerCss" } }
                td { code { +"css/beercss.css" } }
                td { +"the BeerCSS modules the demo uses" }
            }
            tr {
                td { code { +"generateMaterialSymbols" } }
                td { code { +"fonts/material-symbols-outlined.woff2" } }
                td { +"the five icons of the navigation" }
            }
        }
    }
}
