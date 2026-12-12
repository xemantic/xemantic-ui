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

import kotlin.math.abs
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * The day and the time of this instant, to the minute, the day by how far it is from the one of [now]:
 * `Today 14:32`, `Yesterday 09:10`, `Mon 30 Nov 10:00`, and with the year, if it is not the one of [now].
 *
 * @param now the instant telling which day is today.
 * @param timeZone the name of the time zone to tell it in, e.g. `Europe/Berlin`, the one of the device if `null`.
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
 * The seconds the clocks of the [timeZone] are ahead of UTC at the [instant], negative if they are behind.
 *
 * It is all a platform is asked for, being the only one knowing the time zones:
 * the calendar is worked out here, the same for every platform.
 *
 * @param timeZone the name of the time zone, the one of the device if `null`.
 */
internal expect fun utcOffsetSeconds(
    instant: Instant,
    timeZone: String?
): Int

/**
 * An instant as the clock and the calendar of a time zone tell it, each part with its leading zeros.
 */
private class LocalParts(
    instant: Instant,
    timeZone: String?
) {

    private val offsetSeconds = utcOffsetSeconds(instant, timeZone)

    // the instant at which the clocks of UTC tell what the clocks of the time zone tell at the given one
    private val local = instant + offsetSeconds.seconds

    private val secondOfDay = local.epochSeconds.mod(SECONDS_OF_A_DAY).toInt()

    /** The days from the start of the epoch to this day of the calendar, to tell how many days two instants are apart. */
    val dayNumber: Int = local.epochSeconds.floorDiv(SECONDS_OF_A_DAY).toInt()

    private val date = CivilDate(dayNumber)

    /** The epoch started on a Thursday. */
    val weekday: String get() = WEEKDAYS[(dayNumber + 3).mod(7)]

    val year: String get() = date.year.padded(4)

    val month: String get() = date.month.padded(2)

    val day: String get() = date.day.padded(2)

    val hour: String get() = (secondOfDay / 3600).padded(2)

    val minute: String get() = (secondOfDay / 60 % 60).padded(2)

    val second: String get() = (secondOfDay % 60).padded(2)

    val millisecond: String get() = (local.nanosecondsOfSecond / 1_000_000).padded(3)

    /** E.g. `+01:00`. */
    val offset: String get() {
        val minutes = offsetSeconds / 60
        val sign = if (minutes < 0) '-' else '+'
        return "$sign${(abs(minutes) / 60).padded(2)}:${(abs(minutes) % 60).padded(2)}"
    }

}

/**
 * The day of the proleptic Gregorian calendar the given number of days after the start of the epoch,
 * worked out as in [chrono-Compatible Low-Level Date Algorithms](https://howardhinnant.github.io/date_algorithms.html#civil_from_days).
 */
private class CivilDate(dayNumber: Int) {

    val year: Int

    val month: Int

    val day: Int

    init {
        val shifted = dayNumber + 719_468 // days from 0000-03-01, the years then ending with the leap day
        val era = shifted.floorDiv(DAYS_OF_AN_ERA)
        val dayOfEra = shifted.mod(DAYS_OF_AN_ERA)
        val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36_524 - dayOfEra / 146_096) / 365
        val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
        val monthFromMarch = (5 * dayOfYear + 2) / 153
        day = dayOfYear - (153 * monthFromMarch + 2) / 5 + 1
        month = if (monthFromMarch < 10) monthFromMarch + 3 else monthFromMarch - 9
        year = yearOfEra + era * 400 + (if (month <= 2) 1 else 0)
    }

}

private fun Int.padded(length: Int) = toString().padStart(length, '0')

private const val SECONDS_OF_A_DAY = 86_400L

/** The 400 years after which the calendar repeats. */
private const val DAYS_OF_AN_ERA = 146_097

private val WEEKDAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
