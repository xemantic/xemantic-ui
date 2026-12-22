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

package com.xemantic.ui.gradle

import org.gradle.api.provider.ListProperty

/**
 * What an application tells once, for all of its variants:
 *
 * ```kotlin
 * xemanticUi {
 *     icons = listOf("menu", "dark_mode", "light_mode")
 * }
 * ```
 */
public abstract class XemanticUiExtension {

    /**
     * The names of the icons in use, as listed on [Material Symbols](https://fonts.google.com/icons), like `dark_mode`:
     * the glyphs of the font of the web variant, see [GenerateMaterialSymbols],
     * and the drawables of the Compose one, see [GenerateMaterialSymbolDrawables].
     * The icons of the components in use are to be listed as well.
     */
    public abstract val icons: ListProperty<String>

}
