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

/**
 * A section of the demo: where the navigation leads to.
 * What is shown there is up to each platform, the screens being the same on all of them.
 *
 * @param path where the section is.
 * @param icon the name of its Material Symbols icon.
 */
enum class Screen(
    val path: String,
    val icon: String
) {

    /** Where the demo starts, leading to the other sections. */
    HOME("/", "home"),

    /** The features, each on a screen of its own below this one, see [Feature]. */
    FEATURES("/features", "widgets");

    /** Where the navigation leads to, labeled in the language of the [strings]. */
    fun destination(strings: DemoStrings): Destination = Destination(title(strings), path, icon)

    /**
     * A feature of xemantic-ui, shown at work on a screen of its own, below [FEATURES].
     *
     * @param slug what the feature is called in its location, like `time` in `/features/time`.
     */
    enum class Feature(
        val slug: String
    ) {

        /** xemantic-ui-time: the same instants, told in each of the ways the module offers. */
        TIME("time"),

        /** xemantic-ui-navigation: what to look at, as the navigation itself is around the screen. */
        NAVIGATION("navigation"),

        /** xemantic-ui-theme: what to look at, as the switcher itself is at the top of each screen. */
        THEME("theme"),

        /** xemantic-ui-tree: a tree to unroll, on the web. */
        TREE("tree");

        /** Where the screen of the feature is, like `/features/time`. */
        val path: String get() = "${FEATURES.path}/$slug"

        companion object {

            /**
             * The feature at the [location], whatever its query and fragment, if the location is the one of any.
             */
            fun at(location: String): Feature? {
                val path = location.path
                return entries.find { it.path == path }
            }

        }

    }

    companion object {

        fun destinations(
            strings: DemoStrings
        ): List<Destination> = entries.map {
            it.destination(strings)
        }

        /**
         * The section at the [location], whatever its query and fragment, which no screen of the demo depends on:
         * the one located there, or [FEATURES] at the location of a [Feature].
         */
        fun at(location: String): Screen? {
            val path = location.path
            return entries.find {
                it.path == path
            } ?: Feature.at(location)?.let { FEATURES }
        }

    }

}

/** The location without its query and fragment. */
private val String.path: String get() = substringBefore('#').substringBefore('?')

/** What a section is called, also when there is none at a location. */
fun Screen?.title(
    strings: DemoStrings
): String = when (this) {
    HOME -> strings.Home
    FEATURES -> strings.Features
    null -> strings.`Not found`
}

/** What a feature is called. */
fun Screen.Feature.title(
    strings: DemoStrings
): String = when (this) {
    TIME -> strings.Time
    NAVIGATION -> strings.Navigation
    THEME -> strings.Theme
    TREE -> strings.Tree
}

/** What is at a section, told where a screen leads to it. */
fun Screen.description(
    strings: DemoStrings
): String = when (this) {
    HOME -> strings.`Home description`
    FEATURES -> strings.`Features description`
}

/** What a feature is, told in the list of the features. */
fun Screen.Feature.description(
    strings: DemoStrings
): String = when (this) {
    TIME -> strings.`Time description`
    NAVIGATION -> strings.`Navigation description`
    THEME -> strings.`Theme description`
    TREE -> strings.`Tree description`
}

/**
 * What is shown at the [location], is called: the feature there, or else the section, also when there is none.
 * Both demos title a screen with it, whatever they display it with.
 */
fun DemoStrings.titleAt(
    location: String
): String = Screen.Feature.at(location)?.title(this) ?: Screen.at(location).title(this)
