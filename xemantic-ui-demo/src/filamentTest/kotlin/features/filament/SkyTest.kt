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

import com.xemantic.kotlin.test.assert
import org.openrndr.math.Vector3
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test

class SkyTest {

    private fun around(height: Double) = List(72) {
        val angle = 2 * PI * it / 72
        Vector3(sin(angle), height, cos(angle)).normalized
    }

    private val Vector3.brightness get() = (x + y + z) / 3

    @Test
    fun `should be brighter than the land in each direction at dusk`() {
        // when
        val sky = around(height = 0.1).map { Dusk.sky(it).brightness }
        val land = Dusk.land(-0.3).brightness

        // then
        assert(sky.min() > 2 * land)
    }

    @Test
    fun `should have each part of the sky made of triangles between its vertices`() {
        // when
        val shapes = listOf(skyBackdrop(), farHills(), nearHills(), land())

        // then
        shapes.forEach { shape ->
            assert(shape.opacities.size == shape.directions.size)
            assert(shape.indices.size % 3 == 0)
            assert(shape.indices.max() == shape.directions.lastIndex)
            assert(shape.directions.all { abs(it.length - 1) < 0.001 })
            assert(shape.positions().size == shape.directions.size * 3 * 4)
            assert(shape.colors { Vector3.ONE }.size == shape.directions.size * 4 * 4)
        }
    }

    @Test
    fun `should have clouds in some places only and the same ones where their texture is repeated`() {
        // given
        val steps = List(64) { it / 64.0 }

        // when
        val densities = steps.flatMap { x -> steps.map { y -> cloudDensity(x, y) } }

        // then
        assert(densities.count { it < 0.1 } > densities.size / 5)
        assert(densities.count { it > 0.5 } > densities.size / 10)
        assert(steps.all { abs(cloudDensity(it, 0.0) - cloudDensity(it, 0.99999)) < 0.01 })
        assert(steps.all { abs(cloudDensity(0.0, it) - cloudDensity(0.99999, it)) < 0.01 })
    }

    @Test
    fun `should have a dome of clouds with each triangle between its vertices`() {
        // when
        val dome = cloudDome()

        // then
        val indices = dome.indices.toList().chunked(2) { [low, high] -> (low.toInt() and 0xff) or ((high.toInt() and 0xff) shl 8) }
        assert(dome.vertices.size == dome.vertexCount * CloudDome.STRIDE)
        assert(indices.size == dome.indexCount)
        assert(indices.max() == dome.vertexCount - 1)
    }

    @Test
    fun `should give an amount of light from everywhere also from right above and below`() {
        // given
        val directions = listOf(-0.7, 0.0, 0.7).flatMap(::around) + Vector3.UNIT_Y + -Vector3.UNIT_Y

        // when
        val lights = directions.map(Dusk::sky) + Dusk.land(-0.5)

        // then
        assert(lights.all { light -> listOf(light.x, light.y, light.z).all { it.isFinite() && it > 0 } })
    }

}
