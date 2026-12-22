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
import com.xemantic.ui.filament.FilamentCamera
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.test.Test

class TourTest {

    private val tours = List(20, ::Tour)

    /** How many degrees around what it looks at the camera is. */
    private val FilamentCamera.azimuth get() = atan2(eye.x - target.x, eye.z - target.z) * 180 / PI

    private fun turn(from: Double, to: Double) = abs((to - from + 180).mod(360.0) - 180)

    @Test
    fun `should stop at each feature in every round and never twice in a row`() {
        tours.forEach { tour ->
            // when
            val stops = List(60, tour::stop)

            // then
            assert(stops.chunked(6).all { it.toSet() == Destination.Feature.entries.toSet() })
            assert(stops.zipWithNext().none { [before, after] -> before == after })
        }
    }

    @Test
    fun `should have another order in another tour`() {
        // when
        val orders = tours.map { List(12, it::stop) }

        // then
        assert(orders.distinct().size > 15)
    }

    @Test
    fun `should get away from a feature and then turn to the next one and look at it from its front`() {
        // given
        val tour = tours.first()

        (0 until 12).forEach { index ->
            // when
            val [left, away, turned] = listOf(0.0, LOOK, LOOK + TURN).map { tour.camera(index * STAY + it) }

            // then
            val stop = tour.stop(index + 1)
            val [x, z] = stop.spot
            // it sways a bit all the time
            assert(turn(left.azimuth, away.azimuth) < 10.1)
            assert(turn(turned.azimuth, atan2(x, z) * 180 / PI) < 5.1)
            assert(hypot(turned.target.x - x, turned.target.z - z) < 0.001)
            assert(left.parallelHeight!! < away.parallelHeight!!)
            assert(turned.parallelHeight!! < away.parallelHeight!!)
        }
    }

    @Test
    fun `should never have the camera jump`() {
        tours.take(5).forEach { tour ->
            // when
            val frames = List(60 * 70) { it / 60.0 }
            val cameras = frames.map(tour::camera)

            // then
            assert(cameras.zipWithNext().all { [before, after] -> turn(before.azimuth, after.azimuth) < 3 })
            assert(cameras.zipWithNext().all { [before, after] -> abs(before.parallelHeight!! - after.parallelHeight!!) < 0.1 })
        }
    }

}
