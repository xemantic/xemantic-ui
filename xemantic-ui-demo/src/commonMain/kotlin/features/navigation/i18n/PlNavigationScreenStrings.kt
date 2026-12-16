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

val plNavigationScreenStrings = NavigationScreenStrings(
    `On the web` = """
        Nawigacja tego demo jest dodana jednym wywołaniem `navigation(viewModel, scope)`.
        Zmień szerokość okna, żeby zobaczyć obie jej postaci:
        
        ###### Średnie i duże okna
        
        Pasek nawigacji po lewej, z zaznaczonym aktywnym miejscem docelowym.
        Jego przycisk menu rozwija go, pokazując etykietę miejsca docelowego obok jego ikony.
        
        ###### Małe okna, do 600 pikseli szerokości
        
        Górny pasek aplikacji z przyciskiem menu, otwierającym szufladę nawigacji.
        Szuflada zamyka się po wybraniu miejsca docelowego,
        przyciskiem zajmującym miejsce przycisku menu,
        kliknięciem obok niej albo klawiszem Escape.
        
        ###### Jeden dokument
        
        Ekrany tego demo dzielą jeden dokument.
        Router utworzony przez `viewModel.router(routes, scope)` podąża za linkami nawigacji
        oraz za przyciskami wstecz i dalej przeglądarki, bez przeładowywania go,
        i przesuwa `viewModel.destination` do tego, co znajdują tam trasy, a za nim podąża aktywna pozycja.
        Każdy adres nadal można wczytać bezpośrednio: spróbuj odświeżyć tę stronę.
    """.trimIndent()
)
