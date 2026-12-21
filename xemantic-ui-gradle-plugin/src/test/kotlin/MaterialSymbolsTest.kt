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


package com.xemantic.ui.gradle

import com.xemantic.kotlin.test.assert
import org.intellij.lang.annotations.Language
import kotlin.test.Test
import kotlin.test.assertFailsWith

class MaterialSymbolsTest {

    private val api = "https://fonts.googleapis.com/css2"

    @Language("css")
    private val fontsCss = """
        /* fallback */
        @font-face {
          font-family: 'Material Symbols Outlined';
          font-style: normal;
          font-weight: 400;
          font-display: block;
          src: url(https://fonts.gstatic.com/icon/font?kit=abc&skey=def&v=v1) format('woff2');
        }
        
        .material-symbols-outlined {
          font-family: 'Material Symbols Outlined';
        }
    """.trimIndent()

    @Test
    fun `should ask for the icons in the alphabetical order`() {
        // when
        val url = materialSymbolsUrl(
            api = api,
            family = "Material Symbols Outlined",
            axes = emptyMap(),
            icons = listOf("menu", "dark_mode", "light_mode")
        )

        // then
        assert(
            url == "https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined" +
                "&display=block&icon_names=dark_mode,light_mode,menu"
        )
    }

    @Test
    fun `should ask for the axes with the lowercase tags first`() {
        // when
        val url = materialSymbolsUrl(
            api = api,
            family = "Material Symbols Rounded",
            axes = mapOf(
                "GRAD" to "-25..200",
                "wght" to "400",
                "FILL" to "0..1",
                "opsz" to "24"
            ),
            icons = listOf("menu")
        )

        // then
        assert(
            url == "https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded" +
                ":opsz,wght,FILL,GRAD@24,400,0..1,-25..200" +
                "&display=block&icon_names=menu"
        )
    }

    @Test
    fun `should refuse to generate a font without icons`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            materialSymbolsUrl(api, "Material Symbols Outlined", emptyMap(), emptyList())
        }

        // then
        assert(failure.message!!.startsWith("No icons to generate the font of"))
    }

    @Test
    fun `should refuse what is not a name of an icon`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            materialSymbolsUrl(
                api = api,
                family = "Material Symbols Outlined",
                axes = emptyMap(),
                icons = listOf("menu", "Dark Mode", "menu&family=Arsenal")
            )
        }

        // then
        assert(
            failure.message == "Not the names of Material Symbols icons, like dark_mode: " +
                "Dark Mode, menu&family=Arsenal"
        )
    }

    @Test
    fun `should refuse what is not an axis of a font`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            materialSymbolsUrl(
                api = api,
                family = "Material Symbols Outlined",
                axes = mapOf("FILL" to "0-1"),
                icons = listOf("menu")
            )
        }

        // then
        assert(failure.message == "Not an axis of a font, like FILL of 0..1: FILL of 0-1")
    }

    @Test
    fun `should find the woff2 font of the Google Fonts response`() {
        // when
        val url = woff2Url(fontsCss)

        // then
        assert(url == "https://fonts.gstatic.com/icon/font?kit=abc&skey=def&v=v1")
    }

    @Test
    fun `should fail when the Google Fonts response has no woff2 font`() {
        // given
        val trueTypeCss = fontsCss.replace("woff2", "truetype")

        // when
        val failure = assertFailsWith<IllegalStateException> {
            woff2Url(trueTypeCss)
        }

        // then
        assert(failure.message!!.startsWith("No woff2 font in the Google Fonts response"))
    }

    @Test
    fun `should keep only the font-face rule and point it to the local font`() {
        // when
        val rule = fontFace(fontsCss, "../fonts/icons.woff2")

        // then
        assert(
            rule == """
                @font-face {
                  font-family: 'Material Symbols Outlined';
                  font-style: normal;
                  font-weight: 400;
                  font-display: block;
                  src: url(../fonts/icons.woff2) format('woff2');
                }
            """.trimIndent()
        )
    }

}
