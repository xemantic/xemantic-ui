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
package com.xemantic.ui.demo.i18n

import com.xemantic.ui.demo.DemoStrings

val enDemoStrings = DemoStrings(
    Home = "Home",
    Features = "Features",
    Time = "Time",
    Navigation = "Navigation",
    Theme = "Theme",
    Tree = "Tree",
    Filament = "Filament",
    BeerCSS = "BeerCSS",
    Locomotive = "Locomotive",
    Settings = "Settings",
    Language = "Language",
    `Home description` = "What xemantic-ui is, and where to go from here.",
    `Features description` = "The features of xemantic-ui, each of them shown at work.",
    `Time description` = "An instant told in the time zone, and in the language, of the user.",
    `Navigation description` = "A rail, or a menu button with a drawer, depending on the width of the window.",
    `Theme description` = "A button switching between the light and the dark theme, the choice being kept.",
    `Tree description` = "A tree of nodes, each unrolling the nodes nested under it.",
    `Filament description` = "A 3D scene rendered by Google Filament, the same code on the web and with Compose.",
    `BeerCSS description` = "What the web components are made of: the colors of the theme, and elements in these colors.",
    `Settings description` = "What the demo is set to: the language it is shown in.",
    `Introduction on the web` = """
        xemantic-ui is a set of Kotlin multiplatform components,
        made of BeerCSS elements on the web, as they are here,
        and of Compose components on the desktop and on iOS.
        This demo shows how they are used together.
    """.trimIndent(),
    `Introduction in Compose` = """
        xemantic-ui is a set of Kotlin multiplatform components,
        made of Compose components on the desktop and on iOS, as they are here,
        and of BeerCSS elements on the web.
        This demo shows how they are used together.
    """.trimIndent(),
    `Open on GitHub` = "Open on GitHub",
    `Not found` = "Not found",
    `There is nothing at` = { "There is nothing at $it." }
)
