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

package com.xemantic.ui.demo.features.filament.i18n

import com.xemantic.ui.demo.features.filament.FilamentScreenStrings

val enFilamentScreenStrings = FilamentScreenStrings(
    `On the web` = """
        Each illustration is a 3D model, worked out in common code, and rendered by Google Filament, with WebGL 2,
        together with all the others in a single WebGL context, and copied to a canvas of its own, added by `filamentView(scope) { engine, scene -> … }`.
        What it shows is a `FilamentContent`: the Compose variant of this demo renders the very same class with `FilamentView`.
        
        Filament is a WebAssembly of some 3 MB, loaded when the first scene is shown,
        and the engine is destroyed when this screen is left.
    """.trimIndent()
)
