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

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.xemantic.kotlin.test.assert
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.theme.i18n.deThemeStrings
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

/**
 * What the rail item of the Compose variant adds to the [ThemeViewModel], whose logic is the matter of `ThemeViewModelTest`:
 * a theme, and the rail being expanded, becoming the composition, and a click becoming a call.
 * How the item looks, and expands with the rail, is the matter of `ComposeNavigationRailActionTest` of `xemantic-ui-navigation`.
 */
class ComposeThemeSwitcherRailItemTest {

    @Test
    fun `should show only the icon of the opposite theme in a collapsed rail`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        setContent {
            ThemeSwitcherRailItem(viewModel, expanded = false) { Text("icon of $it") }
        }

        // then
        onNodeWithTag("x-ui-theme-switcher-rail-item")
            .assertTextEquals("icon of DARK")
            // nothing to read but the icon
            .assertContentDescriptionEquals("Switch to dark mode")
            .assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should name the opposite theme next to its icon in an expanded rail`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        setContent {
            ThemeSwitcherRailItem(viewModel, expanded = true) { Text("icon of $it") }
        }

        // then
        onNodeWithTag("x-ui-theme-switcher-rail-item")
            .assertTextEquals("icon of DARK", "Dark mode")
            // what a screen reader tells instead of the name it could read: what the item does
            .assertContentDescriptionEquals("Switch to dark mode")
            .assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should call the theme of the rail item by the strings given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        setContent {
            ThemeSwitcherRailItem(viewModel, expanded = true, strings = deThemeStrings) { Text("icon of $it") }
        }

        // then
        onNodeWithTag("x-ui-theme-switcher-rail-item")
            .assertTextEquals("icon of DARK", deThemeStrings.`Dark mode`)
            .assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should switch the theme when the rail item is clicked and offer the opposite one again`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        setContent {
            ThemeSwitcherRailItem(viewModel, expanded = true) { Text("icon of $it") }
        }

        // when
        onNodeWithTag("x-ui-theme-switcher-rail-item").performClick()

        // then
        assert(viewModel.theme.value == Theme.DARK)
        onNodeWithTag("x-ui-theme-switcher-rail-item")
            .assertTextEquals("icon of LIGHT", "Light mode")
            .assertIsDisplayed()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

}
