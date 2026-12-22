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

/**
 * The outline of a cog, one of its teeth pointing to the right.
 *
 * @param radius where the teeth of it and of the one it turns meet.
 */
public fun cog(teeth: Int, radius: Double): List<Vector2> {
    val module = 2 * radius / teeth
    val root = radius - 1.15 * module
    val tip = radius + 0.85 * module
    return List(teeth) { tooth ->
        listOf(-0.36 to root, -0.24 to root, -0.2 to radius, -0.09 to tip, 0.09 to tip, 0.2 to radius, 0.24 to root, 0.36 to root)
            .map { [part, distance] -> polar(distance, 360.0 * (tooth + part) / teeth) }
    }.flatten()
}

/**
 * The angle of a cog turned by another one, in degrees, the teeth of the one being in the gaps of the other.
 *
 * @param angle of the one turning it, of so many [teeth].
 * @param own how many teeth it has itself.
 * @param direction where it is, seen from the one turning it, in degrees.
 */
public fun meshed(angle: Double, teeth: Int, own: Int, direction: Double): Double =
    direction + 180 - (180 - (direction - angle) * teeth) / own
