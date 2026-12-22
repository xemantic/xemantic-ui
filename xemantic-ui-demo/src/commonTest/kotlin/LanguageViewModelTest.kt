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

package com.xemantic.ui.demo

import com.xemantic.kotlin.test.assert
import com.xemantic.ui.demo.i18n.translations
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

class LanguageViewModelTest {

    @Test
    fun `should start in the preferred language when none was chosen`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("language") } returns null
        }

        // when
        val viewModel = LanguageViewModel(listOf("en", "de", "pl"), preferred = "de", storage)

        // then
        assert(viewModel.languages == listOf("en", "de", "pl"))
        assert(viewModel.language.value == "de")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["language"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start in the language chosen before`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("language") } returns "pl"
        }

        // when
        val viewModel = LanguageViewModel(listOf("en", "de", "pl"), preferred = "de", storage)

        // then
        assert(viewModel.language.value == "pl")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["language"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start in the preferred language when the one chosen before is no longer translated to`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("language") } returns "fr"
        }

        // when
        val viewModel = LanguageViewModel(listOf("en", "de", "pl"), preferred = "en", storage)

        // then
        assert(viewModel.language.value == "en")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["language"] // read once, when the view model is made
        }
    }

    @Test
    fun `should change to the language chosen and store it`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("language") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = LanguageViewModel(listOf("en", "de", "pl"), preferred = "en", storage)

        // when
        viewModel.choose("pl")

        // then
        assert(viewModel.language.value == "pl")
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the view model is made
            // not storage["language"] = …, the inline set() extension Mokkery would call for real
            storage.put("language", "pl")
        }
    }

    @Test
    fun `should store nothing when the language of now is chosen`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("language") } returns null
        }
        val viewModel = LanguageViewModel(listOf("en", "de", "pl"), preferred = "en", storage)

        // when
        viewModel.choose("en")

        // then
        assert(viewModel.language.value == "en")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["language"] // read once, when the view model is made
        }
    }

    @Test
    fun `should not change to a language there is no translation to`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("language") } returns null
        }
        val viewModel = LanguageViewModel(listOf("en", "de", "pl"), preferred = "en", storage)

        // when
        val failure = runCatching { viewModel.choose("fr") }.exceptionOrNull()

        // then
        assert(failure is IllegalArgumentException)
        assert(viewModel.language.value == "en")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["language"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have each language of the demo call itself`() {
        // when
        val names = DemoStrings.translations.languages.map { languageName(it) }

        // then
        assert(names == listOf("English", "Deutsch", "Polski"))
    }

}
