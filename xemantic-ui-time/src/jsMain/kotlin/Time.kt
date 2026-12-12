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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.time
import org.w3c.dom.HTMLTimeElement
import kotlin.time.Instant

/**
 * Adds a `<time>` element telling the [instant] as the [text],
 * which is how it reads best where it stands, in the time zone of the browser.
 *
 * The instant itself, in UTC (e.g. `2026-11-30T10:00:00.123Z`), is the `datetime` attribute a machine reads,
 * and the `title` shown when hovering over the element.
 *
 * @param instant the instant to tell.
 * @param klass the CSS classes of the element.
 * @param text how the instant is told to the reader, see [toLocalDay], [toLocalTime] and [toLocalDateTime].
 * @return the element added.
 */
public fun NodeBuilder<*>.time(
    instant: Instant,
    klass: String? = null,
    text: String = instant.toLocalDay()
): HTMLTimeElement {
    val utc = instant.toString()
    return time(klass = klass, dateTime = utc) {
        node.title = utc
        +text
    }
}
