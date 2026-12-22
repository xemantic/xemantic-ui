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
import com.xemantic.ui.mesh.model
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.slab
import com.xemantic.ui.mesh.sphere
import com.xemantic.ui.mesh.wire
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector3
import org.openrndr.math.transforms.rotateY
import kotlin.math.abs
import kotlin.math.sin

/** A tree of nodes, each hanging from the one it belongs to: a mobile, its arms balanced, turning in the draught. */
internal fun mobileIllustration() = Illustration(
    model = model {
        group(place = move(-0.1, 1.85)) {
            // it goes on to the ceiling
            rod(point(0.0, 0.0), point(0.0, 12.0), WIRE, Steel)
            hang(Tree, "arm")
        }
    },
    camera = { isometric(azimuth = 20 + 16 * sin(it * 0.3), elevation = 22 + 6 * sin(it * 0.23)) },
    motion = { seconds ->
        Tree.arms("arm").withIndex().associate { [index, name] ->
            // the smaller, the easier it turns
            val depth = name.count { it == '-' }
            name to Matrix44.rotateY((9 + 13 * depth) * sin(seconds * (0.45 + 0.13 * depth) + index * 1.9))
        }
    }
)

private const val WIRE = 0.028

/** What hangs in a mobile. */
private sealed interface Hanging {
    val drop: Double
}

/** A disk, without anything below it. */
private class Leaf(override val drop: Double, val size: Double, val material: Material) : Hanging

/** An arm hanging from its middle, or from where it is balanced, with other things hanging from it. */
private class Arm(override val drop: Double, vararg val load: Pair<Double, Hanging>) : Hanging {

    /** The names of this arm, and of all below it. */
    fun arms(name: String): List<String> =
        listOf(name) + load.flatMapIndexed { index, [_, it] -> if (it is Arm) it.arms("$name-$index") else emptyList() }

}

private val Orange = Material(0xFF8A3D, roughness = 0.3, varnish = true)
private val Pearl = Material(0xF3EDFF, roughness = 0.25, varnish = true)
private val Plum = Material(0x9A7FE0, roughness = 0.25, varnish = true)

private val Tree = Arm(
    drop = 0.35,
    -2.15 to Arm(
        drop = 0.75,
        -0.85 to Leaf(drop = 0.45, size = 0.62, Pearl),
        0.75 to Arm(
            drop = 0.7,
            -0.5 to Leaf(drop = 0.4, size = 0.46, Orange),
            0.55 to Leaf(drop = 0.6, size = 0.4, Plum)
        )
    ),
    1.75 to Arm(
        drop = 0.55,
        -0.95 to Arm(
            drop = 0.8,
            -0.55 to Leaf(drop = 0.5, size = 0.44, Plum),
            0.5 to Leaf(drop = 0.35, size = 0.52, Pearl)
        ),
        1.15 to Leaf(drop = 0.6, size = 0.95, Violet)
    )
)

private fun ModelBuilder.hang(hanging: Hanging, name: String) {
    rod(point(0.0, 0.0), point(0.0, -hanging.drop), WIRE, Steel)
    group(place = move(y = -hanging.drop)) {
        when (hanging) {
            is Leaf -> {
                part(slab(hanging.size, hanging.size, 0.09), hanging.material, move(y = -hanging.size / 2))
                part(sphere(0.045), Gold)
            }
            is Arm -> group(name) {
                part(sphere(0.1), Gold)
                val left = hanging.load.first().first
                val right = hanging.load.last().first
                // bent down by what hangs from it
                part(
                    wire(List(25) { (left + (right - left) * it / 24).let { x -> point(x, sag(x)) } }, thickness = 0.055),
                    Gold
                )
                hanging.load.forEachIndexed { index, [x, load] ->
                    group(place = move(x, sag(x))) { hang(load, "$name-$index") }
                }
            }
        }
    }
}

private fun sag(x: Double) = -0.07 * abs(x) * abs(x)
