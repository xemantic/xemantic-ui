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

package com.xemantic.ui.theme

import com.xemantic.ui.beercss.beerCssSettings

// the modules the theme switcher is made of
@JsModule("beercss/dist/cdn/helpers/wave.min.css")
private external object HelpersWave

@JsModule("beercss/dist/cdn/elements/button.min.css")
private external object ElementsButton

@JsModule("beercss/dist/cdn/elements/icon.min.css")
private external object ElementsIcon

@JsModule("beercss/dist/cdn/elements/list.min.css")
private external object ElementsList

/**
 * Brings the style sheets the theme switcher is made of into the style sheet of the application:
 * the settings of [BeerCSS](https://www.beercss.com/), and its modules above, from the `beercss` npm package.
 *
 * It is called by what adds the theme switcher: an import is generated only for what is referred to, see [beerCssSettings].
 */
@Suppress("UNUSED_EXPRESSION")
internal fun themeStyles() {
    beerCssSettings()
    HelpersWave
    ElementsButton
    ElementsIcon
    ElementsList
}
