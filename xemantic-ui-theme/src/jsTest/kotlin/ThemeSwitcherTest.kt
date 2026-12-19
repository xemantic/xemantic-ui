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

package com.xemantic.ui.theme

import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.hidden
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.aria.role
import com.xemantic.kotlin.js.dom.event.keyDown
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.nodes
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.be
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.theme.i18n.enThemeStrings
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLSpanElement
import kotlin.test.Test

/**
 * What the web variant adds to the [ThemeViewModel], whose logic is the matter of `ThemeViewModelTest`:
 * a theme becoming the document, and a click becoming a call.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ThemeSwitcherTest {

    @Test
    fun `should add a button offering the opposite theme`() = runTest {
         // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        val button = nodes.themeSwitcher(viewModel, enThemeStrings, scope = backgroundScope)
        runCurrent()

        // then
        button should {
            have(aria.label == "Switch to dark mode")
            have(textContent == "dark_mode")
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should hide the icon of the button from a screen reader which is told its label`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val button = nodes.themeSwitcher(viewModel, enThemeStrings, scope = backgroundScope)

        // when
        viewModel.toggle()
        runCurrent()

        // then
        button.firstChild should {
            be<HTMLElement>()
            have(tagName == "I")
            have(textContent == "light_mode")
            have(aria.hidden == true)
        }
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should switch the theme when clicked and offer the opposite one again`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val button = nodes.themeSwitcher(viewModel, enThemeStrings, scope = backgroundScope)
        runCurrent()

        // when
        button.click()
        runCurrent()

        // then
        assert(viewModel.theme.value == Theme.DARK)
        button should {
            have(aria.label == "Switch to light mode")
            have(textContent == "light_mode")
        }
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should add a list item offering the opposite theme by its icon and its name`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        val item = nodes.themeSwitcherItem(viewModel, enThemeStrings, scope = backgroundScope)
        runCurrent()

        // then
        item.firstChild should {
            be<HTMLAnchorElement>()
            have(role == "button")
            have(tabIndex == 0)
            firstChild should {
                be<HTMLElement>()
                have(textContent == "dark_mode")
            }
            lastChild should {
                be<HTMLSpanElement>()
                have(textContent == "Dark mode")
            }
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should hide the icon of the list item from a screen reader which is told the name of the theme`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val item = nodes.themeSwitcherItem(viewModel, enThemeStrings, scope = backgroundScope)

        // when
        viewModel.toggle()
        runCurrent()

        // then
        val icon = item.querySelector("i") as HTMLElement
        icon should {
            have(textContent == "light_mode")
            have(aria.hidden == true)
        }
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should switch the theme when the list item is clicked and offer the opposite one again`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val item = nodes.themeSwitcherItem(viewModel, enThemeStrings, scope = backgroundScope)
        runCurrent()
        val clickable = item.querySelector("a") as HTMLElement

        // when
        clickable.click() // which takes the whole item
        runCurrent()

        // then
        assert(viewModel.theme.value == Theme.DARK)
        clickable.firstChild should {
            have(textContent == "light_mode")
        }
        clickable.lastChild should {
            have(textContent == "Light mode")
        }
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should switch the theme when Enter or Space is pressed on the list item`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val item = nodes.themeSwitcherItem(viewModel, enThemeStrings, scope = backgroundScope)
        runCurrent()
        val button = item.querySelector("a")!!

        // when
        val enter = button.keyDown("Enter")

        // then
        assert(viewModel.theme.value == Theme.DARK)
        assert(enter.defaultPrevented)

        // when
        val space = button.keyDown(" ")

        // then
        assert(viewModel.theme.value == Theme.LIGHT)
        assert(space.defaultPrevented) // or else the page scrolls

        // when
        val tab = button.keyDown("Tab")

        // then
        assert(viewModel.theme.value == Theme.LIGHT)
        assert(!tab.defaultPrevented)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
            storage.put("theme", "LIGHT")
        }
    }

    @Test
    fun `should mark an element with the BeerCSS class of the theme`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.DARK, storage)
        runCurrent()
        val element = nodes.div("responsive light")

        // when
        viewModel.applyTo(element, scope = backgroundScope)
        runCurrent()

        // then
        assert(element.className == "responsive dark")

        // when
        viewModel.toggle()
        runCurrent()

        // then
        assert(element.className == "responsive light")
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "LIGHT")
        }
    }

    @Test
    fun `should not mark an element anymore once the scope is cancelled`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.DARK, storage)
        val element = nodes.div()
        viewModel.applyTo(element, scope = backgroundScope)
        runCurrent()

        // when
        backgroundScope.cancel()
        viewModel.toggle()
        runCurrent() // the marking would run now, if it were still there

        // then
        assert(element.className == "dark")
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "LIGHT")
        }
    }

    @Test
    fun `should prefer the theme the browser prefers`() {
        // given
        val dark = window.matchMedia("(prefers-color-scheme: dark)").matches

        // when
        val preferred = Theme.preferred

        // then
        assert(preferred == if (dark) Theme.DARK else Theme.LIGHT)
    }

    @Test
    fun `should start a view model of the browser with what it prefers and keep what is chosen in its local storage`() {
        // given
        val viewModel = browserThemeViewModel()

        // then
        assert(viewModel.theme.value == Theme.preferred)

        // when
        viewModel.toggle()

        // then
        assert(localStorage.getItem("theme") == Theme.preferred.opposite.name)
        assert(browserThemeViewModel().theme.value == Theme.preferred.opposite)
    }

}
