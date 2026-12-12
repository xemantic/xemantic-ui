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

package com.xemantic.ui.time

import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.kotlin.test.assert
import kotlinx.browser.document
import kotlin.test.Test
import kotlin.time.Instant

class TimeTest {

    private val instant = Instant.parse("2026-11-30T10:00:00.123Z")

    @Test
    fun `should keep the instant as it is next to how it is told`() {
        // given
        val root = document.createElement("div")

        // when
        val time = root { time(instant, text = "Today 11:00") }.let {
            root.firstElementChild!!
        }

        // then
        assert(root.childElementCount == 1)
        assert(time.tagName == "TIME")
        assert(time.textContent == "Today 11:00")
        assert(time.getAttribute("datetime") == "2026-11-30T10:00:00.123Z")
        assert(time.getAttribute("title") == "2026-11-30T10:00:00.123Z")
        assert(!time.hasAttribute("class"))
    }

    @Test
    fun `should return the time element it added`() {
        // given
        val root = document.createElement("div")
        var time: Any? = null

        // when
        root { time = time(instant, klass = "small-text", text = "Today 11:00") }

        // then
        assert(time === root.firstElementChild)
        assert(root.firstElementChild!!.className == "small-text")
    }

    @Test
    fun `should tell the instant by its day and time when no text is given`() {
        // given
        val root = document.createElement("div")

        // when
        root { time(instant) }

        // then
        assert(root.firstElementChild!!.textContent == instant.toLocalDay())
    }

}
