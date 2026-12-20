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

package com.xemantic.ui.demo.common

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem

/**
 * A drawing of the demo, `src/brand/<name>.svg`, a resource drawn as it is.
 *
 * Written by hand, as the gradle plugin of Compose would generate it: its `Res` class goes to `commonMain`,
 * which is also the code of the web variant, not depending on Compose.
 *
 * @param name the name of the file, without its extension.
 */
@OptIn(InternalResourceApi::class)
fun drawable(name: String) = DrawableResource(
    id = "drawable:$name",
    items = setOf(
        ResourceItem(
            qualifiers = emptySet(),
            // the folder is named after the `packageOfResClass` of the build script
            path = "composeResources/com.xemantic.ui.demo/drawable/$name.svg",
            offset = -1,
            size = -1
        )
    )
)
