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

package com.xemantic.ui.icon

import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.kotlin.js.dom.nodes
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import kotlin.test.Test

class IconTest {

    @Test
    fun `should add an icon element holding the name of the icon`() {
        // when
        // not called icon: within a builder `icon(…)` would be the invoke of the value, not the function adding one
        val element: HTMLElement
        nodes { element = icon("settings") }

        // then
        element should {
            have(tagName == "I")
            have(textContent == "settings")
            have(className == "")
        }

    }

    @Test
    fun `should hide an icon without a label from a screen reader`() {
        // when
        val element: HTMLElement
        nodes { element = icon("settings") }

        // then
        element should {
            have(getAttribute("aria-hidden") == "true")
            have(!hasAttribute("role"))
            have(!hasAttribute("aria-label"))
        }
    }

    @Test
    fun `should tell an icon with a label to a screen reader as an image called by the label`() {
        // when
        val element: HTMLElement
        nodes { element = icon("settings", label = "Settings") }

        // then
        element should {
            have(textContent == "settings")
            have(getAttribute("role") == "img")
            have(getAttribute("aria-label") == "Settings")
            have(!hasAttribute("aria-hidden"))
        }

    }

    @Test
    fun `should give the icon the classes asked for`() {
        // when
        val element: HTMLElement
        nodes { element = icon("settings", klass = "large fill") }

        // then
        assert(element.className == "large fill")
    }

    @Test
    fun `should bring the icon module of BeerCSS with it`() {
        // given
        val element: HTMLElement
        // in the document: nothing is computed for an element outside of it
        document.body!! { element = icon("settings") }

        try {
            // when
            val style = window.getComputedStyle(element)

            // then
            // a rule of elements/icon: an `i` element is inline otherwise
            assert(style.display == "inline-flex")
        } finally {
            element.remove()
        }
    }

}
