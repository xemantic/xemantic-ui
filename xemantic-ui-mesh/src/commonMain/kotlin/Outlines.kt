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

package com.xemantic.ui.mesh

import org.openrndr.math.Vector2
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The points of a circle around the middle, the first one of them on the right. */
public fun circle(radius: Double, points: Int = 72): List<Vector2> = List(points) { polar(radius, 360.0 * it / points) }

/** The points of a part of a circle around the [center] between two angles in degrees, both ends included. */
public fun arc(center: Vector2, radius: Double, from: Double, to: Double, points: Int = 16): List<Vector2> =
    List(points + 1) { center + polar(radius, from + (to - from) * it / points) }

/** The point this far from the middle, the [angle] being in degrees, counterclockwise from the right. */
public fun polar(radius: Double, angle: Double): Vector2 =
    Vector2(radius * cos(angle * PI / 180), radius * sin(angle * PI / 180))

/** The outline with its corners rounded, starting this far from each. */
public fun List<Vector2>.rounded(by: Double): List<Vector2> = flatMapIndexed { index, corner ->
    val before = this[(index + size - 1) % size] - corner
    val after = this[(index + 1) % size] - corner
    val turn = before.normalized dot after.normalized
    // it goes on straight, or almost so, as within an arc
    if (turn < -0.95) return@flatMapIndexed listOf(corner)
    val from = corner + before.normalized * minOf(by, before.length * 0.45)
    val to = corner + after.normalized * minOf(by, after.length * 0.45)
    List(7) {
        val part = it / 6.0
        from * ((1 - part) * (1 - part)) + corner * (2 * part * (1 - part)) + to * (part * part)
    }
}
