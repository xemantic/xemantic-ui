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

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.onNodeWithTag
import com.xemantic.kotlin.test.assert
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.theme.i18n.deThemeStrings
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

class ComposeThemeSwitcherTest {

    @Test
    fun `should prefer the theme the system prefers`() = runComposeUiTest {
        // given
        var dark: Boolean? = null
        var preferred: Theme? = null

        // when
        setContent {
            dark = isSystemInDarkTheme()
            preferred = Theme.preferred
        }
        waitForIdle()

        // then
        assert(preferred == if (dark!!) Theme.DARK else Theme.LIGHT)
    }

    @Test
    fun `should show a button offering the opposite theme`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        setContent {
            ThemeSwitcher(viewModel) { Text("icon of $it") }
        }

        // then
        onNodeWithTag("x-ui-theme-switcher")
            .assertContentDescriptionEquals("Switch to dark mode")
            .assertTextEquals("icon of DARK")
            .assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"] // read once, when the view model is made
        }
    }

    @Test
    fun `should call the button by the strings given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        setContent {
            ThemeSwitcher(viewModel, strings = deThemeStrings) { Text("icon of $it") }
        }

        // when
        onNodeWithTag("x-ui-theme-switcher").assertContentDescriptionEquals("Zum dunklen Modus wechseln").performClick()

        // then
        onNodeWithTag("x-ui-theme-switcher").assertContentDescriptionEquals("Zum hellen Modus wechseln").assertIsDisplayed()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should switch the theme when clicked and offer the opposite one again`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        setContent {
            ThemeSwitcher(viewModel) { Text("icon of $it") }
        }

        // when
        onNodeWithTag("x-ui-theme-switcher").performClick()

        // then
        assert(viewModel.theme.value == Theme.DARK)
        onNodeWithTag("x-ui-theme-switcher")
            .assertContentDescriptionEquals("Switch to light mode")
            .assertTextEquals("icon of LIGHT")
            .assertIsDisplayed()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should tell a composition the theme and recompose it when the theme changes`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        setContent {
            val theme by viewModel.theme.collectAsState()
            Text("The theme is $theme", Modifier.testTag("theme"))
        }

        // when
        viewModel.toggle()

        // then
        onNodeWithTag("theme").assertTextEquals("The theme is DARK").assertIsDisplayed()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

}
