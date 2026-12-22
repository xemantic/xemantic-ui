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
import com.xemantic.ui.mesh.columns
import org.openrndr.math.Vector2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.test.Test

class RunningGearTest {

    /** A whole turn of the wheels, clockwise, as they go when the locomotive goes to the right. */
    private val turn = List(360) { ValveGear(-it.toDouble()) }

    private fun List<Double>.isTheSame() = max() - min() < 1e-6

    @Test
    fun `should have each rod as long all the time`() {
        // when
        val lengths = listOf<(ValveGear) -> Vector2>(
            { it.crosshead - it.pin },
            { it.tail - it.eccentric },
            { it.tail - it.trunnion },
            { it.leverTop - it.die },
            { it.leverBottom - it.dropArm },
            { it.leverTop - it.leverBottom },
            { it.valve - it.leverBottom }
        ).map { rod -> turn.map { rod(it).length } }

        // then
        assert(lengths.all { it.isTheSame() })
    }

    @Test
    fun `should have the crosshead and the valve going only to and fro`() {
        assert(turn.map { it.crosshead.y }.isTheSame())
        assert(turn.map { it.valve.y }.isTheSame())
    }

    @Test
    fun `should let the steam in behind the piston before it turns back`() {
        // given
        val middle = turn.map { it.valve.x }.let { (it.max() + it.min()) / 2 }

        // when
        val front = turn.maxBy { it.crosshead.x }
        val back = turn.minBy { it.crosshead.x }

        // then
        // the steam comes from the middle of the valve, so the end it is at is the one which is open
        assert(front.valve.x - middle > 0.02)
        assert(back.valve.x - middle < -0.02)
        // and goes on opening it while the piston is on its way back
        assert(turn[20].valve.x > turn[0].valve.x)
    }

    @Test
    fun `should have all the wheels rolling as far as the locomotive goes`() {
        // given
        val way = 0.4
        fun angle(name: String, at: Double) = runningGear(at).getValue(name).columns.let { atan2(it[1], it[0]) }

        listOf("coupled-0" to COUPLED_RADIUS, "coupled-2" to COUPLED_RADIUS, "bogie-1" to BOGIE_RADIUS, "trailing" to TRAILING_RADIUS)
            .forEach { [wheel, radius] ->
                // when
                val turned = angle(wheel, way) - angle(wheel, 0.0)

                // then
                assert(turned < 0) // clockwise, so to the right
                assert(abs(-turned * radius - way) < 1e-6)
            }
    }

    @Test
    fun `should have the pistons of the two sides a quarter of a turn apart`() {
        // given
        fun crosshead(side: Side, way: Double) = runningGear(way).getValue(side.named("crosshead")).columns[12]
        val quarter = PI / 2 * COUPLED_RADIUS

        // when
        val differences = List(50) { it * 0.13 }.map { crosshead(Side.LEFT, it) - crosshead(Side.RIGHT, it + quarter) }

        // then
        assert(differences.all { abs(it) < 1e-6 })
    }

    @Test
    fun `should have the track the same again after the length of a rail`() {
        // given
        val motion = locomotiveIllustration().motion

        // when
        val track = List(600) { motion(it / 60.0).getValue("track").columns[12] }

        // then
        assert(track.all { it <= 0 && it > -RAIL })
        assert(track.zipWithNext().all { [before, after] -> after < before || after - before > RAIL * 0.9 })
    }

}
