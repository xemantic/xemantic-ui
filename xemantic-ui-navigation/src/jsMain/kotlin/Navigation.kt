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

package com.xemantic.ui.navigation

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.element.set
import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.html.a
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.dialog
import com.xemantic.kotlin.js.dom.html.header
import com.xemantic.kotlin.js.dom.html.i
import com.xemantic.kotlin.js.dom.html.li
import com.xemantic.kotlin.js.dom.html.nav
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.kotlin.js.dom.html.ul
import kotlinx.browser.window
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLDialogElement
import org.w3c.dom.HTMLElement

/**
 * A place of the application the [navigation] leads to.
 *
 * @param label what the destination is called.
 * @param href where it is, like `/settings/`, or `#settings` within a single page.
 * @param icon the name of its [Material Symbols](https://fonts.google.com/icons) icon, like `settings`.
 */
public class Destination(
    public val label: String,
    public val href: String,
    public val icon: String
)

/**
 * The navigation added by the [navigation] function.
 */
public class Navigation internal constructor(
    /** The navigation rail of medium and large screens. */
    public val rail: HTMLElement,
    /** The top app bar of small screens, holding the menu button. */
    public val bar: HTMLElement,
    /** The navigation drawer the menu button opens. */
    public val drawer: HTMLDialogElement,
    private val railLinks: List<HTMLAnchorElement>,
    private val drawerLinks: List<HTMLAnchorElement>,
    current: String?
) {

    /**
     * Where the user is, marking the destination being there, or the one it is nested below,
     * as the active one. To be set whenever a single page application moves somewhere else.
     */
    public var current: String? = current
        set(value) {
            field = value
            mark()
        }

    init {
        mark()
    }

    private fun mark() {
        railLinks.forEach { it.mark() }
        drawerLinks.forEach {
            // BeerCSS has no active list item, only an active link, whose icon it fills:
            // the link is given the color of an active destination by a helper class
            it.classList.toggle("secondary-container", it.mark())
        }
    }

    private fun HTMLAnchorElement.mark(): Boolean {
        val state = ariaCurrent(href = getAttribute("href")!!, current)
        classList.toggle("active", state != null)
        this["aria-current"] = state
        return state != null
    }

}

/**
 * Adds the navigation of an application, made of [BeerCSS](https://www.beercss.com/) elements:
 *
 * - on medium and large screens a navigation rail (`nav.left`),
 * - on small screens a top app bar (`header.fixed`) with a menu button,
 *   opening a navigation drawer (`dialog.left`) through the Popover API.
 *
 * They are the elements of the BeerCSS main layout,
 * so they have to be added to the parent of the `main` element, the `body` usually:
 *
 * ```kotlin
 * document.body!! + {
 *     navigation(
 *         destinations = listOf(
 *             Destination("Home", "/", "home"),
 *             Destination("Settings", "/settings/", "settings")
 *         )
 *     ) {
 *         h6 { +"My application" }
 *     }
 *     main("responsive") {
 *         // ...
 *     }
 * }
 * ```
 *
 * The BeerCSS modules it needs, next to the `settings`:
 * `helpers/form`, `helpers/responsive`, `helpers/wave`, `elements/bar`, `elements/button`, `elements/dialog`,
 * `elements/icon`, `elements/list`, `elements/mainLayout`, `elements/navigation` and `elements/overlay`,
 * and the icons: `menu`, `menu_open`, and the ones of the [destinations].
 *
 * @param destinations where the navigation leads to.
 * @param current where the user is, see [Navigation.current], the path of the page by default.
 *   Its query and fragment are ignored for a destination having none.
 * @param label what the navigation is called by a screen reader.
 * @param id the `id` of the navigation drawer, the menu button refers to.
 * @param brand what the application shows itself with, like its name or its logo.
 *   It is called twice, as it is added next to the menu button, and next to the button closing the drawer.
 * @return the elements added.
 */
public fun NodeBuilder<*>.navigation(
    destinations: List<Destination>,
    current: String? = window.location.pathname,
    label: String = "Main navigation",
    id: String = "navigation-drawer",
    brand: NodeBuilder<HTMLElement>.() -> Unit = {}
): Navigation {

    val railLinks = mutableListOf<HTMLAnchorElement>()
    val drawerLinks = mutableListOf<HTMLAnchorElement>()

    val rail = nav("left m l") {
        aria.label = label
        destinations.forEach { destination ->
            railLinks += a(href = destination.href) {
                i { +destination.icon }
                span { +destination.label }
            }
        }
    }

    val bar = header("fixed s") {
        nav {
            button("circle transparent") {
                node["popovertarget"] = id
                aria.label = "Menu"
                i { +"menu" }
            }
            brand(this)
        }
    }

    val drawer = dialog("left", id = id) {
        node["popover"] = ""
        aria.label = label
        // fixed, it takes the place of the top app bar it covers, so that the button closing the drawer
        // shows up exactly where the menu button is, and a second click of the same spot closes it again
        header("fixed") {
            nav {
                button("circle transparent") {
                    node["popovertarget"] = id
                    node["popovertargetaction"] = "hide"
                    aria.label = "Close menu"
                    i { +"menu_open" }
                }
                brand(this)
            }
        }
        ul("list") {
            destinations.forEach { destination ->
                li("wave round") {
                    // as round as its item, which a link does not inherit the shape of
                    drawerLinks += a("round", href = destination.href) {
                        i { +destination.icon }
                        span { +destination.label }
                    }
                }
            }
        }
        // a destination within the same page does not load a page without the drawer
        onClick { event ->
            if (drawerLinks.any { it.contains(event.target.unsafeCast<org.w3c.dom.Node?>()) }) {
                node.asDynamic().hidePopover()
            }
        }
    }

    return Navigation(rail, bar, drawer, railLinks, drawerLinks, current)
}

/**
 * The `aria-current` value of the destination at [href], the user being at [current]:
 * `page` when being there, `true` when being below it, like at `/settings/profile` for `/settings/`,
 * which makes it the active destination just the same, and `null` anywhere else.
 * The root (`/`) is never nested below, as everything is.
 * The query and the fragment of [current] count only when the [href] has any:
 * the user is at `/settings/` also with `/settings/?tab=keys#ssh`.
 */
internal fun ariaCurrent(
    href: String,
    current: String?
): String? {
    if (current == null) return null
    val place = if (href.none { it == '?' || it == '#' }) {
        current.substringBefore('#').substringBefore('?')
    } else {
        current
    }
    return when {
        place == href -> "page"
        href.trimEnd('/').isNotEmpty() && place.startsWith(
            if (href.endsWith("/")) href else "$href/"
        ) -> "true"
        else -> null
    }
}
