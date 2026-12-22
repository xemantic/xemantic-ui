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

package com.xemantic.ui.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem
import org.jetbrains.compose.resources.vectorResource

/**
 * The icon called [name] among the [Material Symbols](https://fonts.google.com/icons), like `dark_mode`:
 * what the font of the icons is to the web variant, so that common code names an icon once for both.
 *
 * ```kotlin
 * Navigation(
 *     viewModel = viewModel,
 *     items = items,
 *     icon = { icon, selected -> Icon(materialSymbol(icon, outlined = !selected), contentDescription = null) }
 * ) {
 *     // the screen of the destination
 * }
 * ```
 *
 * It knows the icons listed in the build script of the application, `xemanticUi { icons = listOf(…) }`:
 * the `com.xemantic.ui` gradle plugin downloads each as a pair of vector drawables into the resources of the application,
 * see its `GenerateMaterialSymbolDrawables` task. Any other name fails the composition with a
 * `MissingResourceException` telling the file it looked for.
 * An icon pointing in the direction of the text, like `arrow_back`, is mirrored where the text goes from the right to the left.
 *
 * @param name the name of the icon, the same as on the web.
 * @param outlined whether the icon is the outlined one, as the font has it by default, or the filled one,
 *   which Material 3 wants for what is selected. An icon made of lines alone looks the same either way.
 */
@Composable
public fun materialSymbol(
    name: String,
    outlined: Boolean = true
): ImageVector = vectorResource(drawable(if (outlined) name else "${name}_filled"))

/**
 * Written by hand, as the gradle plugin of Compose would generate it: its `Res` class goes to `commonMain`,
 * which is also the code of the web variant, not depending on Compose.
 */
@OptIn(InternalResourceApi::class)
private fun drawable(name: String) = DrawableResource(
    id = "drawable:$name",
    items = setOf(
        ResourceItem(
            qualifiers = emptySet(),
            // the same in every application, whatever its `packageOfResClass`: where GenerateMaterialSymbolDrawables writes to
            path = "composeResources/com.xemantic.ui.icon/drawable/$name.xml",
            offset = -1,
            size = -1
        )
    )
)
