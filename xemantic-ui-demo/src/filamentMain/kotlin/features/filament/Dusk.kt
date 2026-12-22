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

import org.openrndr.math.Vector3
import org.openrndr.math.mix
import org.openrndr.math.smoothstep

/**
 * The dusk all the illustrations are in, the sun being over the left shoulder of whoever looks at them.
 * The colors are amounts of red, green and blue light.
 */
internal object Dusk {

    /** Where the sun is seen, of the length of 1. */
    val sun: Vector3 = Vector3(-0.45, 0.75, 0.8).normalized

    val sunColor = Vector3(1.0, 0.96, 0.9)

    /** How much light the sun gives, in lux. */
    const val SUN_INTENSITY = 75_000.0

    /** The color of the hills far away. */
    val farHills = Vector3(0.19, 0.12, 0.38)

    val nearHills = Vector3(0.055, 0.035, 0.14)

    /** The colors of both layers of the clouds. */
    val clouds = listOf(Vector3(1.10, 0.62, 0.76), Vector3(0.62, 0.36, 0.78))

    /** The light coming from everywhere, and what is added to it from the top. */
    val ambient = Vector3(0.62, 0.60, 0.70)
    val above = Vector3(0.20, 0.20, 0.26)

    /** The color right above, the one below it, and the one above the hills. */
    private val zenith = Vector3(0.10, 0.09, 0.42)
    private val middle = Vector3(0.42, 0.26, 0.74)
    private val horizon = Vector3(0.95, 0.40, 0.42)

    /** What is added around the sun: the light itself is what draws its disk on what is glossy. */
    private val halo = Vector3(5.0, 4.4, 3.6)

    /** The color of what is right below. */
    private val land = Vector3(0.15, 0.10, 0.32)

    /** How much light comes from the [direction], of the length of 1, when there are neither clouds nor hills. */
    fun sky(direction: Vector3): Vector3 {
        val height = direction.y
        return mix(
            mix(horizon, middle, smoothstep(0.0, 0.3, height)),
            zenith,
            smoothstep(0.15, 0.95, height)
        ) + halo * smoothstep(0.89, 0.99, direction dot sun)
    }

    /** The color of what is below the hills: the closer, the brighter, as what is looked at from above would reflect nothing but the dark otherwise. */
    fun land(height: Double): Vector3 = mix(nearHills, land, smoothstep(0.1, 0.95, -height))

}
