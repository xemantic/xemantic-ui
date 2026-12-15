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

package com.xemantic.ui.demo.features.time

import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * The instants the time screen tells, each with what it is called.
 */
fun timeExamples(now: Instant): List<Pair<String, Instant>> = listOf(
    "now" to now,
    "3 hours ago" to now - 3.hours,
    "yesterday" to now - 1.days,
    "last week" to now - 7.days,
    "the first Kotlin release" to Instant.parse("2016-02-15T12:00:00Z")
)
