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

package com.xemantic.ui.demo.features.beercss

import org.intellij.lang.annotations.Language

/**
 * The texts of the BeerCSS screen, kept next to it, and not among the ones of the whole demo.
 *
 * @param `On the web` what BeerCSS is to xemantic-ui, and how its modules get into the style sheet,
 *   told by the demo made of BeerCSS elements. Paragraphs of Markdown, marking what is code,
 *   so named after what it is, not after its English text.
 * @param `Colors and elements` what to look at below the text: the colors, and the buttons, changing with the theme.
 *   A paragraph of Markdown as well.
 */
@Suppress("PropertyName")
class BeerCssScreenStrings(
    @Language("markdown") val `On the web`: String,
    @Language("markdown") val `Colors and elements`: String
) {
    /** Required to generate: `translations` property. */
    companion object
}
