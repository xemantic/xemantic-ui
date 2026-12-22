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

package com.xemantic.ui.demo.settings

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.aria.role
import com.xemantic.kotlin.js.dom.event.onChange
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.input
import com.xemantic.kotlin.js.dom.html.label
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.LanguageViewModel
import com.xemantic.ui.demo.languageName

/**
 * What the user sets the demo to: the language it is shown in, one of the ones it is translated to.
 *
 * @param languageViewModel the language of the demo, which a radio button changes:
 *   what shows the demo starts it again in the one chosen, see `main`.
 */
fun NodeBuilder<*>.settingsScreen(
    strings: DemoStrings,
    languageViewModel: LanguageViewModel
) {
    h6("small") { +strings.Language }
    // the radio buttons of BeerCSS, one below another, as its direction helper has a row:
    // a group called as its heading to a screen reader
    div("row vertical") {
        role = "radiogroup"
        aria.label = strings.Language
        languageViewModel.languages.forEach { language ->
            label("radio") {
                input(type = "radio", name = "language", value = language) {
                    node.checked = language == languageViewModel.language.value
                    onChange { languageViewModel.choose(language) }
                }
                span {
                    // a language calls itself, so its name is pronounced in it
                    node.lang = language
                    +languageName(language)
                }
            }
        }
    }
}
