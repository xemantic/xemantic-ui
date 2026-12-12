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

package com.xemantic.ui.router

import org.w3c.dom.Element
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.Window
import org.w3c.dom.events.Event
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.url.URL

/**
 * Keeps a single page application where it is, while its location changes:
 * the links of the page are followed, and the history is walked, without reloading the page.
 * Each time the location changes, [onLocation] is told the new one, to show what is there:
 *
 * ```kotlin
 * val router = Router { location ->
 *     show(location)
 * }
 * show(router.location) // where the page was loaded at
 * ```
 *
 * The location changes when:
 *
 * - a link of the page is clicked, unless it leads out of the application,
 *   or is not meant to replace the page, see below,
 * - the user goes back or forward in the history,
 * - the application calls [navigateTo].
 *
 * A link is left to the browser when it leads to another origin, when it has a `target` other than `_self`,
 * or the `download` attribute, when it is clicked with another button than the main one, or with a modifier key
 * (opening a new tab), when a listener of the application has prevented the click already,
 * and when it leads to a fragment of the very location, which the browser scrolls to without reloading anyway.
 *
 * As each location can be loaded directly, e.g. when the page is reloaded,
 * the server has to serve the page of the application at any of them.
 *
 * @param window the window of the application.
 * @param onLocation told the [location] each time it changes.
 */
public class Router(
    private val window: Window = kotlinx.browser.window,
    private val onLocation: (location: String) -> Unit
) : AutoCloseable {

    /**
     * Where the application is: the path, the query and the fragment of its URL,
     * like `/settings/profile?tab=keys#ssh`.
     */
    public val location: String get() = window.location.run { pathname + search + hash }

    private var told = location

    // the very same functions have to be removed when the router is closed
    private val clickListener: (Event) -> Unit = ::onClick
    private val historyListener: (Event) -> Unit = { tell() }

    init {
        // on the document, so that the listeners of the application are the first to prevent a click
        window.document.addEventListener("click", clickListener)
        window.addEventListener("popstate", historyListener)
        // a fragment of the same location, the browser goes to on its own
        window.addEventListener("hashchange", historyListener)
    }

    /**
     * Moves the application to the [location], without reloading the page.
     *
     * @param location where to go, like `/settings/`, also relative to where the application is.
     * @param replace whether the [location] takes the place of the current one in the history,
     *   instead of following it, so that going back skips the current one.
     */
    public fun navigateTo(
        location: String,
        replace: Boolean = false
    ) {
        if (replace) {
            window.history.replaceState(null, "", location)
        } else if (window.resolve(location) != window.location.href) {
            // going where the application already is adds nothing to go back to
            window.history.pushState(null, "", location)
        }
        tell()
    }

    /**
     * Stops following the links and the history: from now on the browser does, reloading the page.
     */
    override fun close() {
        window.document.removeEventListener("click", clickListener)
        window.removeEventListener("popstate", historyListener)
        window.removeEventListener("hashchange", historyListener)
    }

    private fun tell() {
        val location = location
        if (location != told) {
            told = location
            onLocation(location)
        }
    }

    private fun onClick(event: Event) {
        val click = event.unsafeCast<MouseEvent>()
        if (click.defaultPrevented || click.button != 0.toShort()) return
        if (click.metaKey || click.ctrlKey || click.shiftKey || click.altKey) return
        val link = event.target.unsafeCast<Element?>()?.closest("a[href]") ?: return
        // not the link of an SVG, whose href is not a URL
        if (link.namespaceURI != "http://www.w3.org/1999/xhtml") return
        link as HTMLAnchorElement
        if (link.target.isNotEmpty() && link.target != "_self") return
        if (link.hasAttribute("download")) return
        val current = window.location
        if (link.origin != current.origin) return
        val samePage = link.pathname == current.pathname && link.search == current.search
        if (samePage && link.hash.isNotEmpty()) return
        event.preventDefault()
        navigateTo(link.pathname + link.search + link.hash)
    }

}

/**
 * The URL a [location], possibly relative, stands for in this window.
 */
private fun Window.resolve(
    location: String
): String = URL(location, base = this.location.href).href
