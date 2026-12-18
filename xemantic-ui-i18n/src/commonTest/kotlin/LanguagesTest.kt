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

class LanguagesTest {

    @Test
    fun `should tell the languages the user prefers`() {
        // when
        val languages = preferredLanguages()

        // then
        assert(languages.isNotEmpty())
        assert(languages.none { it.isBlank() })
    }

    @Test
    fun `should pick the most preferred of the supported languages`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "de", "pl"),
            preferred = listOf("fr", "pl", "de")
        )

        // then
        assert(language == "pl")
    }

    @Test
    fun `should pick the language of a preferred regional variant`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "de", "pl"),
            preferred = listOf("de-AT", "en-US")
        )

        // then
        assert(language == "de")
    }

    @Test
    fun `should pick the supported regional variant before its language`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "pt", "pt-BR"),
            preferred = listOf("pt-BR")
        )

        // then
        assert(language == "pt-BR")
    }

    @Test
    fun `should not pick another regional variant of a preferred language`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "pt-BR"),
            preferred = listOf("pt-PT", "pt")
        )

        // then
        assert(language == "en")
    }

    @Test
    fun `should pick the first supported language when none is preferred`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "de", "pl"),
            preferred = listOf("fr", "ja")
        )

        // then
        assert(language == "en")
    }

    @Test
    fun `should pick the first supported language when nothing is preferred`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "de"),
            preferred = emptyList()
        )

        // then
        assert(language == "en")
    }

    @Test
    fun `should match the languages whatever their case and separator`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "zh-Hant"),
            preferred = listOf("ZH_hant_TW")
        )

        // then
        assert(language == "zh-Hant")
    }

    @Test
    fun `should drop a private use extension together with its singleton`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "de-x"),
            preferred = listOf("de-x-formal")
        )

        // then: de-x is no language tag of its own, the next one tried is de
        assert(language == "en")
    }

    @Test
    fun `should prefer the earlier language over a closer match of a later one`() {
        // when
        val language = pickLanguage(
            supported = listOf("en", "de", "pl-PL"),
            preferred = listOf("de-CH", "pl-PL")
        )

        // then
        assert(language == "de")
    }

    @Test
    fun `should not pick from no languages`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            pickLanguage(supported = emptyList(), preferred = listOf("en"))
        }

        // then
        assert(failure.message == "No supported language to pick from")
    }

}
