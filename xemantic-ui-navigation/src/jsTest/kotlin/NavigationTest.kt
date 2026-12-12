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

import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.plus
import com.xemantic.kotlin.test.assert
import kotlinx.browser.document
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import kotlin.test.AfterTest
import kotlin.test.Test

class NavigationTest {

    private val destinations = listOf(
        Destination("Home", "/", "home"),
        Destination("Settings", "/settings/", "settings")
    )

    // attached to the document, as a popover can be shown only there
    private val root = document.createElement("div").also {
        document.body!!.appendChild(it)
    }

    @AfterTest
    fun removeRoot() {
        root.remove()
    }

    private fun Element.all(selector: String) = querySelectorAll(selector).asList().map { it as Element }

    // not `open`, the attribute of a dialog shown without the Popover API
    private val Element.shown get() = matches(":popover-open")

    @Test
    fun `should add the rail the top app bar and the drawer as siblings`() {
        // when
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations) }

        // then
        assert(root.children.asList() == listOf(navigation.rail, navigation.bar, navigation.drawer))
        assert(navigation.rail.tagName == "NAV")
        assert(navigation.rail.className == "left m l")
        assert(navigation.rail.getAttribute("aria-label") == "Main navigation")
        assert(navigation.bar.tagName == "HEADER")
        assert(navigation.bar.className == "fixed s")
        assert(navigation.drawer.tagName == "DIALOG")
        assert(navigation.drawer.className == "left")
        assert(navigation.drawer.id == "navigation-drawer")
        assert(navigation.drawer.hasAttribute("popover"))
        assert(navigation.drawer.getAttribute("aria-label") == "Main navigation")
    }

    @Test
    fun `should lead to the destinations from the rail and from the drawer`() {
        // when
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations) }

        // then
        listOf(
            navigation.rail.all(":scope > a"),
            navigation.drawer.all(".list > li > a")
        ).forEach { links ->
            assert(links.map { it.getAttribute("href") } == listOf("/", "/settings/"))
            assert(links.map { it.querySelector("i")!!.textContent } == listOf("home", "settings"))
            assert(links.map { it.querySelector("span")!!.textContent } == listOf("Home", "Settings"))
        }
    }

    @Test
    fun `should mark the destination the user is at as the active one`() {
        // when
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations, current = "/settings/") }

        // then
        val railLinks = navigation.rail.all("a")
        assert(railLinks.map { it.className } == listOf("", "active"))
        assert(railLinks.map { it.getAttribute("aria-current") } == listOf(null, "page"))
        val drawerLinks = navigation.drawer.all(".list a")
        assert(drawerLinks.map { it.className } == listOf("round", "round active secondary-container"))
        assert(drawerLinks.map { it.getAttribute("aria-current") } == listOf(null, "page"))
        assert(navigation.drawer.all(".list > li").map { it.className } == listOf("wave round", "wave round"))
    }

    @Test
    fun `should mark another destination once the user moves there`() {
        // given
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations, current = "/settings/") }

        // when
        navigation.current = "/"

        // then
        assert(navigation.rail.all("a").map { it.getAttribute("aria-current") } == listOf("page", null))
        assert(navigation.rail.all("a").map { it.className } == listOf("active", ""))
        assert(navigation.drawer.all(".list a").map { it.getAttribute("aria-current") } == listOf("page", null))
        assert(navigation.drawer.all(".list a").map { it.className } == listOf(
            "round active secondary-container",
            "round"
        ))
    }

    @Test
    fun `should mark no destination when the user is nowhere it leads to`() {
        // when
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations, current = "/about/") }

        // then
        assert(root.querySelector(".active, .secondary-container, [aria-current]") == null)
    }

    @Test
    fun `should show the brand next to the menu button and in the drawer`() {
        // when
        lateinit var navigation: Navigation
        root + {
            navigation = navigation(destinations) {
                h6 { +"My application" }
            }
        }

        // then
        assert(navigation.bar.querySelector("nav > button + h6")!!.textContent == "My application")
        assert(navigation.drawer.querySelector("header > nav > button + h6")!!.textContent == "My application")
        assert(navigation.rail.querySelector("h6") == null)
    }

    @Test
    fun `should open the drawer with the menu button and close it with the button it covers`() {
        // given
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations, id = "menu") }
        val menuButton = navigation.bar.querySelector("button") as HTMLElement
        val closeButton = navigation.drawer.querySelector("button") as HTMLElement

        // when
        menuButton.click()

        // then
        assert(menuButton.getAttribute("aria-label") == "Menu")
        assert(navigation.drawer.id == "menu")
        assert(navigation.drawer.shown)

        // when
        closeButton.click()

        // then
        assert(closeButton.getAttribute("aria-label") == "Close menu")
        assert(!navigation.drawer.shown)
    }

    @Test
    fun `should close the drawer when a destination within the same page is chosen`() {
        // given
        lateinit var navigation: Navigation
        root + {
            navigation = navigation(
                destinations = listOf(
                    Destination("Home", "#home", "home"),
                    Destination("Settings", "#settings", "settings")
                )
            )
        }
        (navigation.bar.querySelector("button") as HTMLElement).click()
        val label = navigation.drawer.querySelector("a[href='#settings'] > span") as HTMLElement

        // when
        label.click()

        // then
        assert(!navigation.drawer.shown)
    }

    @Test
    fun `should keep the drawer open when it is clicked next to the destinations`() {
        // given
        lateinit var navigation: Navigation
        root + { navigation = navigation(destinations) }
        (navigation.bar.querySelector("button") as HTMLElement).click()

        // when
        (navigation.drawer.querySelector(".list") as HTMLElement).click()

        // then
        assert(navigation.drawer.shown)
    }

}
