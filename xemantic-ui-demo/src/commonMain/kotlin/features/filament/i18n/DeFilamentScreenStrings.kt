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

val deFilamentScreenStrings = FilamentScreenStrings(
    `On the web` = """
        Jede Illustration ist ein 3D-Modell, berechnet in gemeinsamem Code und von Google Filament mit WebGL 2 gerendert,
        zusammen mit allen anderen in einem einzigen WebGL-Kontext, und in einen eigenen Canvas kopiert, hinzugefügt von `filamentView(scope) { engine, scene -> … }`.
        Was er zeigt, ist ein `FilamentContent`: Die Compose-Variante dieser Demo rendert dieselbe Klasse mit `FilamentView`.
        
        Filament ist ein WebAssembly von etwa 3 MB, das geladen wird, wenn die erste Szene gezeigt wird,
        und die Engine wird beim Verlassen dieser Seite wieder freigegeben.
    """.trimIndent()
)
