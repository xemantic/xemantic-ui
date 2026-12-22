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
import com.xemantic.kotlin.js.dom.aria.expanded
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.element.set
import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.event.onKeyDown
import com.xemantic.kotlin.js.dom.html.a
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.dialog
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.header
import com.xemantic.kotlin.js.dom.html.li
import com.xemantic.kotlin.js.dom.html.nav
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.kotlin.js.dom.html.ul
import com.xemantic.kotlin.js.event.listen
import com.xemantic.ui.icon.icon
import com.xemantic.ui.navigation.i18n.enNavigationStrings
import com.xemantic.ui.router.Router
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.storage.browserLocalStorage
import kotlinx.browser.window
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLUListElement
import org.w3c.dom.Window
import org.w3c.dom.asList
import org.w3c.dom.events.Event

/**
 * The navigation of an application in a browser, the user being where the page was loaded at:
 * what the [routes] find at its path, query and fragment.
 * A single page application moves the user from there, see [NavigationViewModel.navigate].
 * Its rail is as expanded as chosen in this browser before.
 *
 * @param routes where the destinations are on the web.
 * @param storage where the choice of the user is kept, the local storage by default.
 * @param category the destination of the item a destination belongs to, each being a category of its own by default,
 *   see [NavigationViewModel].
 */
public fun <D : Any> browserNavigationViewModel(
    routes: Routes<D>,
    storage: LocalStorage = browserLocalStorage(),
    category: (destination: D) -> D = { it }
): NavigationViewModel<D> = NavigationViewModel(
    initialDestination = routes.destination(window.location.run { pathname + search + hash }),
    storage = storage,
    category = category
)

/**
 * Keeps this view model, and the history of the browser, in step, for an application of a single page:
 *
 * - a link followed, and the history walked, move the view model to what the [routes] find there, without reloading the page,
 * - the view model moved by the application, see [NavigationViewModel.navigate], is a new entry of the history,
 *   to go back from, and its location, according to the [routes], is what the address bar shows.
 *
 * ```kotlin
 * val viewModel = browserNavigationViewModel(routes)
 * viewModel.router(routes, scope)
 * ```
 *
 * The view model starts where the page is, whatever destination it was made with.
 * A location stays as the user got there, with its query and fragment, as long as the view model is at what the [routes] find at it:
 * only moving to another destination changes the address.
 *
 * @param routes where the destinations are on the web.
 * @param scope the scope the view model is followed in: once it is cancelled the router is closed,
 *   and the browser follows the links again, reloading the page.
 * @param window the window of the application.
 * @return the router, see [Router] for the links it leaves to the browser.
 */
public fun <D : Any> NavigationViewModel<D>.router(
    routes: Routes<D>,
    scope: CoroutineScope,
    window: Window = kotlinx.browser.window
): Router {
    val router = Router(window) { location -> navigate(routes.destination(location)) }
    // the address the page was loaded at is where the user is
    navigate(routes.destination(router.location))
    scope.launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            destination.collect {
                // a destination the router told of is where it already is, and adds nothing to the history
                if (routes.destination(router.location) != it) router.navigateTo(routes.location(it))
            }
        } finally {
            router.close()
        }
    }
    return router
}

