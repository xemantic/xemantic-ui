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
package com.xemantic.ui.i18n

import com.xemantic.kotlin.test.assert
import kotlin.test.Test
import kotlin.test.assertFailsWith

class TranslationsTest {

    private val greetings = Translations(
        "en" to "Hello",
        "de" to "Hallo",
        "pl" to "Cześć"
    )

    @Test
    fun `should tell its languages in their order`() {
        // then
        assert(greetings.languages == listOf("en", "de", "pl"))
    }

    @Test
    fun `should take the first translation for the default one`() {
        // then
        assert(greetings.default == "Hello")
    }

    @Test
    fun `should give the translation of a language`() {
        // then
        assert(greetings["pl"] == "Cześć")
    }

    @Test
    fun `should give the translation of the language of a regional variant`() {
        // then
        assert(greetings["de-AT"] == "Hallo")
    }

    @Test
    fun `should give the default translation of a language it has none of`() {
        // then
        assert(greetings["fr"] == "Hello")
    }

    @Test
    fun `should not be made of no translations`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            Translations<String>()
        }

        // then
        assert(failure.message == "No translation given")
    }

    @Test
    fun `should not be given two translations of a language`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            Translations("en" to "Hello", "EN" to "Hi")
        }

        // then
        assert(failure.message == "More than one translation of: EN")
    }

}
