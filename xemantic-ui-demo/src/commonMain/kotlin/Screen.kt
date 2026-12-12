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

import com.xemantic.ui.navigation.Destination
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * A screen of the demo: where the navigation leads to.
 * What is shown there is up to each platform, the screens being the same on all of them.
 */
internal enum class Screen(
    val destination: Destination
) {

    /** xemantic-ui-time: the same instants, told in each of the ways the module offers. */
    TIME(Destination("Time", "/", "schedule")),

    /** xemantic-ui-navigation: what to look at, as the navigation itself is around the screen. */
    NAVIGATION(Destination("Navigation", "/navigation", "explore")),

    /** xemantic-ui-gradle-plugin: nothing to call here, it did its part before the demo started. */
    BUILD(Destination("Build", "/build", "build"));

    companion object {

        val destinations: List<Destination> = entries.map { it.destination }

        /**
         * The screen at the [location], whatever its query and fragment, which no screen of the demo depends on.
         */
        fun at(location: String): Screen? {
            val path = location.substringBefore('#').substringBefore('?')
            return entries.find { it.destination.href == path }
        }

    }

}

/** What a screen is called, also when there is none at a location. */
internal val Screen?.title: String get() = this?.destination?.label ?: "Not found"

/**
 * The instants the time screen tells, each with what it is called.
 */
internal fun timeExamples(now: Instant): List<Pair<String, Instant>> = listOf(
    "now" to now,
    "3 hours ago" to now - 3.hours,
    "yesterday" to now - 1.days,
    "last week" to now - 7.days,
    "the first Kotlin release" to Instant.parse("2016-02-15T12:00:00Z")
)
