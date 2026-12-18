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

package com.xemantic.ui.beercss

import com.xemantic.kotlin.test.assert
import kotlinx.browser.document
import kotlinx.browser.window
import kotlin.test.AfterTest
import kotlin.test.Test

class BeerCssTest {

    private val body = document.body!!

    @AfterTest
    fun cleanUp() {
        body.className = ""
    }

    @Test
    fun `should bring the global settings of BeerCSS`() {
        // when
        beerCssSettings()

        // then
        // what an icon is drawn in
        assert("Material Symbols Outlined" in window.getComputedStyle(body).getPropertyValue("--font-icon"))
    }

    @Test
    fun `should bring the reset of BeerCSS`() {
        // when
        beerCssSettings()

        // then
        assert(window.getComputedStyle(body).boxSizing == "border-box")
    }

    @Test
    fun `should bring the colors of the light theme`() {
        // given
        body.className = "light"

        // when
        beerCssSettings()

        // then
        assert(window.getComputedStyle(body).getPropertyValue("--primary").trim() == "#6750a4")
    }

    @Test
    fun `should bring the colors of the dark theme`() {
        // given
        body.className = "dark"

        // when
        beerCssSettings()

        // then
        assert(window.getComputedStyle(body).getPropertyValue("--primary").trim() == "#cfbcff")
    }

    @Test
    fun `should bring the color classes of the theme`() {
        // given
        body.className = "light primary"

        // when
        beerCssSettings()

        // then
        // the --primary of the light theme
        assert(window.getComputedStyle(body).backgroundColor == "rgb(103, 80, 164)")
    }

    @Test
    fun `should not bring the font settings referring to the whole icon fonts`() {
        // when
        beerCssSettings()

        // then
        val fonts = js("Array.from(document.fonts).length") as Int
        assert(fonts == 0)
    }

}
