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
import com.xemantic.ui.filament.Point
import com.xemantic.ui.mesh.Material
import com.xemantic.ui.mesh.ModelBuilder
import com.xemantic.ui.mesh.wire
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector3
import org.openrndr.math.mix
import org.openrndr.math.smoothstep
import org.openrndr.math.transforms.rotateX
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * A feature told by a thing standing in the light, where `src/brand/feature_….svg` tells it by a drawing.
 *
 * @param model the thing, see [model].
 * @param camera where it is looked at from after so many seconds.
 * @param motion where the groups of the model are after so many seconds, by their names, each within its place in the model.
 *   Whatever is not told stays there.
 * @param lamp what of the model gives light to all that is around it, `null` where nothing does.
 */
internal class Illustration(
    val model: ByteArray,
    val camera: (seconds: Double) -> FilamentCamera = { isometric(azimuth = 35 + 20 * sin(it * 0.35)) },
    val lamp: Lamp? = null,
    val motion: (seconds: Double) -> Map<String, Matrix44>
)

/**
 * A light in the middle of a model, shining to all the sides.
 *
 * @param group what of the model it moves with: nothing there casts a shadow, being too close to the light.
 * @param at where it is within the [group].
 * @param color of its light, as in a style sheet.
 * @param intensity how strong it is, in candelas: many more than a real one has, as the dusk of the scenes is also far too bright.
 * @param brightness how much of it there is after so many seconds, from 0 to 1.
 */
internal class Lamp(
    val group: String,
    val at: Vector3,
    val color: Int,
    val intensity: Double,
    val brightness: (seconds: Double) -> Double
)

/** The illustration of a feature. */
internal val Destination.Feature.illustration: Illustration
    get() = when (this) {
        Destination.Feature.BEERCSS -> beerIllustration()
        Destination.Feature.NAVIGATION -> compassIllustration()
        Destination.Feature.THEME -> orreryIllustration()
        Destination.Feature.TREE -> mobileIllustration()
        Destination.Feature.TIME -> watchIllustration()
        Destination.Feature.FILAMENT -> bulbIllustration()
    }

/**
 * A camera looking at the middle of the model in parallel, as an isometric drawing does.
 *
 * @param azimuth how far around the model it is, in degrees, to the right of its front.
 * @param elevation how far above, in degrees: the one of an isometric drawing by default, where each axis is as long as the others.
 * @param height how much of the model is seen from the bottom to the top of the view, in meters.
 * @param distance how far away it is: nothing gets smaller with it, but all of the model has to be behind the near plane.
 * @param lift how much higher than the middle of the model the camera looks at, in meters.
 * @param x how far to the right of the middle it looks at, and [z] how far to the front.
 */
internal fun isometric(
    azimuth: Double,
    elevation: Double = 35.264,
    height: Double = 4.7,
    lift: Double = 0.0,
    distance: Double = 14.0,
    x: Double = 0.0,
    z: Double = 0.0
): FilamentCamera {
    val around = azimuth * PI / 180
    val above = elevation * PI / 180
    return FilamentCamera(
        eye = Point(
            x = (x + distance * sin(around) * cos(above)).toFloat(),
            y = (distance * sin(above) + lift).toFloat(),
            z = (z + distance * cos(around) * cos(above)).toFloat()
        ),
        target = Point(x.toFloat(), lift.toFloat(), z.toFloat()),
        // the sky is seen as if it was on the near plane: the closer that one, the more of the sky there is
        near = height * 0.55,
        far = 2 * distance,
        parallelHeight = height
    )
}

internal val Paper = Material(0xFFFFFF, roughness = 0.5)
internal val Lavender = Material(0xCDB9F5, roughness = 0.4)
internal val Lilac = Material(0x9A7FE0, roughness = 0.35)
internal val Violet = Material(0x5B35C8, roughness = 0.3, varnish = true)
internal val Night = Material(0x24155C, roughness = 0.35, varnish = true)

// polished, so that the sky is seen in them
internal val Gold = Material(0xFFC44D, roughness = 0.14, metallic = 1.0)
internal val Silver = Material(0xE4E4EC, roughness = 0.1, metallic = 1.0)

// and brushed ones
internal val Brass = Material(0xE8B04A, roughness = 0.32, metallic = 1.0)
internal val Steel = Material(0xD5D6DE, roughness = 0.34, metallic = 1.0)
internal val BlueSteel = Material(0x3148D8, roughness = 0.22, metallic = 1.0)

internal val Ruby = Material(0xD0104C, roughness = 0.08, glow = 0.12, varnish = true)

/** Turns what goes around the vertical axis, as `turned` makes it, to face whoever looks at it. */
internal val Facing: Matrix44 = Matrix44.rotateX(90.0)

/** Turns what faces whoever looks at it to lie on its back, seen from above. */
internal val Lying: Matrix44 = Matrix44.rotateX(-90.0)

/** Adds a rod between two points. */
internal fun ModelBuilder.rod(from: Vector3, to: Vector3, thickness: Double, material: Material) {
    val along = (to - from).normalized
    part(wire(listOf(from, to), thickness, across = if (abs(along.z) > 0.9) Vector3.UNIT_X else Vector3.UNIT_Z), material)
}

/** Goes from value to value, each to be reached at its second, slowing down there, and over again after the last one. */
internal fun keyed(seconds: Double, vararg keys: Pair<Double, Double>): Double {
    val now = seconds.mod(keys.last().first)
    val next = keys.indexOfFirst { it.first > now }
    val [start, from] = keys[next - 1]
    val [end, to] = keys[next]
    return mix(from, to, smoothstep(start, end, now))
}
