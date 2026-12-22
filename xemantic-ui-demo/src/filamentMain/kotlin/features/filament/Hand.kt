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

package com.xemantic.ui.demo.features.filament

import com.xemantic.ui.mesh.Mesh
import com.xemantic.ui.mesh.facets
import com.xemantic.ui.mesh.point

/**
 * A hand of a clock, pointing up, or the needle of a compass: its four facets rise towards the axis it turns around,
 * so that one half of it shines while the other one does not.
 */
internal fun hand(length: Double, tail: Double, width: Double, height: Double): Mesh {
    val top = point(0.0, 0.0, height)
    val tip = point(0.0, length)
    val end = point(0.0, -tail)
    val right = point(width / 2, 0.0)
    val left = point(-width / 2, 0.0)
    return facets(
        listOf(right, tip, top), listOf(tip, left, top), listOf(left, end, top), listOf(end, right, top),
        listOf(right, end, left, tip)
    )
}
