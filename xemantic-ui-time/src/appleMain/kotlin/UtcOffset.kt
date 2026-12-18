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

import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localTimeZone
import platform.Foundation.timeZoneWithName
import kotlin.time.Instant

internal actual fun utcOffsetSeconds(
    instant: Instant,
    timeZone: String?
): Int {
    val zone = if (timeZone != null) {
        requireNotNull(NSTimeZone.timeZoneWithName(timeZone)) { "Unknown time zone: $timeZone" }
    } else {
        NSTimeZone.localTimeZone
    }
    return zone.secondsFromGMTForDate(
        NSDate.dateWithTimeIntervalSince1970(instant.epochSeconds.toDouble())
    ).toInt()
}
