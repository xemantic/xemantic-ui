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

package com.xemantic.ui.demo.features.navigation.i18n

import com.xemantic.ui.demo.features.navigation.NavigationScreenStrings

val deNavigationScreenStrings = NavigationScreenStrings(
    `On the web` = """
        Die Navigation dieser Demo wird mit einem einzigen Aufruf von `navigation(viewModel, scope)` hinzugefügt.
        Die Breite des Fensters ändern, um ihre beiden Formen zu sehen:
        
        ###### Mittlere und große Fenster
        
        Eine Navigationsleiste links, auf der das aktive Ziel markiert ist.
        Ihre Menüschaltfläche klappt sie aus und zeigt die Beschriftung eines Ziels neben seinem Symbol.
        
        ###### Kleine Fenster, bis zu 600 Pixel breit
        
        Eine obere App-Leiste mit einer Menüschaltfläche, die eine Navigationsschublade öffnet.
        Die Schublade schließt sich, wenn ein Ziel gewählt wird,
        mit der Schaltfläche an der Stelle der Menüschaltfläche,
        mit einem Klick daneben oder mit der Escape-Taste.
        
        ###### Ein einziges Dokument
        
        Die Bildschirme dieser Demo teilen sich ein einziges Dokument.
        Der von `viewModel.router(routes, scope)` erstellte Router folgt den Links der Navigation
        und den Zurück- und Vorwärts-Schaltflächen des Browsers, ohne es neu zu laden,
        und bewegt die `viewModel.destination` zu dem, was die Routen dort finden, dem der aktive Eintrag folgt.
        Jeder Ort lässt sich weiterhin direkt laden: einfach diese Seite neu laden.
    """.trimIndent()
)
