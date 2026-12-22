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

import com.xemantic.ui.mesh.Material
import com.xemantic.ui.mesh.ModelBuilder
import com.xemantic.ui.mesh.box
import com.xemantic.ui.mesh.move
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.transforms.rotateY
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

private const val SLEEPERS = 12

/** How long a rail is, in meters, after which all of the track is the same again. */
internal const val RAIL = 0.65 * SLEEPERS

/** How many rails there are to each side: more than are seen, so the track has no end. */
private const val RAILS = 5

/** How high the rails are, their top being where the wheels stand. */
private const val RAIL_HEIGHT = 0.17

private val Wood = Material(0x5B4232, roughness = 0.85)
private val Shade = Material(0x5A5761, roughness = 1.0)
private val Granite = Material(0x77747D, roughness = 0.9)

/** What stays the same wherever the train is: the rails, and what is seen of the bed between its stones. */
internal fun ModelBuilder.ballast() {
    val from = MIDDLE_OF_TRACK - RAILS * RAIL
    val to = MIDDLE_OF_TRACK + RAILS * RAIL
    listOf(-1, 1).forEach { side ->
        val profile = listOf(
            -0.07 to -RAIL_HEIGHT, 0.07 to -RAIL_HEIGHT, 0.07 to -0.15, 0.012 to -0.13, 0.012 to -0.05, 0.036 to -0.035, 0.036 to 0.0,
            -0.036 to 0.0, -0.036 to -0.035, -0.012 to -0.05, -0.012 to -0.13, -0.07 to -0.15
        )
        beam(profile.map { [z, y] -> Vector2(side * WHEELS + z, y) }, from, to, Steel, bevel = 0.004)
    }
    beam(listOf(Vector2(-2.5, -0.8), Vector2(2.5, -0.8), Vector2(1.75, -0.29), Vector2(-1.75, -0.29)), from, to, Shade, bevel = 0.0)
}

/** What passes by beneath the train. */
internal fun ModelBuilder.track() {
    val panel = Panel(stones = 1900)
    // one more ahead, where the track comes from
    (-RAILS..RAILS).forEach { panel(panel, move(MIDDLE_OF_TRACK + it * RAIL)) }
}

private fun ModelBuilder.panel(panel: Panel, place: Matrix44) = group(place = place) {
    part(panel.stones, Granite)
    part(panel.sleepers, Wood)
    part(panel.iron, Iron)
}

/** What there is along a single rail. */
private class Panel(stones: Int) {

    val sleepers = assembled {
        repeat(SLEEPERS) { add(box(0.25, 0.14, 2.6), move((it + 0.5) * RAIL / SLEEPERS, -RAIL_HEIGHT - 0.07)) }
    }

    val iron = assembled {
        repeat(SLEEPERS) { sleeper ->
            val at = move(x = (sleeper + 0.5) * RAIL / SLEEPERS)
            listOf(-WHEELS, WHEELS).forEach { z ->
                // what holds the rail
                add(box(0.17, 0.03, 0.36), at * move(0.0, -0.155, z))
                listOf(-0.12, 0.12).forEach { add(drum(0.022, 0.08, bevel = 0.004, sides = 6), at * move(0.0, -0.12, z + it)) }
            }
        }
        // two rails bolted together
        listOf(-WHEELS, WHEELS).forEach { z -> add(box(0.5, 0.075, 0.07), move(0.0, -0.09, z)) }
    }

    val stones = Random(10194).let { random ->
        assembled {
            repeat(stones) {
                // most of them where they are seen: on the slopes, and not between the rails
                val side = if (random.nextBoolean()) 1 else -1
                val z = side * 2.4 * sqrt(random.nextDouble())
                val down = maxOf(0.0, abs(z) - 1.75) / 0.75 * 0.51
                add(
                    lump(random, random.nextDouble(0.055, 0.105)),
                    move(random.nextDouble(RAIL), -0.27 - down, z) * Matrix44.rotateY(random.nextDouble(360.0))
                )
            }
        }
    }

}

private const val MIDDLE_OF_TRACK = -3.3
