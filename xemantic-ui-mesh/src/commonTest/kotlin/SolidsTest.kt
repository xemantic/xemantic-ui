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

import com.xemantic.kotlin.test.assert
import org.openrndr.math.Vector2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test

class SolidsTest {

    @Test
    fun `should have the triangles of each shape turned to the outside of it`() {
        // given
        val shapes = listOf(
            slab(4.0, 2.0, 0.3, corner = 0.4),
            slab(2.0, 2.0, 0.3),
            sphere(1.0),
            wire(arc(1.0).dropLast(1), thickness = 0.2, closed = true),
            wire(listOf(point(0.0, 0.0), point(0.0, 2.0)), thickness = 0.2),
            wire(List(240) { point(sin(it * PI / 120), cos(it * PI / 120), sin(it * PI / 40) / 3) }, thickness = 0.2, closed = true),
            wire(spiral(0.1, 1.0, turns = 3.0), thickness = 0.05),
            wire(frame(2.0, 1.0, corner = 0.2), thickness = 0.1, closed = true),
            plate(cog(teeth = 12, radius = 1.0), depth = 0.2, hole = 0.4),
            plate(listOf(Vector2(1.0, 0.0), Vector2(0.0, 1.0), Vector2(-1.0, -1.0)).rounded(0.2), depth = 0.2),
            plate(circle(1.0), depth = 0.2, holes = listOf(circle(0.2).map { it + polar(0.5, 90.0) }, circle(0.2)), bevel = 0.02),
            box(1.0, 2.0, 3.0),
            turned(listOf(Vector2(0.0, 1.0), Vector2(1.0, 1.0), Vector2(1.0, 0.0), Vector2(0.0, 0.0)).crisp()),
            turned(listOf(Vector2(0.0, 1.0), Vector2(1.0, 1.0), Vector2(1.0, 0.0), Vector2(0.0, 0.0)))
        )

        shapes.forEach { shape ->
            // when
            val triangles = shape.indices.chunked(3)

            // then
            assert(shape.positions.size == shape.normals.size)
            assert(shape.normals.all { abs(it.length - 1) < 0.001 })
            assert(triangles.all { [first, second, third] ->
                val start = shape.positions[first]
                val outside = (shape.positions[second] - start) cross (shape.positions[third] - start)
                outside dot (shape.normals[first] + shape.normals[second] + shape.normals[third]) > 0
            })
        }
    }

}
