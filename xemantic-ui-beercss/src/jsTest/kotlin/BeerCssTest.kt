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
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.events.MouseEventInit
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

    @Test
    fun `should tint an element of the ripple class the pointer is over`() {
        // given
        val element = document.createElement("div")
        element.className = "ripple"
        body.append(element)

        // when
        beerCssRipple()

        // then
        // the layer BeerCSS draws after the content, told apart from none by what the keyboard is at as well
        val rules = js("Array.from(document.styleSheets).flatMap(function (sheet) { return Array.from(sheet.cssRules) }).map(function (rule) { return rule.selectorText })") as Array<String?>
        assert("[class*=\"ripple\"]:is(:hover, :focus-visible)::after" in rules)
        element.remove()
    }

    @Test
    fun `should draw a ripple over an element of the ripple class when it is clicked`() {
        // given
        val element = document.createElement("div")
        element.className = "ripple"
        body.append(element)
        beerCssRipple()

        // when
        element.dispatchEvent(MouseEvent("mousedown", MouseEventInit(bubbles = true)))

        // then
        val ripple = element.querySelector(".ripple-js > div")
        assert(ripple != null)
        // the animation of the settings, which the ripple spreads by
        assert(window.getComputedStyle(ripple).animationName == "to-ripple")
        element.remove()
    }

    @Test
    fun `should draw one ripple for a click however often the ripple is brought`() {
        // given
        val element = document.createElement("div")
        element.className = "ripple"
        body.append(element)
        beerCssRipple()
        beerCssRipple()

        // when
        element.dispatchEvent(MouseEvent("mousedown", MouseEventInit(bubbles = true)))

        // then
        assert(element.querySelectorAll(".ripple-js").length == 1)
        element.remove()
    }


    @Test
    fun `should bring a helper of BeerCSS named`() {
        // given
        body.className = "padding"

        // when
        beerCss(BeerCss.Helpers.Padding)

        // then
        assert(window.getComputedStyle(body).paddingTop == "16px")
    }

    @Test
    fun `should bring an element of BeerCSS named`() {
        // given
        val table = document.createElement("table")
        body.appendChild(table)

        // when
        beerCss(BeerCss.Elements.Table)

        // then
        val spacing = window.getComputedStyle(table).getPropertyValue("border-spacing")
        table.remove()
        assert(spacing == "0px")
    }

    @Test
    fun `should bring the settings with the modules named`() {
        // when
        beerCss(BeerCss.Helpers.Padding)

        // then
        assert(window.getComputedStyle(body).boxSizing == "border-box")
    }

    @Test
    fun `should not bring a module of BeerCSS which is not named`() {
        // when
        beerCss(BeerCss.Elements.Table, BeerCss.Helpers.Padding)

        // then
        // the style sheets of what the tests name are in the document, each with the rules of its own
        val selectors = js(
            "Array.from(document.styleSheets).flatMap(function (sheet) { return Array.from(sheet.cssRules) }).map(function (rule) { return rule.selectorText || '' })"
        ).unsafeCast<Array<String>>()
        assert(selectors.any { it.startsWith("table") })
        assert(selectors.none { ".slider" in it }) // of elements/slider, which no test names
    }

}
