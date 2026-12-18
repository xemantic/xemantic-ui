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
import com.xemantic.ui.i18n.i18n.deGreetingStrings
import com.xemantic.ui.i18n.i18n.enGreetingStrings
import com.xemantic.ui.i18n.i18n.plGreetingStrings
import com.xemantic.ui.i18n.i18n.ptBrGreetingStrings
import com.xemantic.ui.i18n.i18n.translations
import kotlin.test.Test

/**
 * Tests the translations the `generateTestTranslations` task of the gradle plugin writes
 * of the [GreetingStrings] in the `i18n` package of these tests, compiled and run on every target.
 */
class GeneratedTranslationsTest {

    @Test
    fun `should tell its languages with the default one first and the others by the alphabet`() {
        // then
        assert(GreetingStrings.translations.languages == listOf("en", "de", "pl", "pt-BR"))
    }

    @Test
    fun `should be in English by default`() {
        // then
        assert(GreetingStrings.translations.default === enGreetingStrings)
    }

    @Test
    fun `should give the strings of a language`() {
        // when
        val strings = GreetingStrings.translations["pl"]

        // then
        assert(strings === plGreetingStrings)
        assert(strings.hello == "Cześć")
        assert(strings.bye == "Pa")
    }

    @Test
    fun `should give the strings of the language of a regional variant`() {
        // then
        assert(GreetingStrings.translations["de-AT"] === deGreetingStrings)
    }

    @Test
    fun `should give the strings of a regional variant`() {
        // then
        assert(GreetingStrings.translations["pt-BR"] === ptBrGreetingStrings)
    }

    @Test
    fun `should give the default strings of a language it has none of`() {
        // then
        assert(GreetingStrings.translations["fr"] === enGreetingStrings)
    }

    @Test
    fun `should be the same translations each time asked for`() {
        // then
        assert(GreetingStrings.translations === GreetingStrings.translations)
    }

}
