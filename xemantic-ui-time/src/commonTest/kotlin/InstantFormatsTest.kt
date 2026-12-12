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

import com.xemantic.kotlin.test.assert
import kotlin.test.Test
import kotlin.time.Instant

/**
 * The time zone is always given: the one of the machine running the tests is not to decide what they expect.
 */
class InstantFormatsTest {

    // a Monday
    private val instant = Instant.parse("2026-11-30T10:00:00.123Z")

    private fun day(
        now: String,
        timeZone: String = "Europe/Berlin",
        instant: Instant = this.instant
    ) = instant.toLocalDay(now = Instant.parse(now), timeZone = timeZone)

    @Test
    fun `should tell the day of an instant by how far it is from today`() {
        // then
        assert(day(now = "2026-11-30T20:00:00Z") == "Today 11:00")
        assert(day(now = "2026-12-01T08:00:00Z") == "Yesterday 11:00")
        assert(day(now = "2026-12-10T08:00:00Z") == "Mon 30 Nov 11:00")
        // the year is told only if it is not the current one
        assert(day(now = "2027-01-02T08:00:00Z") == "Mon 30 Nov 2026 11:00")
        // what is yet to come is no yesterday
        assert(day(now = "2026-11-29T08:00:00Z") == "Mon 30 Nov 11:00")
    }

    @Test
    fun `should tell the day as it is in the time zone`() {
        // given
        val late = Instant.parse("2026-11-30T23:30:00Z")

        // then
        assert(day(now = "2026-12-01T00:10:00Z", timeZone = "Europe/Berlin", instant = late) == "Today 00:30")
        assert(day(now = "2026-12-01T00:10:00Z", timeZone = "UTC", instant = late) == "Yesterday 23:30")
    }

    @Test
    fun `should tell the day of the month without the leading zero`() {
        // when
        val day = day(now = "2026-12-10T08:00:00Z", instant = Instant.parse("2026-11-05T10:00:00Z"))

        // then
        assert(day == "Thu 5 Nov 11:00")
    }

    @Test
    fun `should tell the time of an instant in the time zone`() {
        // then
        assert(instant.toLocalTime(timeZone = "Europe/Berlin") == "11:00:00")
        assert(instant.toLocalTime(timeZone = "UTC") == "10:00:00")
        assert(Instant.parse("2026-11-30T23:05:09Z").toLocalTime(timeZone = "Europe/Berlin") == "00:05:09")
    }

    @Test
    fun `should tell an instant in full with the offset of the time zone`() {
        // then
        assert(instant.toLocalDateTime(timeZone = "Europe/Berlin") == "2026-11-30 11:00:00.123 +01:00")
        assert(instant.toLocalDateTime(timeZone = "UTC") == "2026-11-30 10:00:00.123 +00:00")
        assert(instant.toLocalDateTime(timeZone = "Asia/Kolkata") == "2026-11-30 15:30:00.123 +05:30")
        assert(instant.toLocalDateTime(timeZone = "America/New_York") == "2026-11-30 05:00:00.123 -05:00")
        // the summer time of the zone
        assert(Instant.parse("2026-07-01T10:00:00Z").toLocalDateTime(timeZone = "Europe/Berlin") == "2026-07-01 12:00:00.000 +02:00")
    }

}
