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

package com.xemantic.ui.demo.features.beercss.i18n

import com.xemantic.ui.demo.features.beercss.BeerCssScreenStrings

val enBeerCssScreenStrings = BeerCssScreenStrings(
    `On the web` = """
        Every web component of xemantic-ui is made of the elements of BeerCSS, and so is this demo.
        The settings of BeerCSS, which all its other modules are written on, are brought by `beerCssSettings()` of xemantic-ui-beercss:
        the measures and the fonts, the colors of the light and of the dark theme, and the classes of these colors.
        Each component calls it itself, so only an application using BeerCSS on its own has to.
        
        Any other module of BeerCSS is an import of the script using it, like `elements/button` of this screen,
        so the style sheet of an application has only the modules in use,
        and the gradle plugin keeps them in the order BeerCSS has them.
    """.trimIndent(),
    `Colors and elements` = """
        The cards below are of the color classes the settings bring, each named after its class,
        and the buttons of `elements/button`, in the same colors.
        Switch the theme to see them change.
    """.trimIndent()
)
