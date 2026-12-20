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

import com.xemantic.kotlin.js.dom.element.get
import com.xemantic.kotlin.js.dom.nodes
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlin.test.Test
import kotlin.time.Instant

class TimeTest {

    private val instant = Instant.parse("2026-11-30T10:00:00.123Z")

    @Test
    fun `should keep the instant as it is next to how it is told`() {
        // when
        val time = nodes.time(instant, text = "Today 11:00")

        // then
        time should {
            have(tagName == "TIME")
            have(textContent == "Today 11:00")
            have(get("datetime") == "2026-11-30T10:00:00.123Z")
            have(get("title") == "2026-11-30T10:00:00.123Z")
            have(!hasAttribute("class"))
        }
    }

    @Test
    fun `should return the time element it added`() {
        // when
        val time = nodes.time(instant, klass = "small-text", text = "Today 11:00")

        // then
        time should {
            have(parentNode!!.firstChild === time)
            have(className == "small-text")
        }
    }

    @Test
    fun `should tell the instant by its day and time when no text is given`() {
        // when
        val time = nodes.time(instant)

        // then
        assert(time.textContent == instant.toLocalDay())
    }

}
