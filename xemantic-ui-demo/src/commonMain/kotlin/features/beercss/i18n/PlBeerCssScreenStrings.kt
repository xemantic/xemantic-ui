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

package com.xemantic.ui.demo.features.beercss.i18n

import com.xemantic.ui.demo.features.beercss.BeerCssScreenStrings

val plBeerCssScreenStrings = BeerCssScreenStrings(
    `On the web` = """
        Każdy komponent xemantic-ui w przeglądarce jest zbudowany z elementów BeerCSS, tak jak to demo.
        Ustawienia BeerCSS, na których opierają się wszystkie pozostałe jego moduły, wnosi `beerCss(…)` z xemantic-ui-beercss:
        wymiary i czcionki, kolory jasnego i ciemnego motywu oraz klasy tych kolorów.
        Każdy komponent wywołuje je sam, więc musi to zrobić tylko aplikacja, która używa BeerCSS samodzielnie.
        
        Każdy inny moduł BeerCSS jest wnoszony przez wymienienie go tam, tak jak `BeerCss.Elements.Button` tego ekranu,
        więc arkusz stylów aplikacji zawiera tylko używane moduły,
        a wtyczka Gradle zachowuje je w kolejności, w jakiej ma je BeerCSS.
    """.trimIndent(),
    `Colors and elements` = """
        Karty poniżej mają klasy kolorów wniesione przez ustawienia, każda nazwana tak jak jej klasa,
        a przyciski pochodzą z `elements/button`, w tych samych kolorach.
        Wystarczy przełączyć motyw, żeby zobaczyć, jak się zmieniają.
    """.trimIndent()
)
