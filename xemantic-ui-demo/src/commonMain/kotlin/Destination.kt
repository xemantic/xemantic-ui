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

import com.xemantic.ui.navigation.NavigationItem

/**
 * A place of the demo: where the user can be, whatever shows the screen there.
 * It is all the navigation knows of a place: the web demo alone has an address for each, see its `Routes`.
 */
sealed interface Destination {

    /** Where the demo starts: what it is, and the way to its repository. */
    data object Home : Destination

    /** The features, each on a screen of its own below this one, see [Feature]. */
    data object Features : Destination

    /**
     * A feature of xemantic-ui, shown at work on a screen of its own, below [Features].
     */
    enum class Feature : Destination {

        /** xemantic-ui-beercss: the colors of the theme, and the elements made of them, on the web. */
        BEERCSS,

        /** xemantic-ui-navigation: what to look at, as the navigation itself is around the screen. */
        NAVIGATION,

        /** xemantic-ui-theme: what to look at, as the switcher itself is in the navigation of each screen. */
        THEME,

        /** xemantic-ui-tree: a tree to unroll, on the web. */
        TREE,

        /** xemantic-ui-time: the same instants, told in each of the ways the module offers. */
        TIME,

        /** xemantic-ui-filament: a 3D scene, the same on the web and with Compose. */
        FILAMENT

    }

    /** What the user sets the demo to: the language it is shown in. */
    data object Settings : Destination

    /**
     * Where there is no screen: only an address can lead there, so only the web demo ever does.
     *
     * @param path the path nothing was found at.
     */
    data class NotFound(val path: String) : Destination

    companion object {

        /**
         * xemantic-ui-navigation: what the user chooses from, the sections of the demo, labeled in the language of the [strings].
         */
        fun items(
            strings: DemoStrings
        ): List<NavigationItem<Destination>> = listOf(
            NavigationItem(Home, Home.title(strings), "home"),
            NavigationItem(Features, Features.title(strings), "widgets"),
            NavigationItem(Settings, Settings.title(strings), "settings")
        )

        /**
         * xemantic-ui-navigation: the section a place belongs to, whose item stays the active one there:
         * a feature is below the features.
         */
        fun category(
            destination: Destination
        ): Destination = if (destination is Feature) Features else destination

    }

}

/**
 * What a place is called, also the one where nothing was found.
 * Both demos title a screen with it, whatever they display it with.
 */
fun Destination.title(
    strings: DemoStrings
): String = when (this) {
    Destination.Home -> strings.Home
    Destination.Features -> strings.Features
    Destination.Feature.TIME -> strings.Time
    Destination.Feature.NAVIGATION -> strings.Navigation
    Destination.Feature.THEME -> strings.Theme
    Destination.Feature.TREE -> strings.Tree
    Destination.Feature.FILAMENT -> strings.Filament
    Destination.Feature.BEERCSS -> strings.BeerCSS
    Destination.Settings -> strings.Settings
    is Destination.NotFound -> strings.`Not found`
}

/**
 * What is at a place, told where a screen leads to it.
 */
fun Destination.description(
    strings: DemoStrings
): String = when (this) {
    Destination.Home -> strings.`Home description`
    Destination.Features -> strings.`Features description`
    Destination.Feature.TIME -> strings.`Time description`
    Destination.Feature.NAVIGATION -> strings.`Navigation description`
    Destination.Feature.THEME -> strings.`Theme description`
    Destination.Feature.TREE -> strings.`Tree description`
    Destination.Feature.FILAMENT -> strings.`Filament description`
    Destination.Feature.BEERCSS -> strings.`BeerCSS description`
    Destination.Settings -> strings.`Settings description`
    is Destination.NotFound -> strings.`There is nothing at`(path)
}
