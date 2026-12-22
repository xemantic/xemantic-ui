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

val plFilamentScreenStrings = FilamentScreenStrings(
    `On the web` = """
        Każda ilustracja to model 3D, wyliczony we wspólnym kodzie i renderowany przez Google Filament, za pomocą WebGL 2,
        razem ze wszystkimi innymi w jednym kontekście WebGL, i kopiowany na własny element canvas dodany przez `filamentView(scope) { engine, scene -> … }`.
        To, co pokazuje, to `FilamentContent`: wariant tego demo w Compose renderuje tę samą klasę przez `FilamentView`.
        
        Filament to około 3 MB WebAssembly, wczytywane, gdy pokazywana jest pierwsza scena,
        a silnik jest zwalniany po opuszczeniu tego ekranu.
    """.trimIndent()
)
