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

import com.xemantic.kotlin.js.dom.html.a
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.kotlin.js.dom.nodes
import com.xemantic.kotlin.js.dom.plus
import com.xemantic.kotlin.test.assert
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.events.MouseEventInit
import kotlin.js.Promise
import kotlin.test.AfterTest
import kotlin.test.Test

class RouterTest {

    // the test runs in a page of its own, whose location is restored after each test
    private val origin = window.location.run { pathname + search + hash }

    private val root = nodes.div().also {
        document.body!!.appendChild(it)
    }

    private val locations = mutableListOf<String>()

    private val router = Router { locations += it }

    /**
     * What became of the last click once the router has seen it: whether it was prevented.
     * The click is prevented here at the latest, so that the page of the test is never left.
     */
    private var prevented: Boolean? = null

    private val clickGuard: (Event) -> Unit = {
        prevented = it.defaultPrevented
        it.preventDefault()
    }

    init {
        window.addEventListener("click", clickGuard)
    }

    @AfterTest
    fun restore() {
        router.close()
        window.removeEventListener("click", clickGuard)
        root.remove()
        window.history.replaceState(null, "", origin)
    }

    private fun link(
        href: String,
        attributes: HTMLAnchorElement.() -> Unit = {}
    ): HTMLAnchorElement {
        lateinit var link: HTMLAnchorElement
        root + {
            link = a(href = href) {
                node.attributes()
                span { +"label" }
            }
        }
        return link
    }

    /** Resolves once the [type] event, which the browser dispatches later, has reached the router. */
    private fun after(
        type: String,
        action: () -> Unit
    ) = Promise { resolve, _ ->
        // registered after the listener of the router, so called after it
        window.addEventListener(type, { resolve(Unit) }, js("({ once: true })"))
        action()
    }

    @Test
    fun `should tell where the application is`() {
        // given
        window.history.replaceState(null, "", "/settings/profile?tab=keys#ssh")

        // then
        assert(router.location == "/settings/profile?tab=keys#ssh")
    }

    @Test
    fun `should move to a location without reloading the page`() {
        // given
        val entries = window.history.length

        // when
        router.navigateTo("/settings/")

        // then
        assert(window.location.pathname == "/settings/")
        assert(window.history.length == entries + 1)
        assert(locations == listOf("/settings/"))
    }

    @Test
    fun `should move to a location relative to where the application is`() {
        // given
        router.navigateTo("/settings/")

        // when
        router.navigateTo("profile?tab=keys")

        // then
        assert(locations == listOf("/settings/", "/settings/profile?tab=keys"))
    }

    @Test
    fun `should replace the current location in the history when asked to`() {
        // given
        val entries = window.history.length

        // when
        router.navigateTo("/not-found", replace = true)

        // then
        assert(window.location.pathname == "/not-found")
        assert(window.history.length == entries)
        assert(locations == listOf("/not-found"))
    }

    @Test
    fun `should add nothing to the history when moving to where the application is`() {
        // given
        router.navigateTo("/settings/")
        val entries = window.history.length

        // when
        router.navigateTo("/settings/")

        // then
        assert(window.history.length == entries)
        assert(locations == listOf("/settings/"))
    }

    @Test
    fun `should follow a clicked link without reloading the page`() {
        // given
        val link = link("/settings/?tab=keys#ssh")

        // when
        link.click()

        // then
        assert(prevented == true)
        assert(locations == listOf("/settings/?tab=keys#ssh"))
        assert(router.location == "/settings/?tab=keys#ssh")
    }

    @Test
    fun `should follow a link clicked on an element inside of it`() {
        // given
        val label = link("/settings/").firstElementChild as HTMLElement

        // when
        label.click()

        // then
        assert(prevented == true)
        assert(locations == listOf("/settings/"))
    }

    @Test
    fun `should follow a link whose target is the page itself`() {
        // given
        val link = link("/settings/") { target = "_self" }

        // when
        link.click()

        // then
        assert(prevented == true)
        assert(locations == listOf("/settings/"))
    }

    @Test
    fun `should leave a link to another origin to the browser`() {
        // given
        val link = link("https://example.com/settings/")

        // when
        link.click()

        // then
        assert(prevented == false)
        assert(locations.isEmpty())
    }

    @Test
    fun `should leave a link opening elsewhere to the browser`() {
        // given
        val link = link("/settings/") { target = "_blank" }

        // when
        link.click()

        // then
        assert(prevented == false)
        assert(locations.isEmpty())
    }

    @Test
    fun `should leave a link to download to the browser`() {
        // given
        val link = link("/report.pdf") { download = "report.pdf" }

        // when
        link.click()

        // then
        assert(prevented == false)
        assert(locations.isEmpty())
    }

    @Test
    fun `should leave a link clicked with a modifier key to the browser`() {
        // given
        val link = link("/settings/")

        // when
        link.dispatchEvent(
            MouseEvent("click", MouseEventInit(bubbles = true, cancelable = true, ctrlKey = true))
        )

        // then
        assert(prevented == false)
        assert(locations.isEmpty())
    }

    @Test
    fun `should leave a link clicked with another button than the main one to the browser`() {
        // given
        val link = link("/settings/")

        // when
        link.dispatchEvent(
            MouseEvent("click", MouseEventInit(bubbles = true, cancelable = true, button = 1))
        )

        // then
        assert(prevented == false)
        assert(locations.isEmpty())
    }

    @Test
    fun `should leave a click the application has prevented already`() {
        // given
        val link = link("/settings/")
        link.addEventListener("click", { it.preventDefault() })

        // when
        link.click()

        // then
        assert(locations.isEmpty())
        assert(router.location == origin)
    }

    @Test
    fun `should leave a link to a fragment of the very location to the browser`() {
        // given
        router.navigateTo("/settings/")
        val link = link("#ssh")

        // when
        link.click()

        // then
        assert(prevented == false)
        assert(locations == listOf("/settings/"))
    }

    @Test
    fun `should tell the location the user goes back to`() = run {
        // given
        router.navigateTo("/settings/")
        router.navigateTo("/about/")

        // when
        after("popstate") {
            window.history.back()
        }.then {
            // then
            assert(locations == listOf("/settings/", "/about/", "/settings/"))
            assert(router.location == "/settings/")
        }
    }

    @Test
    fun `should tell the fragment the browser goes to on its own`() = run {
        // given
        router.navigateTo("/settings/")

        // when
        after("hashchange") {
            window.location.hash = "#ssh"
        }.then {
            // then
            assert(locations == listOf("/settings/", "/settings/#ssh"))
        }
    }

    @Test
    fun `should leave everything to the browser once closed`() {
        // given
        val link = link("/settings/")

        // when
        router.close()
        link.click()

        // then
        assert(prevented == false)
        assert(locations.isEmpty())
        assert(router.location == origin)
    }

}
