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
package com.xemantic.ui.demo.i18n

import com.xemantic.ui.demo.DemoStrings

val plDemoStrings = DemoStrings(
    Home = "Strona główna",
    Features = "Funkcje",
    Time = "Czas",
    Navigation = "Nawigacja",
    Theme = "Motyw",
    Tree = "Drzewo",
    Filament = "Filament",
    BeerCSS = "BeerCSS",
    Locomotive = "Lokomotywa",
    Settings = "Ustawienia",
    Language = "Język",
    `Home description` = "Czym jest xemantic-ui i dokąd można stąd pójść.",
    `Features description` = "Funkcje xemantic-ui, każda pokazana w działaniu.",
    `Time description` = "Chwila podana w strefie czasowej i w języku użytkownika.",
    `Navigation description` = "Pasek boczny albo przycisk menu z szufladą, zależnie od szerokości okna.",
    `Theme description` = "Przycisk przełączający między jasnym a ciemnym motywem, z zapamiętaniem wyboru.",
    `Tree description` = "Drzewo węzłów, z których każdy rozwija węzły w nim zagnieżdżone.",
    `Filament description` = "Scena 3D renderowana przez Google Filament, ten sam kod w przeglądarce i w Compose.",
    `BeerCSS description` = "To, z czego zbudowane są komponenty w przeglądarce: kolory motywu i elementy w tych kolorach.",
    `Settings description` = "Ustawienia demo: język, w którym jest wyświetlane.",
    `Introduction on the web` = """
        xemantic-ui to zestaw wieloplatformowych komponentów Kotlina,
        zbudowanych z elementów BeerCSS w przeglądarce, tak jak tutaj,
        oraz z komponentów Compose na komputerze i na iOS.
        To demo pokazuje, jak używać ich razem.
    """.trimIndent(),
    `Introduction in Compose` = """
        xemantic-ui to zestaw wieloplatformowych komponentów Kotlina,
        zbudowanych z komponentów Compose na komputerze i na iOS, tak jak tutaj,
        oraz z elementów BeerCSS w przeglądarce.
        To demo pokazuje, jak używać ich razem.
    """.trimIndent(),
    `Open on GitHub` = "Otwórz na GitHubie",
    `Not found` = "Nie znaleziono",
    `There is nothing at` = { "Pod adresem $it nic nie ma." }
)
