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
import com.xemantic.ui.mesh.Mesh
import com.xemantic.ui.mesh.ModelBuilder
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.facets
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.turned
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.Vector3
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.rotateZ
import kotlin.random.Random

/** Puts shapes together into a single one. */
internal class Assembly {

    private val positions = mutableListOf<Vector3>()
    private val normals = mutableListOf<Vector3>()
    private val indices = mutableListOf<Int>()

    /** Adds the shape at the [place], which must not mirror it. */
    fun add(shape: Mesh, place: Matrix44 = Matrix44.IDENTITY) {
        val first = positions.size
        shape.positions.mapTo(positions) { (place * it.xyz1).xyz }
        shape.normals.mapTo(normals) { (place * it.xyz0).xyz.normalized }
        shape.indices.mapTo(indices) { first + it }
    }

    fun toMesh() = Mesh(positions, normals, indices)

}

/** Many small things of the same material as a single shape: each part of a model is drawn on its own, which takes time. */
internal fun assembled(build: Assembly.() -> Unit): Mesh = Assembly().apply(build).toMesh()

/** Turns what goes around the vertical axis, as `turned` makes it, to go around the one from the left to the right, its top being there. */
internal val Rolled: Matrix44 = Matrix44.rotateZ(-90.0)

/** A round bar standing upright, its edges taken away by the [bevel]. */
internal fun drum(radius: Double, length: Double, bevel: Double = 0.01, sides: Int = 32): Mesh = turned(
    listOf(
        Vector2(0.0, length / 2), Vector2(radius - bevel, length / 2), Vector2(radius, length / 2 - bevel),
        Vector2(radius, bevel - length / 2), Vector2(radius - bevel, -length / 2), Vector2(0.0, -length / 2)
    ).crisp(),
    sides
)

/**
 * Adds a beam going [from] the left [to] the right, with the same [section] everywhere.
 *
 * @param section seen from the left end, so its `x` is how far to the front it is, and `y` how high.
 */
internal fun ModelBuilder.beam(
    section: List<Vector2>,
    from: Double,
    to: Double,
    material: Material,
    holes: List<List<Vector2>> = emptyList(),
    bevel: Double = 0.01
) {
    fun List<Vector2>.turned() = map { Vector2(-it.x, it.y) }
    part(
        plate(section.turned(), depth = to - from, holes.map { it.turned() }, bevel, dome = 0.05),
        material,
        move(x = (from + to) / 2) * Matrix44.rotateY(90.0)
    )
}

/** The outline of a sheet of metal bent along a [path], seen from its edge. */
internal fun sheet(path: List<Vector2>, thickness: Double): List<Vector2> {
    fun side(by: Double) = path.indices.map {
        val before = if (it > 0) (path[it] - path[it - 1]).normalized else null
        val after = if (it < path.lastIndex) (path[it + 1] - path[it]).normalized else null
        val along = ((before ?: after!!) + (after ?: before!!)).normalized
        // farther away at a bend, so that the sheet is as thick on both sides of it
        path[it] + Vector2(-along.y, along.x) * (by / (along dot (after ?: before!!)))
    }
    return side(thickness / 2) + side(-thickness / 2).reversed()
}

/** The corners of a rectangle between two opposite ones. */
internal fun rectangle(left: Double, bottom: Double, right: Double, top: Double): List<Vector2> =
    listOf(Vector2(left, bottom), Vector2(right, bottom), Vector2(right, top), Vector2(left, top))

/** A broken stone, or a piece of coal, no two of them being the same. */
internal fun lump(random: Random, size: Double): Mesh {
    val tips = List(6) { size * random.nextDouble(0.65, 1.25) }
    fun off() = size * random.nextDouble(-0.3, 0.3)
    val across = listOf(-1, 1).mapIndexed { index, side -> point(side * tips[index], off(), off()) }
    val up = listOf(-1, 1).mapIndexed { index, side -> point(off(), side * tips[2 + index], off()) }
    val deep = listOf(-1, 1).mapIndexed { index, side -> point(off(), off(), side * tips[4 + index]) }
    return facets(
        *List(8) {
            val [x, y, z] = listOf(it and 1, it shr 1 and 1, it shr 2)
            val corners = listOf(across[x], up[y], deep[z])
            if ((x + y + z) % 2 == 1) corners else corners.reversed()
        }.toTypedArray()
    )
}
