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

package com.xemantic.ui.demo

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.code
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.html.tbody
import com.xemantic.kotlin.js.dom.html.td
import com.xemantic.kotlin.js.dom.html.th
import com.xemantic.kotlin.js.dom.html.thead
import com.xemantic.kotlin.js.dom.html.tr
import com.xemantic.ui.time.time
import com.xemantic.ui.time.toLocalDateTime
import com.xemantic.ui.time.toLocalTime
import org.w3c.dom.HTMLElement
import kotlin.time.Clock

internal val timeScreen: NodeBuilder<HTMLElement>.() -> Unit = {
    val now = Clock.System.now()
    p {
        +"Each cell is a "
        code { +"<time>" }
        +" element added by "
        code { +"time(instant)" }
        +", telling the instant in the time zone of this browser. "
        +"Hover over one to see the instant itself, in UTC, which is also its "
        code { +"datetime" }
        +" attribute."
    }
    scrollable {
        thead {
            tr {
                th { +"Instant" }
                th { code { +"toLocalDay()" } }
                th { code { +"toLocalTime()" } }
                th { code { +"toLocalDateTime()" } }
            }
        }
        tbody {
            timeExamples(now).forEach { (label, instant) ->
                tr {
                    td { +label }
                    td { time(instant) }
                    td { time(instant, text = instant.toLocalTime()) }
                    td { time(instant, text = instant.toLocalDateTime()) }
                }
            }
        }
    }
}
