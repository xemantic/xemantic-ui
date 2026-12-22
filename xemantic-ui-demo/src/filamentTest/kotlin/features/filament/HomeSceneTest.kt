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
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.mesh.columns
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.round
import kotlin.test.Test

class HomeSceneTest {

    @Test
    fun `should have each thing standing with its front to the camera when the camera is next to it`() {
        // given
        val features = Destination.Feature.entries - Destination.Feature.FILAMENT

        features.forEach { feature ->
            // when
            val illustration = feature.illustration
            val place = feature.place(illustration).columns

            // then
            val own = illustration.camera(0.0).eye.let { atan2(it.x, it.z) * 180 / PI }
            val turned = atan2(place[8], place[10]) * 180 / PI
            val outwards = atan2(place[12], place[14]) * 180 / PI
            val off = (turned + own - outwards + 180).mod(360.0) - 180
            assert(abs(off) < 0.001)
        }
    }

    @Test
    fun `should have each thing in the middle of a square of its own`() {
        // when
        val places = Destination.Feature.entries.map { it.place(it.illustration).columns }

        // then
        val squares = places.map { listOf(it[12] / SQUARE, it[14] / SQUARE) }
        assert(squares.flatten().all { abs(it - round(it)) < 0.001 })
        assert(squares.distinct().size == squares.size)
    }

}
