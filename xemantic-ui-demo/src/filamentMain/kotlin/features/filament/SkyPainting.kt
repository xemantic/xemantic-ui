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

import com.xemantic.ui.mesh.Bytes
import org.openrndr.math.Vector3
import org.openrndr.math.mix
import org.openrndr.math.smoothstep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * What a part of the sky is drawn with: triangles seen from the middle, all of them within a ball around it.
 *
 * @param directions where each of the vertices is seen, of the length of 1.
 * @param opacities how much of what is behind each of them it hides, from 0 to 1.
 */
internal class SkyShape(
    val directions: List<Vector3>,
    val opacities: List<Double>,
    val indices: List<Int>
) {

    /** The places of the vertices, of three numbers of 32 bits each. */
    fun positions(): ByteArray =
        Bytes().apply { directions.forEach { vector(it * 10.0) } }.toByteArray()

    /**
     * The colors of the vertices, of four numbers of 32 bits each: multiplied by the opacity, as Filament has it,
     * or what has a soft edge would shine there.
     */
    fun colors(color: (Vector3) -> Vector3): ByteArray = Bytes().apply {
        directions.forEachIndexed { index, direction ->
            val hidden = opacities[index]
            vector(color(direction) * hidden)
            float(hidden)
        }
    }.toByteArray()

}

/** Rows of vertices going all the way around, [at] telling how high each one is, from -1 to 1, and how opaque. */
private fun belt(rows: Int, sectors: Int, at: (row: Int, angle: Double) -> Pair<Double, Double>): SkyShape {
    val points = List(rows * sectors) {
        val angle = 2 * PI * (it % sectors) / sectors
        val [height, opacity] = at(it / sectors, angle)
        val distance = sqrt((1 - height * height).coerceAtLeast(0.0))
        Vector3(distance * sin(angle), height, distance * cos(angle)) to opacity
    }
    return SkyShape(points.map { it.first }, points.map { it.second }, beltIndices(rows, sectors))
}

private fun beltIndices(rows: Int, sectors: Int): List<Int> = List(rows - 1) { it * sectors }.flatMap { below ->
    List(sectors) { it }.flatMap { sector ->
        val next = (sector + 1) % sectors
        val above = below + sectors
        listOf(below + sector, below + next, above + sector, above + sector, below + next, above + next)
    }
}

/** All there is above the hills, and a bit below their tops. */
internal fun skyBackdrop(): SkyShape = belt(rows = 33, sectors = 72) { row, _ ->
    // from 10 degrees below the horizon to right above, the closer to the horizon the closer to each other
    sin((-10 + 100 * (row / 32.0).pow(1.4)) * PI / 180) to 1.0
}

/** Half of how wide the edge of a hill is: more than a pixel, or it would have steps. */
private const val EDGE = 0.012

private fun hills(top: (angle: Double) -> Double) = belt(rows = 3, sectors = 360) { row, angle ->
    when (row) {
        0 -> top(angle) + EDGE to 0.0
        1 -> top(angle) - EDGE to 1.0
        else -> -0.16 to 1.0
    }
}

// two ranges of hills, one behind another: the angles are whole numbers of waves, so they go all the way around

internal fun farHills(): SkyShape = hills { -0.02 + 0.022 * sin(5 * it + 0.4) + 0.012 * sin(13 * it) + 0.005 * sin(29 * it) }

internal fun nearHills(): SkyShape = hills { -0.075 + 0.020 * sin(4 * it + 2.0) + 0.012 * sin(11 * it + 1.0) }

/** What is below the hills. */
internal fun land(): SkyShape = belt(rows = 15, sectors = 48) { row, _ -> sin((-8.5 - 81.5 * row / 14) * PI / 180) to 1.0 }

/** White pixels, as opaque as the clouds are dense there, going over to the opposite edge: the texture is repeated. */
internal fun paintClouds(side: Int): ByteArray {
    val pixels = ByteArray(side * side * 4) { -1 }
    repeat(side * side) { index ->
        val density = cloudDensity((index % side) / side.toDouble(), (index / side) / side.toDouble())
        pixels[index * 4 + 3] = (density * 255).roundToInt().toByte()
    }
    return pixels
}

/** How dense the clouds are, from 0 to 1, at a point of the texture, both [x] and [y] of which go from 0 to 1, and over again. */
internal fun cloudDensity(x: Double, y: Double): Double {
    var noise = 0.0
    var cells = 4
    var amount = 0.5
    repeat(5) {
        noise += amount * noise(x * cells, y * cells, cells)
        cells *= 2
        amount /= 2
    }
    return smoothstep(0.50, 0.70, noise)
}

/** A smooth surface through a random value, from 0 to 1, at each whole [x] and [y], repeated after so many [cells]. */
private fun noise(x: Double, y: Double, cells: Int): Double {
    val column = x.toInt()
    val row = y.toInt()
    fun value(right: Int, down: Int): Double {
        var hash = ((column + right) % cells) * 374761393 + ((row + down) % cells) * 668265263 + cells * 974711
        hash = (hash xor (hash ushr 13)) * 1274126177
        return ((hash xor (hash ushr 16)) and 0xffff) / 65535.0
    }
    val right = smoothstep(0.0, 1.0, x - column)
    return mix(
        mix(value(0, 0), value(1, 0), right),
        mix(value(0, 1), value(1, 1), right),
        smoothstep(0.0, 1.0, y - row)
    )
}

/**
 * The vertices of a [cloudDome], each a position, a place on the texture and a color, and the [indices] of its triangles, of 16 bits.
 */
internal class CloudDome(
    val vertices: ByteArray,
    val indices: ByteArray
) {

    val vertexCount: Int get() = vertices.size / STRIDE

    val indexCount: Int get() = indices.size / 2

    companion object {

        /** How many bytes a vertex takes. */
        const val STRIDE = (3 + 2 + 4) * 4

    }

}

/** The half of a ball above the horizon, with the clouds of a flat layer on it, fading into the haze above the hills. */
internal fun cloudDome(): CloudDome {
    val rings = 40
    val sectors = 64
    val vertices = Bytes()
    val indices = Bytes()
    for (ring in 0..rings) {
        // the closer to the horizon, the closer to each other, as the clouds get smaller there
        val height = (ring / rings.toDouble()).let { it * it }
        val distance = sqrt(1 - height * height)
        repeat(sectors) { sector ->
            val angle = 2 * PI * sector / sectors
            val x = distance * sin(angle)
            val z = distance * cos(angle)
            vertices.vector(Vector3(x, height, z) * 10.0)
            // not as far as the horizon is, where they would be too small to be seen
            vertices.float(x / (height + 0.22))
            vertices.float(z / (height + 0.22))
            repeat(3) { vertices.float(1.0) }
            vertices.float(smoothstep(0.02, 0.2, height))
        }
    }
    beltIndices(rings + 1, sectors).forEach(indices::short)
    return CloudDome(vertices.toByteArray(), indices.toByteArray())
}
