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

import com.xemantic.ui.demo.Destination
import com.xemantic.ui.filament.FilamentCamera
import org.openrndr.math.Vector2
import org.openrndr.math.mix
import org.openrndr.math.smoothstep
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/** How many seconds pass from the camera leaving a thing until it leaves the next one. */
internal const val STAY = 10.0

/** How many of them it takes to get away from it. */
private const val LEAVE = 2.4

/** When it begins to turn to the next one, all of them being seen until then. */
internal const val LOOK = 3.4

/** How many seconds it takes to turn to it. */
internal const val TURN = 2.6

/** How far the camera is from what it looks at, in meters. */
internal const val DISTANCE = 30.0

/** How much is seen from the bottom to the top of the view with all of the things in it, and with one of them, in meters. */
private const val WIDE = 13.0
private const val CLOSE = 7.4

/**
 * The way of the camera around the home scene: it turns to one of the things, gets closer to it, and stays for a while,
 * until it gets away again, and all of them are seen, before it turns to the next one.
 *
 * Where it is follows from the time alone, so any moment can be asked for.
 *
 * @param seed another one is another tour.
 */
internal class Tour(private val seed: Int) {

    private val features = Destination.Feature.entries

    /** All the features in a random order, in another one each [round], never beginning with the last one of the round before. */
    private fun order(round: Int): List<Destination.Feature> {
        val order = shuffled(round)
        // the first two trading places leave the last one where it is, so the round before needs no such care
        return if (round > 0 && order.first() == shuffled(round - 1).last()) listOf(order[1], order[0]) + order.drop(2) else order
    }

    private fun shuffled(round: Int) = features.shuffled(Random(seed + round))

    /** What the camera turns to, one after another, the first one being there from the beginning. */
    fun stop(index: Int): Destination.Feature = order(index / features.size)[index % features.size]

    /** Where the scene is looked at from after so many [seconds]. */
    fun camera(seconds: Double): FilamentCamera {
        val index = index(seconds)
        val time = seconds - index * STAY
        val from = stop(index)
        val to = stop(index + 1)
        val away = smoothstep(0.0, LEAVE, time)
        val turned = smoothstep(LOOK, LOOK + TURN, time)
        // it is either getting away from the one, or closer to the other
        val closeness = 1 - away + turned
        val at = from.spot * (1 - away) + to.spot * turned
        // the shorter way around
        val turn = (to.side - from.side + 180).mod(360.0) - 180
        return isometric(
            // never quite still
            azimuth = from.side + turn * turned + 5 * sin(seconds * 0.35),
            elevation = 25 + 2 * sin(seconds * 0.13),
            height = mix(WIDE, CLOSE, closeness),
            lift = mix(GROUND + 1.0, GROUND + 1.9, closeness),
            distance = DISTANCE,
            x = at.x,
            z = at.y
        )
    }

    private fun index(seconds: Double) = floor(seconds / STAY).toInt()

}

/** The middle of the square the feature stands on. */
internal val Destination.Feature.spot: Vector2
    get() = Vector2(square.first * SQUARE, square.second * SQUARE)

/** From where around the scene the front of the feature is seen, in degrees: the light bulb in the middle has none. */
private val Destination.Feature.side: Double
    get() = atan2(spot.x, spot.y) * 180 / PI
