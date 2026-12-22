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

package com.xemantic.ui.demo.common

import com.xemantic.ui.filament.FilamentContent
import kotlinx.browser.window
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** The same content, at a single moment for whoever asked the system for less motion. */
fun FilamentContent.unlessStill(): FilamentContent =
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) Still(this) else this

private class Still(private val content: FilamentContent) : FilamentContent by content {

    override fun update(time: Duration) {
        // when the watch is taken apart, and the bulb shines
        content.update(35.seconds)
    }

}