/**
 * Adds the navigation of an application, made of [BeerCSS](https://www.beercss.com/) elements:
 *
 * - on medium and large screens a navigation rail (`nav.left.surface-container`), with a menu button on top,
 *   expanding it (`nav.left.max`), and collapsing it again, see [NavigationViewModel.expanded],
 * - on small screens a menu button, opening a navigation drawer (`dialog.left`) through the Popover API,
 * - on either of them a top app bar (`header.fixed`), which stays at the top while the page scrolls:
 *   it shows the [title] of the destination the user is at, and before it a back arrow where that one is below another,
 *   see [NavigationViewModel.parent], a link there. At the top level of a small screen the menu button is in the place of the arrow.
 *   The bar is of the color of the surface, as the page is, and of the surface container (`surface-container`), as the rail is,
 *   once the page is scrolled below it, as Material 3 has it.
 *
 * They are the elements of the BeerCSS main layout,
 * so they have to be added to the parent of the `main` element, the `body` usually:
 *
 * ```kotlin
 * val viewModel = browserNavigationViewModel(AppRoutes)
 * val items = listOf<NavigationItem<Destination>>(
 *     NavigationItem(Home, "Home", "home"),
 *     NavigationItem(Settings, "Settings", "settings")
 * )
 * document.body!! + {
 *     navigation(viewModel, items, AppRoutes, scope = pageScope()) {
 *         h6 { +"My application" }
 *     }
 *     main("responsive") {
 *         screens(viewModel, scope) { destination, scope ->
 *             // ...
 *         }
 *     }
 * }
 * ```
 *
 * The modules of BeerCSS it is made of are imported by this module from the `beercss` npm package,
 * for the bundler of the application to take into its style sheet, see [navigationStyles].
 * The icons it needs are `menu`, `menu_open`, `arrow_back`, and the ones of the items.
 *
 * The rail, the top app bar and the drawer are of the classes `x-ui-navigation-rail`, `x-ui-navigation-bar` and `x-ui-navigation-drawer`,
 * the names of the test tags of the Compose variant, for a style sheet, or a test, to select them by.
 *
 * The items are links to where the [routes] have their destinations, which the browser follows, or a router does:
 * choosing one does not move the [viewModel], which is told where the user is by what moved them there,
 * see [router] for an application of a single page.
 *
 * @param viewModel where the user is: the item leading there,
 *   or the one it is nested below, is kept marked as the active one.
 *   The rail is kept as expanded as the view model is, which its menu button toggles.
 * @param items what the user chooses from.
 * @param routes where the destinations are on the web, each item being a link there.
 * @param scope the scope the view model is collected in, the navigation not following it anymore once it is cancelled.
 * @param strings what a screen reader calls the navigation and its buttons, in English by default,
 *   see [NavigationStrings.translations][com.xemantic.ui.navigation.i18n.translations] for the other languages.
 * @param id the `id` of the navigation drawer, the menu button refers to.
 * @param railActions what the user can do wherever they are, like switching the theme, at the bottom of the rail, none by default.
 *   A link (`a`) with an icon looks like an item of the rail, and shows the label next to it only if given one:
 *   what tells whether the rail is expanded is [NavigationViewModel.expanded].
 * @param drawerActions what the user can do wherever they are, as the items (`li`) of the list of the drawer,
 *   added after the items, none by default. Choosing one does not close the drawer.
 * @param title what a destination is called on the top app bar, a heading (`h6`):
 *   the label of the item leading there by default, and nothing where no item leads to.
 * @param brand what the application shows itself with, like its name or its logo.
 *   It is called twice, as it is added on top of the drawer,
 *   and next to the menu button of the rail, where only the expanded rail shows it.
 */
