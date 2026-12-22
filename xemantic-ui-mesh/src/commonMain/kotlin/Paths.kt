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

import org.openrndr.math.Vector3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The points of a circle, or of the arc of it between two angles in radians, both ends included. */
public fun arc(
    radius: Double,
    from: Double = 0.0,
    to: Double = 2 * PI,
    points: Int = 64
): List<Vector3> = List(points + 1) {
    val angle = from + (to - from) * it / points
    point(radius * cos(angle), radius * sin(angle))
}

/** The points of a rectangle with round corners, without the first one once more at the end. */
public fun frame(width: Double, height: Double, corner: Double): List<Vector3> =
    listOf(1 to 1, -1 to 1, -1 to -1, 1 to -1).flatMapIndexed { quarter, [right, up] ->
        arc(corner, quarter * PI / 2, (quarter + 1) * PI / 2, points = 8).map {
            it + point(right * (width / 2 - corner), up * (height / 2 - corner))
        }
    }

/** The points of a flat spiral from the [inner] radius to the [outer] one. */
public fun spiral(inner: Double, outer: Double, turns: Double, points: Int = 240): List<Vector3> = List(points + 1) {
    val part = it.toDouble() / points
    polar(inner + (outer - inner) * part, 360 * turns * part).let { at -> point(at.x, at.y) }
}
