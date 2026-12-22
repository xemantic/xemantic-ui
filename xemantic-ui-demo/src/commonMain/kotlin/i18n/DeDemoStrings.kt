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

val deDemoStrings = DemoStrings(
    Home = "Start",
    Features = "Funktionen",
    Time = "Zeit",
    Navigation = "Navigation",
    Theme = "Design",
    Tree = "Baum",
    Filament = "Filament",
    BeerCSS = "BeerCSS",
    Locomotive = "Lokomotive",
    Settings = "Einstellungen",
    Language = "Sprache",
    `Home description` = "Was xemantic-ui ist, und wohin es von hier aus geht.",
    `Features description` = "Die Funktionen von xemantic-ui, jede davon im Einsatz gezeigt.",
    `Time description` = "Ein Zeitpunkt, in der Zeitzone und in der Sprache des Benutzers angegeben.",
    `Navigation description` = "Eine Leiste oder eine Menüschaltfläche mit Schublade, je nach Breite des Fensters.",
    `Theme description` = "Eine Schaltfläche zum Wechseln zwischen hellem und dunklem Design, wobei die Wahl erhalten bleibt.",
    `Tree description` = "Ein Baum von Knoten, von denen jeder die unter ihm verschachtelten Knoten aufklappt.",
    `Filament description` = "Eine 3D-Szene, gerendert von Google Filament, derselbe Code im Web und mit Compose.",
    `BeerCSS description` = "Woraus die Web-Komponenten bestehen: die Farben des Designs und Elemente in diesen Farben.",
    `Settings description` = "Wie die Demo eingestellt ist: die Sprache, in der sie angezeigt wird.",
    `Introduction on the web` = """
        xemantic-ui ist eine Sammlung von Kotlin-Multiplatform-Komponenten,
        die im Web, wie hier, aus BeerCSS-Elementen
        und auf dem Desktop und unter iOS aus Compose-Komponenten bestehen.
        Diese Demo zeigt, wie sie zusammen verwendet werden.
    """.trimIndent(),
    `Introduction in Compose` = """
        xemantic-ui ist eine Sammlung von Kotlin-Multiplatform-Komponenten,
        die auf dem Desktop und unter iOS, wie hier, aus Compose-Komponenten
        und im Web aus BeerCSS-Elementen bestehen.
        Diese Demo zeigt, wie sie zusammen verwendet werden.
    """.trimIndent(),
    `Open on GitHub` = "Auf GitHub öffnen",
    `Not found` = "Nicht gefunden",
    `There is nothing at` = { "Unter $it gibt es nichts." }
)
