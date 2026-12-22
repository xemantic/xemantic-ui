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
import kotlin.math.abs
import kotlin.test.Test

class CogsTest {

    @Test
    fun `should have the teeth of a cog in the gaps of the one turning it at each angle`() {
        // given
        val teeth = 48
        val own = 10
        val direction = 240.0

        // when
        val angles = List(100) { it * 1.7 }.map { it to meshed(it, teeth, own, direction) }

        // then
        // how far the closest tooth of a cog is from where both meet, as a part of the way from one tooth to the next one
        fun offset(towards: Double, angle: Double, count: Int) = ((towards - angle) * count / 360).mod(1.0)
        assert(angles.all { [angle, turned] ->
            val sum = offset(direction, angle, teeth) + offset(direction + 180, turned, own)
            abs(sum.mod(1.0) - 0.5) < 0.0001
        })
        // the other way round, and as much faster as it has fewer teeth
        val [first, second] = angles
        assert(abs((second.second - first.second) / (second.first - first.first) + teeth / own.toDouble()) < 0.0001)
    }

}
