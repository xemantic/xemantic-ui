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

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * xemantic-ui-gradle-plugin: nothing for it to do here.
 */
@Composable
internal fun BuildScreen() {
    Text(
        "On the web, the style sheet and the icons of this demo are prepared at build time, " +
                "by the tasks of the com.xemantic.ui gradle plugin: " +
                "only the BeerCSS modules, and only the icons, the demo uses."
    )
    Text(
        "Here there is nothing for the plugin to prepare: " +
                "the Material 3 components come with Compose, and are compiled into the application."
    )
}
