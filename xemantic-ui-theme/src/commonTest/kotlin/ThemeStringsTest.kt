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
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import com.xemantic.ui.theme.i18n.enThemeStrings
import com.xemantic.ui.theme.i18n.translations
import kotlin.test.Test

/**
 * Tests the texts of the theme switcher. How the translations generated of them
 * pick a language is tested in `xemantic-ui-i18n`.
 */
class ThemeStringsTest {

    @Test
    fun `should be translated at least to English`() {
        assert(ThemeStrings.translations.languages.isNotEmpty())
    }

    @Test
    fun `should tell what a theme is called`() {
        enThemeStrings should {
            have(label(Theme.LIGHT) == "Light mode")
            have(label(Theme.DARK) == "Dark mode")
        }
    }

    @Test
    fun `should tell what the button switching to a theme is called`() {
        enThemeStrings should {
            have(switchTo(Theme.LIGHT) == "Switch to light mode")
            have(switchTo(Theme.DARK) == "Switch to dark mode")
        }
    }

}
