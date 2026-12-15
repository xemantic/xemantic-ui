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

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * xemantic-ui-tree: what there is of it here, the tree itself being a component of the web only so far.
 */
@Composable
fun TreeScreen() {
    Text(
        "The tree is made of BeerCSS elements only so far: see it at work in the web demo. " +
                "Whether a node is expanded is an Expandable, common code a Compose tree is going to be built on."
    )
}
