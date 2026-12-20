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

val deBeerCssScreenStrings = BeerCssScreenStrings(
    `On the web` = """
        Jede Web-Komponente von xemantic-ui besteht aus den Elementen von BeerCSS, so wie diese Demo.
        Die Einstellungen von BeerCSS, auf denen alle seine anderen Module aufbauen, bringt `beerCssSettings()` von xemantic-ui-beercss mit:
        die Maße und die Schriften, die Farben des hellen und des dunklen Designs sowie die Klassen dieser Farben.
        Jede Komponente ruft es selbst auf, also muss es nur eine Anwendung tun, die BeerCSS selbst verwendet.
        
        Jedes andere Modul von BeerCSS ist ein Import des Skripts, das es verwendet, wie `elements/button` dieses Bildschirms,
        sodass das Stylesheet einer Anwendung nur die verwendeten Module enthält,
        und das Gradle-Plugin hält sie in der Reihenfolge, in der BeerCSS sie hat.
    """.trimIndent(),
    `Colors and elements` = """
        Die Karten unten haben die Farbklassen, die die Einstellungen mitbringen, jede nach ihrer Klasse benannt,
        und die Schaltflächen stammen aus `elements/button`, in denselben Farben.
        Beim Wechseln des Designs ändern sie sich.
    """.trimIndent()
)
