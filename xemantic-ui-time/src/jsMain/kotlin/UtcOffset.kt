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

import kotlin.js.Date
import kotlin.time.Instant

/**
 * `Intl` is the only part of the browser knowing the time zones:
 * it tells the offset as `GMT+01:00`, and the one of UTC as `GMT` alone.
 */
internal actual fun utcOffsetSeconds(
    instant: Instant,
    timeZone: String?
): Int {
    val options: dynamic = js("({})")
    if (timeZone != null) {
        options.timeZone = timeZone
    }
    options.timeZoneName = "longOffset"
    val offset = Intl.DateTimeFormat("en-GB", options)
        .formatToParts(Date(instant.toEpochMilliseconds()))
        .first { it.type == "timeZoneName" }
        .value
        .unsafeCast<String>()
        .removePrefix("GMT")
    if (offset.isEmpty()) return 0
    val parts = offset.drop(1).split(':')
    val seconds = parts[0].toInt() * 3600 + parts.getOrElse(1) { "0" }.toInt() * 60 + parts.getOrElse(2) { "0" }.toInt()
    return if (offset.startsWith('-')) -seconds else seconds
}

private external object Intl {

    class DateTimeFormat(
        locale: String,
        options: dynamic
    ) {

        fun formatToParts(date: Date): Array<dynamic>

    }

}
