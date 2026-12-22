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
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertFailsWith

class PlateTest {

    private val square = listOf(Vector2(-1.0, -1.0), Vector2(1.0, -1.0), Vector2(1.0, 1.0), Vector2(-1.0, 1.0))

    private fun square(size: Double, at: Vector2 = Vector2.ZERO) = square.map { it * (size / 2) + at }

    /** The triangles of the front, without the edges taken away. */
    private fun Mesh.front(depth: Double) = indices.chunked(3)
        .map { corners -> corners.map(positions::get) }
        .filter { corners -> corners.all { abs(it.z - depth / 2) < 1e-9 } }

    private fun Mesh.frontArea(depth: Double) =
        front(depth).sumOf { [first, second, third] -> ((second - first) cross (third - first)).length / 2 }

    @Test
    fun `should leave the holes out of the face of a plate`() {
        // when
        val plate = plate(square(4.0), depth = 0.2, holes = listOf(square(1.0, Vector2(1.0, 1.0)), square(1.0, Vector2(-1.0, 0.5))), bevel = 0.0)

        // then
        assert(abs(plate.frontArea(0.2) - 14) < 1e-9)
    }

    @Test
    fun `should cut out an outline with parts not seen from its middle`() {
        // given
        val letter = listOf(0 to 0, 3 to 0, 3 to 3, 2 to 3, 2 to 1, 1 to 1, 1 to 3, 0 to 3).map { [x, y] -> Vector2(x.toDouble(), y.toDouble()) }

        // when
        val plate = plate(letter, depth = 0.2, bevel = 0.0)

        // then
        assert(abs(plate.frontArea(0.2) - 7) < 1e-9)
    }

    @Test
    fun `should cut out the same plate whichever way round the outline and the holes are told`() {
        // when
        val areas = listOf(square(4.0), square(4.0).reversed()).flatMap { outline ->
            listOf(square(1.0), square(1.0).reversed()).map { hole ->
                plate(outline, depth = 0.2, holes = listOf(hole), bevel = 0.0).frontArea(0.2)
            }
        }

        // then
        assert(areas.all { abs(it - 15) < 1e-9 })
    }

    @Test
    fun `should make the holes wider where the edges are taken away`() {
        // when
        val plate = plate(circle(2.0), depth = 0.2, hole = 1.0, bevel = 0.05)

        // then
        val distances = plate.front(0.2).flatten().map { it.xy.length }
        assert(abs(distances.min() - 1.05) < 1e-9)
        assert(abs(distances.max() - 1.95) < 1e-9)
    }

    @Test
    fun `should refuse holes which cross each other or the outline`() {
        listOf(
            listOf(square(1.0), square(1.0, Vector2(0.5, 0.5))),
            listOf(square(1.0, Vector2(2.0, 0.0))),
            listOf(square(1.0, Vector2(5.0, 0.0)))
        ).forEach { holes ->
            // when
            val error = assertFailsWith<IllegalArgumentException> { plate(square(4.0), depth = 0.2, holes = holes) }

            // then
            assert("cross" in error.message!!)
        }
    }

    @Test
    fun `should make an outline wider or narrower whichever way round it is told`() {
        // when
        val widths = listOf(circle(1.0), circle(1.0).reversed()).flatMap { outline ->
            listOf(0.1, -0.1).map { outline.grown(it).maxOf { at -> at.length } }
        }

        // then
        assert(widths.zip(listOf(1.1, 0.9, 1.1, 0.9)).all { [width, expected] -> abs(width - expected) < 1e-9 })
    }

}
