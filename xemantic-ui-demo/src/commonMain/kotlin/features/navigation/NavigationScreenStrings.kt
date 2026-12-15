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

package com.xemantic.ui.demo.features.navigation

import org.intellij.lang.annotations.Language

/**
 * The texts of the navigation screen, kept next to it, and not among the ones of the whole demo.
 *
 * @param `On the web` what to look at, as the navigation itself is around the screen,
 *   told by the demo made of BeerCSS elements. Paragraphs of Markdown, each form of the navigation under a heading
 *   of its own, marking what is code, so named after what it is, not after its English text.
 */
@Suppress("PropertyName")
class NavigationScreenStrings(
    @Language("markdown") val `On the web`: String
) {
    /** Required to generate: `translations` property. */
    companion object
}
