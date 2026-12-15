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

package com.xemantic.ui.demo.features

import androidx.compose.runtime.Composable
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.Screen
import com.xemantic.ui.demo.common.LinkCard
import com.xemantic.ui.demo.description
import com.xemantic.ui.demo.title

/**
 * The list of the features, each leading to its screen.
 *
 * @param onLocation told the location of the feature chosen.
 */
@Composable
fun FeaturesScreen(
    strings: DemoStrings,
    onLocation: (String) -> Unit
) {
    Screen.Feature.entries.forEach { feature ->
        LinkCard(feature.title(strings), feature.description(strings)) { onLocation(feature.path) }
    }
}
