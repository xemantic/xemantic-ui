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

/** A surface of triangles, three of the [indices] each, counterclockwise when seen from the outside. */
public class Mesh(
    public val positions: List<Vector3>,
    public val normals: List<Vector3>,
    public val indices: List<Int>
)

/**
 * A surface stretched over a grid of points, each given with its normal by [at].
 * The last row, and the last column, is the first one once more where the surface is closed.
 */
internal fun surface(
    rows: Int,
    columns: Int,
    at: (row: Int, column: Int) -> Pair<Vector3, Vector3>
): Mesh {
    val points = List((rows + 1) * (columns + 1)) { at(it / (columns + 1), it % (columns + 1)) }
    val indices = mutableListOf<Int>()
    fun triangle(first: Int, second: Int, third: Int) {
        val start = points[first].first
        val outside = (points[second].first - start) cross (points[third].first - start)
        // many points are one, like the ones of the pole of a sphere: no triangle is there
        if (outside.length < 1e-9) return
        val seen = outside dot (points[first].second + points[second].second + points[third].second) > 0
        indices += if (seen) listOf(first, second, third) else listOf(first, third, second)
    }
    for (row in 0..<rows) {
        for (column in 0..<columns) {
            val here = row * (columns + 1) + column
            val next = here + columns + 1
            triangle(here, next, here + 1)
            triangle(next, next + 1, here + 1)
        }
    }
    return Mesh(points.map { it.first }, points.map { it.second }, indices)
}
