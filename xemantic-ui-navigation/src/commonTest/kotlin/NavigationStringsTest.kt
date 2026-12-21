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

package com.xemantic.ui.navigation

import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import com.xemantic.ui.navigation.i18n.enNavigationStrings
import com.xemantic.ui.navigation.i18n.translations
import kotlin.test.Test

/**
 * Tests the texts of the navigation. How the translations generated of them
 * pick a language is tested in `xemantic-ui-i18n`.
 */
class NavigationStringsTest {

    @Test
    fun `should be translated to English German and Polish`() {
        // then
        assert(NavigationStrings.translations.languages == listOf("en", "de", "pl"))
    }

    @Test
    fun `should be in English`() {
        // given
        val strings = enNavigationStrings

        // then
        strings should {
            have(`Main navigation` == "Main navigation")
            have(Menu == "Menu")
            have(Back == "Back")
        }
    }

    @Test
    fun `should leave no text of a translation blank`() {
        // when
        val texts = NavigationStrings.translations.languages.flatMap { language ->
            with(NavigationStrings.translations[language]) { listOf(`Main navigation`, Menu, Back) }
        }

        // then
        assert(texts.none { it.isBlank() })
    }

}
