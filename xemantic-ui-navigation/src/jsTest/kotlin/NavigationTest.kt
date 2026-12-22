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

import com.xemantic.kotlin.js.dom.event.keyDown
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.li
import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.kotlin.js.dom.nodes
import com.xemantic.kotlin.js.event.listen
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import com.xemantic.ui.navigation.i18n.enNavigationStrings
import com.xemantic.ui.navigation.i18n.plNavigationStrings
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import org.w3c.dom.events.Event
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * What the web variant adds to the [NavigationViewModel], whose logic is the matter of `NavigationViewModelTest`:
 * a destination, what it is below, and the rail being expanded, becoming the document, and a click of the menu button of the rail becoming a call.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NavigationTest {

    private val items = listOf(
        NavigationItem<Place>(Place.Home, "Home", "home"),
        NavigationItem<Place>(Place.Settings, "Settings", "settings")
    )

    // where the page of the tests is, to be there again after a test moving it
    private val origin = window.location.href

    // attached to the document, as a popover can be shown only there
    private val root = nodes.div().also {
        document.body!!.appendChild(it)
    }

    // the links a click reached, none of them followed by the browser, which would leave the page of the tests.
    // A click of a button is left alone: opening the drawer is what the browser does with it
    private val followed = mutableListOf<Element>()

    private val clickGuardCloser = window.listen<Event>("click") { event ->
        (event.target as Element).closest("a")?.let {
            followed += it
            event.preventDefault()
        }
    }

    @AfterTest
    fun cleanUp() {
        clickGuardCloser.close()
        root.remove()
        window.history.replaceState(null, "", origin)
        localStorage.removeItem("navigation-expanded")
    }

    private fun Element.all(selector: String) = querySelectorAll(selector).asList().map { it as Element }

    // not `open`, the attribute of a dialog shown without the Popover API
    // the elements of the navigation, found by the classes it gives them
    private val rail get() = root.querySelector(".x-ui-navigation-rail") as HTMLElement

    private val bar get() = root.querySelector(".x-ui-navigation-bar") as HTMLElement

    private val drawer get() = root.querySelector(".x-ui-navigation-drawer") as HTMLElement

    private val Element.shown get() = matches(":popover-open")

    @Test
    fun `should add the rail the top app bar and the drawer as siblings`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        assert(root.children.asList() == listOf(rail, bar, drawer))
        assert(rail.tagName == "NAV")
        assert("x-ui-navigation-rail" in rail.className) // a step above the surface of the page
        assert(rail.getAttribute("aria-label") == enNavigationStrings.`Main navigation`)
        assert(bar.tagName == "HEADER")
        assert("fixed" in bar.className)
        assert(drawer.tagName == "DIALOG")
        assert(drawer.className == "left x-ui-navigation-drawer")
        assert(drawer.id == "navigation-drawer")
        assert(drawer.hasAttribute("popover"))
        assert(drawer.getAttribute("aria-label") == "Main navigation")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should lead to the destinations from the rail and from the drawer`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        listOf(
            rail.all(":scope > a"),
            drawer.all(".list > li > a")
        ).forEach { links ->
            assert(links.map { it.getAttribute("href") } == listOf("/", "/settings/"))
            assert(links.map { it.querySelector("i")!!.textContent } == listOf("home", "settings"))
            assert(links.map { it.querySelector("span")!!.textContent } == listOf("Home", "Settings"))
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should follow an item of the rail and of the drawer when Space is pressed on it`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }
        val railItem = rail.querySelector(":scope > a[href='/settings/']") as HTMLElement
        val drawerItem = drawer.querySelector(".list > li > a[href='/settings/']") as HTMLElement

        // when
        val events = listOf(railItem, drawerItem).map { it.keyDown(" ") }

        // then
        assert(followed == listOf<Element>(railItem, drawerItem))
        assert(events.all { it.defaultPrevented }) // or else the page scrolls
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should leave an item to the browser when another key is pressed on it`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }
        val railItem = rail.querySelector(":scope > a[href='/settings/']") as HTMLElement

        // when
        val events = listOf("Enter", "Tab").map { railItem.keyDown(it) }

        // then
        assert(followed.isEmpty()) // Enter follows a link by the browser itself, which a key made up by a test does not reach
        assert(events.none { it.defaultPrevented })
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should follow the back arrow when Space is pressed on it`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }
        val back = bar.querySelector("a.x-ui-navigation-back") as HTMLElement

        // when
        val event = back.keyDown(" ")

        // then
        assert(followed == listOf<Element>(back))
        assert(event.defaultPrevented) // or else the page scrolls
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should hide its icons from a screen reader which is told the labels next to them`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns "true"
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        val icons = root.all("i")
        assert(icons.map { it.textContent } == listOf(
            "menu_open", "home", "settings", // the rail
            "menu", // the top app bar
            "home", "settings" // the drawer, with no button of its own
        ))
        assert(icons.all { it.getAttribute("aria-hidden") == "true" })
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should mark the destination the user is at as the active one`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        val railLinks = rail.all("a")
        assert(railLinks.map { it.className } == listOf("ripple", "ripple active"))
        assert(railLinks.map { it.getAttribute("aria-current") } == listOf(null, "page"))
        val drawerLinks = drawer.all(".list a")
        assert(drawerLinks.map { it.className } == listOf("ripple round", "ripple round active secondary-container"))
        assert(drawerLinks.map { it.getAttribute("aria-current") } == listOf(null, "page"))
        assert(drawer.all(".list > li").map { it.className } == listOf("round", "round"))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should mark another destination once the user moves there`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // when
        viewModel.navigate(Place.Home)
        runCurrent()

        // then
        assert(rail.all("a").map { it.getAttribute("aria-current") } == listOf("page", null))
        assert(rail.all("a").map { it.className } == listOf("ripple active", "ripple"))
        assert(drawer.all(".list a").map { it.getAttribute("aria-current") } == listOf("page", null))
        assert(drawer.all(".list a").map { it.className } == listOf(
            "ripple round active secondary-container",
            "ripple round"
        ))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should mark the destination the user is below as an active one which is not the page`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        assert(rail.all("a").map { it.className } == listOf("ripple", "ripple active"))
        assert(rail.all("a").map { it.getAttribute("aria-current") } == listOf(null, "true"))
        assert(drawer.all(".list a").map { it.getAttribute("aria-current") } == listOf(null, "true"))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should mark the active destination at once before the scope dispatches`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        assert(rail.all("a").map { it.getAttribute("aria-current") } == listOf(null, "page"))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should not mark a destination anymore once the scope is cancelled`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // when
        backgroundScope.cancel()
        viewModel.navigate(Place.Home)
        runCurrent() // the marking would run now, if it were still there

        // then
        assert(rail.all("a").map { it.getAttribute("aria-current") } == listOf(null, "page"))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start a view model of the browser at what the routes find where the page was loaded at`() {
        // when
        val viewModel = browserNavigationViewModel(PlaceRoutes)

        // then
        // the page of the tests is no place of the application
        assert(viewModel.destination.value == Place.NotFound(window.location.pathname))
    }

    @Test
    fun `should give a view model of the browser the categories of the application`() {
        // when
        val viewModel = browserNavigationViewModel(PlaceRoutes) { Place.Settings }

        // then
        assert(viewModel.active(Place.Settings))
    }

    @Test
    fun `should keep the choice of a view model of the browser in its local storage`() {
        // given
        val viewModel = browserNavigationViewModel(PlaceRoutes)

        // when
        viewModel.expand()

        // then
        assert(localStorage.getItem("navigation-expanded") == "true")
        assert(browserNavigationViewModel(PlaceRoutes).expanded.value)
    }

    @Test
    fun `should put the location of the destination the view model moves to on the history of the browser`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        val router = viewModel.router(PlaceRoutes, backgroundScope)
        val entries = window.history.length

        // when
        viewModel.navigate(Place.Profile("alice"))
        runCurrent()

        // then
        assert(router.location == "/settings/alice")
        assert(window.history.length == entries + 1) // to go back from
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
        router.close()
    }

    @Test
    fun `should take the view model where the router is from the start`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        val router = viewModel.router(PlaceRoutes, backgroundScope)

        // then
        assert(viewModel.destination.value == Place.NotFound(window.location.pathname))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
        router.close()
    }

    @Test
    fun `should move the view model to what the routes find where the router goes`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        val router = viewModel.router(PlaceRoutes, backgroundScope)

        // when
        router.navigateTo("/settings/")
        runCurrent()

        // then
        assert(viewModel.destination.value == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
        router.close()
    }

    @Test
    fun `should leave the query and the fragment of the location the router went to`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        val router = viewModel.router(PlaceRoutes, backgroundScope)
        val entries = window.history.length

        // when
        router.navigateTo("/settings/alice?tab=keys#ssh")
        runCurrent()

        // then
        assert(viewModel.destination.value == Place.Profile("alice"))
        // not rewritten to /settings/alice, where the routes have the destination
        assert(router.location == "/settings/alice?tab=keys#ssh")
        assert(window.history.length == entries + 1) // the one entry of the router going there
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
        router.close()
    }

    @Test
    fun `should not put on the history where the view model moves once the scope is cancelled`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        val router = viewModel.router(PlaceRoutes, backgroundScope)
        val location = router.location

        // when
        backgroundScope.cancel()
        viewModel.navigate(Place.Settings)
        runCurrent() // the router would be told now, if it were still followed

        // then
        assert(router.location == location)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
        router.close()
    }

    @Test
    fun `should mark no destination when the user is nowhere it leads to`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        assert(root.querySelector(".active, .secondary-container, [aria-current]") == null)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the brand in the drawer and not on the top app bar`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root {
            navigation(viewModel, items, PlaceRoutes, backgroundScope) {
                h6 { +"My application" }
            }
        }

        // then
        assert(bar.textContent == "menu") // the icon of the menu button only: no item leads to where the user is, so there is no title
        // alone there: the drawer has no button closing it
        assert(drawer.querySelector("header.fixed > nav.x-ui-navigation-headline > h6:only-child")!!.textContent == "My application")
        assert(rail.querySelector("h6") == null)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should add the rail actions at the bottom of the rail alone`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root {
            navigation(
                viewModel = viewModel,
                items = items,
                routes = PlaceRoutes,
                scope = backgroundScope,
                railActions = { button { +"Sign out of the rail" } }
            )
        }

        // then
        // the element taking all the space left pushes the actions to the end
        assert(rail.querySelector(":scope > a + div.max + button:last-child")!!.textContent == "Sign out of the rail")
        assert(rail.all("button").size == 2) // the menu button, and its own action
        assert(bar.all("button").size == 1) // the menu button
        assert(drawer.all("button").isEmpty()) // it closes with a click next to it, or when a destination is chosen
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should add only the destinations to the rail when there are no actions`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        assert(rail.children.asList().map { it.tagName } == listOf("HEADER", "A", "A"))
        // the menu button, and the title
        assert(bar.querySelector("nav")!!.children.asList().map { it.tagName } == listOf("BUTTON", "H6"))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should add the drawer actions to the list of the drawer after the destinations`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root {
            navigation(
                viewModel = viewModel,
                items = items,
                routes = PlaceRoutes,
                scope = backgroundScope,
                drawerActions = { li { +"Sign out" } }
            )
        }

        // then
        assert(drawer.all(".list > li").map { it.textContent } == listOf("homeHome", "settingsSettings", "Sign out"))
        assert(rail.all("li").isEmpty())
        assert(bar.all("li").isEmpty())
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should keep the drawer open when a drawer action is chosen`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root {
            navigation(
                viewModel = viewModel,
                items = items,
                routes = PlaceRoutes,
                scope = backgroundScope,
                drawerActions = { li { +"Sign out" } }
            )
        }
        (bar.querySelector("button") as HTMLElement).click()

        // when
        (drawer.querySelector(".list > li:last-child") as HTMLElement).click()

        // then
        assert(drawer.shown)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start with the rail collapsed and its menu button on top`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // then
        val menuButton = rail.querySelector(":scope > header:first-child > nav > button")!!
        assert(!rail.classList.contains("max"))
        menuButton should {
            have(classList.contains("ripple")) // of BeerCSS, as the items below it
            have(getAttribute("aria-label") == "Menu")
            have(getAttribute("aria-expanded") == "false")
            have(querySelector("i")!!.textContent == "menu")
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start with the rail expanded when the view model is`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns "true"
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) } // at once, before the scope dispatches

        // then
        val menuButton = rail.querySelector("button")!!
        assert(rail.classList.contains("max"))
        menuButton should {
            have(getAttribute("aria-expanded") == "true")
            have(querySelector("i")!!.textContent == "menu_open")
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should expand the rail with its menu button and collapse it with the same button`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }
        val menuButton = rail.querySelector("button") as HTMLElement

        // when
        menuButton.click()
        runCurrent()

        // then
        assert(viewModel.expanded.value)
        assert(rail.classList.contains("max"))
        menuButton should {
            have(getAttribute("aria-expanded") == "true")
            have(querySelector("i")!!.textContent == "menu_open")
            // as far from the edge as in the collapsed rail, where it is in the middle
            have(className == "circle transparent small-margin top-margin ripple left-margin")
        }

        // when
        menuButton.click()
        runCurrent()

        // then
        assert(!viewModel.expanded.value)
        assert(!rail.classList.contains("max"))
        menuButton should {
            have(getAttribute("aria-expanded") == "false")
            have(querySelector("i")!!.textContent == "menu")
            // as far from the top as the icon of an item at the bottom of the rail is from the bottom
            have(className == "circle transparent small-margin top-margin ripple")
        }
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    @Test
    fun `should expand the rail when the view model is expanded`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // when
        viewModel.expand()
        runCurrent()

        // then
        assert(rail.classList.contains("max"))
        assert(rail.querySelector("button")!!.getAttribute("aria-expanded") == "true")
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
        }
    }

    @Test
    fun `should show the brand next to the menu button of the rail only when expanded`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root {
            navigation(viewModel, items, PlaceRoutes, backgroundScope) {
                h6 { +"My application" }
            }
        }

        // when
        viewModel.expand()
        runCurrent()

        // then
        assert(rail.querySelector("header > nav > button + h6")!!.textContent == "My application")

        // when
        viewModel.collapse()
        runCurrent()

        // then
        assert(rail.querySelector("h6") == null)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    @Test
    fun `should open the drawer with the menu button and add no button closing it`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope, id = "menu") }
        val menuButton = bar.querySelector("button") as HTMLElement

        // when
        menuButton.click()

        // then
        assert(menuButton.getAttribute("aria-label") == "Menu")
        assert(drawer.id == "menu")
        assert(drawer.shown)
        // as Material 3 has it: the drawer closes with a click next to it, the Escape key, or a destination chosen,
        // which is the popover the browser dismisses, not to be clicked by a test
        assert(drawer.querySelector("button") == null)
        assert(drawer.getAttribute("popover") == "")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should call its elements by the strings given`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope, strings = plNavigationStrings) }

        // then
        assert(rail.getAttribute("aria-label") == "Nawigacja główna")
        assert(drawer.getAttribute("aria-label") == "Nawigacja główna")
        assert(rail.querySelector("button")!!.getAttribute("aria-label") == "Menu")
        assert(bar.querySelector("button")!!.getAttribute("aria-label") == "Menu")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should close the drawer when a destination within the same page is chosen`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        // the places of a single page
        val routes = object : Routes<Place> {
            override fun location(destination: Place) = if (destination == Place.Home) "#home" else "#settings"
            override fun destination(location: String) = if (location.endsWith("#settings")) Place.Settings else Place.Home
        }
        val viewModel = NavigationViewModel<Place>(Place.Home, storage)
        root {
            navigation(
                viewModel = viewModel,
                items = items,
                routes = routes,
                scope = backgroundScope
            )
        }
        (bar.querySelector("button") as HTMLElement).click()
        val label = drawer.querySelector("a[href='#settings'] > span") as HTMLElement

        // when
        label.click()

        // then
        assert(!drawer.shown)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should keep the drawer open when it is clicked next to the destinations`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }
        (bar.querySelector("button") as HTMLElement).click()

        // when
        (drawer.querySelector(".list") as HTMLElement).click()

        // then
        assert(drawer.shown)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should title the top app bar with the label of the item leading to the destination unless given a title`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        root {
            navigation(viewModel, items, PlaceRoutes, backgroundScope)
            navigation(viewModel, items, PlaceRoutes, backgroundScope, id = "titled", title = { "Title of $it" })
        }
        val (labeled, titled) = root.all(".x-ui-navigation-bar")

        // then
        assert(labeled.querySelector("nav > h6")!!.textContent == "Settings")
        assert(titled.querySelector("nav > h6")!!.textContent == "Title of Settings")

        // when
        viewModel.navigate(Place.About) // where no item leads to
        runCurrent()

        // then
        assert(labeled.querySelector("nav > h6")!!.textContent == "")
        assert(titled.querySelector("nav > h6")!!.textContent == "Title of About")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the menu button of small screens and the title at the top level`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        root {
            navigation(viewModel, items, PlaceRoutes, backgroundScope) { // at once, before the scope dispatches
                h6 { +"My application" }
            }
        }

        // then
        assert(bar.querySelector("nav")!!.children.asList().map { it.className } == listOf(
            "circle transparent s ripple", // the menu button, where there is no rail
            "max x-ui-navigation-title"
        ))
        assert(bar.querySelector("a") == null)
        assert(bar.querySelector("h6")!!.textContent == "Settings") // not the brand
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show a back arrow instead of the menu button below a destination`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        root {
            navigation(viewModel, items, PlaceRoutes, backgroundScope, title = { "Title of $it" }) { // at once, before the scope dispatches
                h6 { +"My application" }
            }
        }

        // then
        val children = bar.querySelector("nav")!!.children.asList()
        assert(children.map { it.className } == listOf(
            "button circle transparent ripple x-ui-navigation-back",
            "max x-ui-navigation-title"
        ))
        children[0] should {
            have(tagName == "A")
            have(getAttribute("href") == "/settings/") // where the profile is below
            have(getAttribute("aria-label") == "Back")
            have(querySelector("i")!!.textContent == "arrow_back")
            have(querySelector("i")!!.getAttribute("aria-hidden") == "true")
        }
        assert(children[1].textContent == "Title of Profile(user=alice)")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should replace the back arrow with the menu button once the user is back at the top level`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        root {
            navigation(
                viewModel = viewModel,
                items = items,
                routes = PlaceRoutes,
                scope = backgroundScope
            ) {
                h6 { +"My application" }
            }
        }

        // when
        viewModel.navigateUp()
        runCurrent()

        // then
        assert(bar.querySelector("nav")!!.children.asList().map { it.className } == listOf(
            "circle transparent s ripple",
            "max x-ui-navigation-title"
        ))

        // when
        viewModel.navigate(Place.Profile("bob"))
        runCurrent()

        // then
        assert(bar.querySelector("nav")!!.children.asList().map { it.className } == listOf(
            "button circle transparent ripple x-ui-navigation-back",
            "max x-ui-navigation-title"
        ))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should lead the back arrow to where the destination the user moves to is below`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        // a profile is below the settings, and anything else below home
        val viewModel = NavigationViewModel<Place>(
            Place.Profile("alice"), storage,
            category = { if (it is Place.Profile) Place.Settings else Place.Home }
        )
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }

        // when
        viewModel.navigate(Place.About)
        runCurrent()

        // then
        assert(bar.querySelector("a")!!.getAttribute("href") == "/")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should call the back arrow by the strings given`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope, strings = plNavigationStrings) }

        // then
        assert(bar.querySelector("a")!!.getAttribute("aria-label") == "Wstecz")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should fill the top app bar with the surface container color while the page is scrolled`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.About, storage)
        root { navigation(viewModel, items, PlaceRoutes, backgroundScope) }
        // a page longer than the window
        (root as HTMLElement).style.height = "5000px"

        // then
        assert(bar.className == "fixed x-ui-navigation-bar") // of the color of the page

        // when
        window.scrollTo(0.0, 100.0)
        window.dispatchEvent(Event("scroll")) // at once, instead of with the next frame

        // then
        assert(bar.className == "fixed x-ui-navigation-bar surface-container") // as the rail is

        // when
        window.scrollTo(0.0, 0.0)
        window.dispatchEvent(Event("scroll"))

        // then
        assert(bar.className == "fixed x-ui-navigation-bar")

        // when
        backgroundScope.cancel()
        runCurrent() // what follows the view model completes, and with it the scope
        window.scrollTo(0.0, 100.0)
        window.dispatchEvent(Event("scroll"))

        // then
        assert(bar.className == "fixed x-ui-navigation-bar") // not followed anymore
        window.scrollTo(0.0, 0.0)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}

/**
 * Where the places of the tests are on the web.
 */
internal object PlaceRoutes : Routes<Place> {

    override fun location(destination: Place): String = when (destination) {
        Place.Home -> "/"
        Place.Settings -> "/settings/"
        is Place.Profile -> "/settings/${destination.user}"
        Place.About -> "/about/"
        is Place.NotFound -> destination.path
    }

    override fun destination(location: String): Place {
        val path = location.substringBefore('#').substringBefore('?')
        return when {
            path == "/" -> Place.Home
            path == "/settings/" -> Place.Settings
            path.startsWith("/settings/") -> Place.Profile(path.removePrefix("/settings/"))
            path == "/about/" -> Place.About
            else -> Place.NotFound(path)
        }
    }

}
