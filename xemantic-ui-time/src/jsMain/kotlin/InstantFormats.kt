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
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * The day and the time of this instant, to the minute, the day by how far it is from the one of [now]:
 * `Today 14:32`, `Yesterday 09:10`, `Mon 30 Nov 10:00`, and with the year, if it is not the one of [now].
 *
 * @param now the instant telling which day is today.
 * @param timeZone the name of the time zone to tell it in, e.g. `Europe/Berlin`, the one of the browser if `null`.
 */
public fun Instant.toLocalDay(
    now: Instant = Clock.System.now(),
    timeZone: String? = null
): String {
    val local = LocalParts(this, timeZone)
    val today = LocalParts(now, timeZone)
    val day = when (today.dayNumber - local.dayNumber) {
        0 -> "Today"
        1 -> "Yesterday"
        else -> listOfNotNull(
            local.weekday,
            local.day.trimStart('0'),
            MONTHS[local.month.toInt() - 1],
            local.year.takeIf { it != today.year }
        ).joinToString(" ")
    }
    return "$day ${local.hour}:${local.minute}"
}

/**
 * The time of this instant, to the second, e.g. `14:32:07`.
 *
 * @param timeZone see [toLocalDay].
 */
public fun Instant.toLocalTime(
    timeZone: String? = null
): String = with(LocalParts(this, timeZone)) {
    "$hour:$minute:$second"
}

/**
 * This instant in full, to the millisecond, with the offset of the time zone, e.g. `2026-11-30 11:00:00.123 +01:00`.
 *
 * @param timeZone see [toLocalDay].
 */
public fun Instant.toLocalDateTime(
    timeZone: String? = null
): String = with(LocalParts(this, timeZone)) {
    "$year-$month-$day $hour:$minute:$second.$millisecond $offset"
}

/**
 * An instant as the clock and the calendar of a time zone tell it, each part with its leading zeros.
 *
 * The browser works them out, `Intl` being the only part of it knowing the time zones:
 * it is asked for the parts, and not for a text, as how it would put them together depends on its version.
 */
private class LocalParts(
    instant: Instant,
    timeZone: String?
) {

    private val parts: Map<String, String> = run {
        val options: dynamic = js("({})")
        if (timeZone != null) {
            options.timeZone = timeZone
        }
        options.hourCycle = "h23"
        options.weekday = "short"
        options.year = "numeric"
        options.month = "2-digit"
        options.day = "2-digit"
        options.hour = "2-digit"
        options.minute = "2-digit"
        options.second = "2-digit"
        options.fractionalSecondDigits = 3
        options.timeZoneName = "longOffset"
        Intl.DateTimeFormat("en-GB", options)
            .formatToParts(Date(instant.toEpochMilliseconds()))
            .associate { (it.type as String) to (it.value as String) }
    }

    val weekday: String get() = parts.getValue("weekday")

    val year: String get() = parts.getValue("year")

    val month: String get() = parts.getValue("month")

    val day: String get() = parts.getValue("day")

    val hour: String get() = parts.getValue("hour")

    val minute: String get() = parts.getValue("minute")

    val second: String get() = parts.getValue("second")

    val millisecond: String get() = parts.getValue("fractionalSecond")

    /** E.g. `+01:00`: the browser tells it as `GMT+01:00`, and UTC as `GMT` alone. */
    val offset: String get() = parts.getValue("timeZoneName").removePrefix("GMT").ifEmpty { "+00:00" }

    /** The days from the start of the epoch to this day of the calendar, to tell how many days two instants are apart. */
    val dayNumber: Int get() = (Date.UTC(year.toInt(), month.toInt() - 1, day.toInt()) / MILLISECONDS_OF_A_DAY).toInt()

}

private const val MILLISECONDS_OF_A_DAY = 86_400_000.0

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private external object Intl {

    class DateTimeFormat(
        locale: String,
        options: dynamic
    ) {

        fun formatToParts(date: Date): Array<dynamic>

    }

}
