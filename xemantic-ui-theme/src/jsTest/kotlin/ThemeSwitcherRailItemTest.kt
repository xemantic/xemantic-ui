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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLSpanElement
import org.w3c.dom.asList
import kotlin.test.Test

/**
 * What the rail item of the web variant adds to the [ThemeViewModel], whose logic is the matter of `ThemeViewModelTest`:
 * a theme, and the rail being expanded, becoming the document, and a click, or a key, becoming a call.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ThemeSwitcherRailItemTest {

    @Test
    fun `should add a round button of only the icon of the opposite theme to a collapsed rail`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val expanded = MutableStateFlow(false)

        // when
        val item = nodes.themeSwitcherRailItem(viewModel, enThemeStrings, expanded, scope = backgroundScope)
        runCurrent()

        // then
        item should {
            // a round button of BeerCSS, not an item of the rail, its icon as high as the one of the item it becomes
            have("button" in className)
            have("ripple" in className)
            have(role == "button")
            have(tabIndex == 0)
            // nothing to read but the icon, hidden from a screen reader
            have(aria.label == enThemeStrings.`Switch to dark mode`)
            have(childNodes.length == 1)
            firstChild should {
                be<HTMLElement>()
                have(tagName == "I")
                have(textContent == "dark_mode")
                have(aria.hidden == true)
            }
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should name the opposite theme next to its icon only while the rail is expanded`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val expanded = MutableStateFlow(false)
        val item = nodes.themeSwitcherRailItem(viewModel, enThemeStrings, expanded, scope = backgroundScope)
        runCurrent()

        // when
        expanded.value = true
        runCurrent()

        // then
        item should {
            have("ripple" in className) // an item of the rail, as its destinations are
            have(children.asList().map { it.tagName } == listOf("I", "SPAN"))
            // what a screen reader tells instead of the name it could read: what the item does
            have(aria.label == enThemeStrings.`Switch to dark mode`)
            lastChild should {
                be<HTMLSpanElement>()
                have(textContent == enThemeStrings.`Dark mode`)
            }
        }

        // when
        expanded.value = false
        runCurrent()

        // then
        item should {
            have("button" in className)
            have("ripple" in className)
            have(children.asList().map { it.tagName } == listOf("I"))
            have(aria.label == enThemeStrings.`Switch to dark mode`)
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should switch the theme when the rail item is clicked and offer the opposite one again`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val expanded = MutableStateFlow(true)
        val item = nodes.themeSwitcherRailItem(viewModel, enThemeStrings, expanded, scope = backgroundScope)
        runCurrent()

        // when
        item.click()
        runCurrent()

        // then
        assert(viewModel.theme.value == Theme.DARK)
        item.firstChild should {
            have(textContent == "light_mode")
        }
        item.lastChild should {
            have(textContent == enThemeStrings.`Light mode`)
        }

        // when
        expanded.value = false
        runCurrent()

        // then
        assert(item.aria.label == enThemeStrings.`Switch to light mode`)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should switch the theme when Enter or Space is pressed on the rail item`() = runTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val expanded = MutableStateFlow(false)
        val item = nodes.themeSwitcherRailItem(viewModel, enThemeStrings, expanded, scope = backgroundScope)
        runCurrent()

        // when
        val enter = item.keyDown("Enter")

        // then
        assert(viewModel.theme.value == Theme.DARK)
        assert(enter.defaultPrevented)

        // when
        val space = item.keyDown(" ")

        // then
        assert(viewModel.theme.value == Theme.LIGHT)
        assert(space.defaultPrevented) // or else the page scrolls

        // when
        val tab = item.keyDown("Tab")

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
