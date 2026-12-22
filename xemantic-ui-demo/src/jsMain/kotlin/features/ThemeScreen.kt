/*
 * Copyright 2026-2026 Kazimierz Pogoda / Xemantic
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

package com.xemantic.ui.demo.features

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.ui.demo.common.markdown
import com.xemantic.ui.demo.features.theme.ThemeScreenStrings

/**
 * xemantic-ui-theme: what to look at, as the switcher itself is in the navigation of each screen.
 */
fun NodeBuilder<*>.themeScreen(strings: ThemeScreenStrings) {
    div { markdown(strings.`On the web`) }
}
