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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLSpanElement
import kotlin.test.Test

/**
 * What the list item of the web variant adds to the [ThemeViewModel], whose logic is the matter of `ThemeViewModelTest`:
 * a theme becoming the document, and a click, or a key, becoming a call.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ThemeSwitcherItemTest {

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
            // what a screen reader tells instead of the name it could read: what the item does
            have(aria.label == "Switch to dark mode")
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
        assert(clickable.aria.label == "Switch to light mode")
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

}
