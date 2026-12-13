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
