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

package com.xemantic.ui.demo.features.time.i18n

import com.xemantic.ui.demo.features.time.TimeScreenStrings

val deTimeScreenStrings = TimeScreenStrings(
    `On the web` = """
        Jede Zelle ist ein `<time>`-Element, hinzugefügt von `time(instant)`,
        das den Zeitpunkt in der Zeitzone dieses Browsers angibt.
        Der Mauszeiger über einer Zelle zeigt den Zeitpunkt selbst, in UTC,
        der auch ihr `datetime`-Attribut ist.
    """.trimIndent()
)