public fun <D : Any> NodeBuilder<*>.navigation(
    viewModel: NavigationViewModel<D>,
    items: List<NavigationItem<D>>,
    routes: Routes<D>,
    scope: CoroutineScope,
    strings: NavigationStrings = enNavigationStrings,
    id: String = "navigation-drawer",
    railActions: (NodeBuilder<HTMLElement>.() -> Unit)? = null,
    drawerActions: (NodeBuilder<HTMLUListElement>.() -> Unit)? = null,
    title: (destination: D) -> String = { destination ->
        items.firstOrNull { it.destination == destination }?.label.orEmpty()
    },
    brand: NodeBuilder<*>.() -> Unit = {}
) {

    navigationStyles()

    val railLinks: List<HTMLAnchorElement>
    val drawerLinks = mutableListOf<HTMLAnchorElement>()

    val railMenuButton: HTMLButtonElement
    val railMenuIcon: HTMLElement
    val railBar: HTMLElement

    // a step above the surface of the page, as the top app bar of BeerCSS is, setting the rail apart from the content
    val rail = nav("left m l surface-container x-ui-navigation-rail") {
        aria.label = strings.`Main navigation`
        header {
            railBar = nav("no-space") {
                // lower than BeerCSS has it by the margin: its icon is as far from the top
                // as the one of an item at the bottom of the rail, higher than the button, is from the bottom.
                // The ripple of BeerCSS, brought by the beerCssRipple() of the application, is of each menu button, as of each item
                railMenuButton = button("circle transparent small-margin top-margin ripple") {
                    aria.label = strings.Menu
                    // xemantic-ui-icon: hidden from a screen reader, as each icon here stands next to a label
                    railMenuIcon = icon("menu")
                    onClick { viewModel.toggleExpanded() }
                }
                brand(this)
            }
        }
        railLinks = items.map { item ->
            // the ripple of BeerCSS, brought by the beerCssRipple() of the application,
            // which xemantic-ui-navigation.css keeps within the icon of the collapsed rail
            a("ripple", href = routes.location(item.destination)) {
                followedWithSpace()
                icon(item.icon)
                span { +item.label }
            }
        }
        if (railActions != null) {
            // takes all the space left, pushing the actions to the bottom
            div("max")
            railActions()
        }
    }

    val barNav: HTMLElement
    val barMenuButton: HTMLButtonElement
    val barBack: HTMLAnchorElement
    val barTitle: HTMLElement

    val bar = header("fixed x-ui-navigation-bar") {
        barNav = nav {
            // of a small screen only: on the other ones the menu button and the actions are the ones of the rail
            barMenuButton = button("circle transparent s ripple") {
                node["popovertarget"] = id
                aria.label = strings.Menu
                icon("menu")
            }
            // a link to where the destination of now is below, told by what follows the view model
            barBack = a("button circle transparent ripple x-ui-navigation-back") {
                aria.label = strings.Back
                followedWithSpace()
                icon("arrow_back")
            }
            // takes all the space left
            barTitle = h6("max x-ui-navigation-title")
        }
    }

    dialog("left x-ui-navigation-drawer", id = id) {
        node["popover"] = ""
        aria.label = strings.`Main navigation`
        // fixed, it stays on top of the destinations scrolled below it, in the place of the top app bar it covers.
        // No button closing the drawer, as Material 3 has none: it is a popover, closing with a click next to it,
        // with the Escape key, or when a destination is chosen
        header("fixed") {
            // the headline of the drawer, which xemantic-ui-navigation.css starts where the icons of the items do
            nav("x-ui-navigation-headline") {
                brand(this)
            }
        }
        ul("list") {
            items.forEach { item ->
                li("round") {
                    // as round as its item, which a link does not inherit the shape of.
                    // The ripple of BeerCSS is of the link, not of the item: its layer would cover the link, taking its clicks,
                    // and the ripple added to the item would be a second child, where BeerCSS styles an only link
                    drawerLinks += a("ripple round", href = routes.location(item.destination)) {
                        followedWithSpace()
                        icon(item.icon)
                        span { +item.label }
                    }
                }
            }
            drawerActions?.invoke(this)
        }
        // a destination within the same page does not load a page without the drawer
        onClick { event ->
            if (drawerLinks.any { it.contains(event.target.unsafeCast<org.w3c.dom.Node?>()) }) {
                node.asDynamic().hidePopover()
            }
        }
    }

    // there is no room for the brand in the collapsed rail, and no BeerCSS class hiding it only there,
    // so it is taken out of the document
    val railBrand = railBar.childNodes.asList().filter { it != railMenuButton }

    // the rail of now is expanded, or collapsed, before returning, whatever the dispatcher of the scope
    viewModel.expanded.onEach { expanded ->
        rail.classList.toggle("max", expanded)
        railMenuButton.aria.expanded = expanded
        // in the middle of the collapsed rail, the button stays where it is when the rail expands,
        // its icon above the ones of the items: the padding of the expanded rail alone would move it to the edge
        railMenuButton.classList.toggle("left-margin", expanded)
        railMenuIcon.textContent = if (expanded) "menu_open" else "menu"
        railBrand.forEach {
            if (expanded) railBar.appendChild(it) else it.parentNode?.removeChild(it)
        }
    }.launchIn(scope)

    // the color of the page at rest, and the one of the rail once the page is scrolled below the bar
    fun colorBar() { bar.classList.toggle("surface-container", window.scrollY > 0.0) }
    colorBar()
    val colorBarCloser = window.listen<Event>("scroll") {
        colorBar()
    }
    scope.coroutineContext[Job]?.invokeOnCompletion { colorBarCloser.close() }

    // whether the bar shows the back arrow, as it has all it can show when added
    var below: Boolean? = null

    // the item of now is marked, and the bar is the one of now, before returning, whatever the dispatcher of the scope
    viewModel.destination.onEach { destination ->
        val parent = viewModel.parent(destination)
        barTitle.textContent = title(destination)
        if (parent != null) barBack.href = routes.location(parent)
        if (below != (parent != null)) {
            below = parent != null
            // what the bar does not show is taken out of the document, as the brand of the collapsed rail is
            listOf(barMenuButton, barBack).forEach { it.remove() }
            barNav.insertBefore(if (parent != null) barBack else barMenuButton, barTitle)
        }
        items.forEachIndexed { index, item ->
            val active = viewModel.active(item.destination, destination)
            // the page itself, or only a part of the site the page is in
            val current = when {
                !active -> null
                item.destination == destination -> "page"
                else -> "true"
            }
            listOf(railLinks[index], drawerLinks[index]).forEach { link ->
                link.classList.toggle("active", active)
                link["aria-current"] = current
            }
            // BeerCSS has no active list item, only an active link, whose icon it fills:
            // the link is given the color of an active destination by a helper class
            drawerLinks[index].classList.toggle("secondary-container", active)
        }
    }.launchIn(scope)

}

/**
 * Has this link followed also with the Space key, as a button is pressed with it:
 * a browser follows a link with Enter only, while an item of the navigation looks like the buttons next to it,
 * the menu button and the actions, and is chosen with either key in the Compose variant.
 */
private fun NodeBuilder<HTMLAnchorElement>.followedWithSpace() {
    // a handler of the element, not the keyDowns flow: that one listens as passive, where preventDefault is ignored
    onKeyDown { event ->
        if (event.key == " ") {
            event.preventDefault() // Space scrolls the page
            // a click, as Enter is to the browser: what a router, and the drawer, listen for. Not again while the key is held
            if (!event.repeat) node.click()
        }
    }
}
