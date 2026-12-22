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

/**
 * The texts of the demo itself, as an application keeps its own next to the ones of the modules:
 * what its sections and the screens of the features are called,
 * the former being also what the navigation leads to them with, what each of them is, told where a screen leads to it,
 * and what the home screen tells.
 * The texts explaining a module on the screen of its feature are kept next to that screen, in `features`.
 *
 * @param `Home description` what is at home, like the other descriptions a whole sentence,
 *   so named after what it describes, not after its English text.
 * @param Locomotive what the last scene of the Filament screen is called, the only one which illustrates no feature.
 * @param Language what the choice of the settings screen is called: the languages themselves are not translated,
 *   each calling itself, see [languageName].
 * @param `Introduction on the web` what xemantic-ui is, told at home by the demo made of BeerCSS elements.
 *   A whole paragraph, so named after what it is, not after its English text.
 * @param `Introduction in Compose` the same, told by the demo made of Compose components:
 *   each of them points out which of the two kinds of components it is made of itself.
 * @param `Open on GitHub` the call to action of the home screen, leading to the [REPOSITORY].
 * @param `There is nothing at` what is told where there is no screen,
 *   given where that is, each language putting it somewhere else.
 */
@Suppress("PropertyName")
class DemoStrings(
    val Home: String,
    val Features: String,
    val Time: String,
    val Navigation: String,
    val Theme: String,
    val Tree: String,
    val Filament: String,
    val BeerCSS: String,
    val Locomotive: String,
    val Settings: String,
    val Language: String,
    val `Home description`: String,
    val `Features description`: String,
    val `Time description`: String,
    val `Navigation description`: String,
    val `Theme description`: String,
    val `Tree description`: String,
    val `Filament description`: String,
    val `BeerCSS description`: String,
    val `Settings description`: String,
    val `Introduction on the web`: String,
    val `Introduction in Compose`: String,
    val `Open on GitHub`: String,
    val `Not found`: String,
    val `There is nothing at`: (location: String) -> String
) {
    /** Required to generate: `translations` property. */
    companion object
}

/** Where xemantic-ui is developed: what the call to action of the home screen opens. */
const val REPOSITORY = "https://github.com/xemantic/xemantic-ui"
