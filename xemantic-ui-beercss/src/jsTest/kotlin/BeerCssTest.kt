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
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.events.MouseEventInit
import kotlin.test.AfterTest
import kotlin.test.Test

class BeerCssTest {

    private val body = document.body!!

    // what a test adds to the document: removed after it, also when it fails
    private val root = document.createElement("div").also {
        body.appendChild(it)
    }

    @AfterTest
    fun cleanUp() {
        root.remove()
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
        root.append(element)

        // when
        beerCssRipple()

        // then
        // the layer BeerCSS draws after the content, told apart from none by what the keyboard is at as well
        val rules = js("Array.from(document.styleSheets).flatMap(function (sheet) { return Array.from(sheet.cssRules) }).map(function (rule) { return rule.selectorText })") as Array<String?>
        assert("[class*=\"ripple\"]:is(:hover, :focus-visible)::after" in rules)
    }

    @Test
    fun `should draw a ripple over an element of the ripple class when it is clicked`() {
        // given
        val element = document.createElement("div")
        element.className = "ripple"
        root.append(element)
        beerCssRipple()

        // when
        element.dispatchEvent(MouseEvent("mousedown", MouseEventInit(bubbles = true)))

        // then
        val ripple = element.querySelector(".ripple-js > div")
        assert(ripple != null)
        // the animation of the settings, which the ripple spreads by
        assert(window.getComputedStyle(ripple).animationName == "to-ripple")
    }

    @Test
    fun `should draw one ripple for a click however often the ripple is brought`() {
        // given
        val element = document.createElement("div")
        element.className = "ripple"
        root.append(element)
        beerCssRipple()
        beerCssRipple()

        // when
        element.dispatchEvent(MouseEvent("mousedown", MouseEventInit(bubbles = true)))

        // then
        assert(element.querySelectorAll(".ripple-js").length == 1)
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
        root.append(table)

        // when
        beerCss(BeerCss.Elements.Table)

        // then
        assert(window.getComputedStyle(table).getPropertyValue("border-spacing") == "0px")
    }

    @Test
    fun `should have the cards of a card grid as Material 3 wants them`() {
        // given
        val grid = document.createElement("div")
        grid.className = "grid x-ui-card-grid"
        val card = document.createElement("article")
        grid.append(card)
        root.append(grid)

        // when
        cardGridStyles()

        // then
        window.getComputedStyle(grid) should {
            have(display == "grid")
            have(getPropertyValue("column-gap") == "8px")
            have(getPropertyValue("row-gap") == "8px")
        }
        // of BeerCSS itself: told here, as there is no class of ours for it
        window.getComputedStyle(card) should {
            have(borderTopLeftRadius == "12px")
            have(paddingLeft == "16px")
        }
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
        selectors should {
            have(any { it.startsWith("table") })
            have(none { ".slider" in it }) // of elements/slider, which no test names
        }
    }

}
