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

import com.xemantic.kotlin.test.assert
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ThemeViewModelTest {

    @Test
    fun `should start with the preferred theme without storing it when none was chosen`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }

        // when
        val viewModel = ThemeViewModel(preferred = Theme.DARK, storage)

        // then
        assert(viewModel.theme.value == Theme.DARK)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"]
        }
    }

    @Test
    fun `should start with the theme chosen before`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns Theme.LIGHT.name
            every { put(any(), any()) } returns null
        }

        // when
        val viewModel = ThemeViewModel(preferred = Theme.DARK, storage)

        // then
        assert(viewModel.theme.value == Theme.LIGHT)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"]
        }
    }

    @Test
    fun `should start with the preferred theme when what is stored is no theme`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "sepia"
            every { put(any(), any()) } returns null
        }

        // when
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // then
        assert(viewModel.theme.value == Theme.LIGHT)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["theme"]
        }
    }

    @Test
    fun `should switch to the opposite theme and store it as chosen`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)

        // when
        viewModel.toggle()
        assert(viewModel.theme.value == Theme.DARK)
        viewModel.toggle()

        // then
        assert(viewModel.theme.value == Theme.LIGHT)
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
    fun `should emit the theme at once and whenever it changes`() = runTest(
        // what collects is told a theme at once, in the middle of the call changing it
        @OptIn(ExperimentalCoroutinesApi::class)
        UnconfinedTestDispatcher()
    ) {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = ThemeViewModel(preferred = Theme.LIGHT, storage)
        val told = mutableListOf<Theme>()

        // when
        viewModel.theme.onEach { told += it }.launchIn(backgroundScope)

        // then
        assert(told == listOf(Theme.LIGHT))

        // when
        viewModel.toggle()
        viewModel.choose(Theme.DARK) // no change

        // then
        assert(told == listOf(Theme.LIGHT, Theme.DARK))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the view model is made
            @Suppress("ReplacePutWithAssignment")
            storage.put("theme", "DARK") // stored once, not again when nothing changes
        }
    }

}
