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

import org.openrndr.math.Vector2
import org.openrndr.math.Vector3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A board standing upright, with round corners, and its edges rounded by the [bevel] as well, which catch the light:
 * with corners as round as it is high it is a pill, and a coin when it is also as wide as high.
 */
public fun slab(
    width: Double,
    height: Double,
    depth: Double,
    corner: Double = minOf(width, height) / 2,
    bevel: Double = minOf(depth / 2, corner) * 0.8
): Mesh {
    val steps = 10 // of each corner
    val rounds = 4 // of each edge
    val outline = List(4 * (steps + 1)) {
        val quarter = it / (steps + 1)
        val angle = (quarter + (it % (steps + 1)).toDouble() / steps) * PI / 2
        val right = if (quarter == 0 || quarter == 3) 1 else -1
        val up = if (quarter < 2) 1 else -1
        point(right * (width / 2 - corner), up * (height / 2 - corner)) to point(cos(angle), sin(angle))
    }
    val rows = 2 * rounds + 3
    return surface(rows, outline.size) { row, column ->
        val [center, outwards] = outline[column % outline.size]
        val front = row <= rounds + 1
        val face = if (front) 1.0 else -1.0
        // the middle of the front, the edge of the front, the edge of the back, the middle of the back
        val step = if (front) row - 1 else rows - 1 - row
        if (step < 0) {
            point(0.0, 0.0, face * depth / 2) to point(0.0, 0.0, face)
        } else {
            val angle = PI / 2 * (1 - step.toDouble() / rounds)
            val edge = center + outwards * (corner - bevel * (1 - cos(angle)))
            point(edge.x, edge.y, face * (depth / 2 - bevel * (1 - sin(angle)))) to
                    point(outwards.x * cos(angle), outwards.y * cos(angle), face * sin(angle))
        }
    }
}

/** A ball around the middle. */
public fun sphere(radius: Double): Mesh = surface(rows = 24, columns = 32) { row, column ->
    val down = PI * row / 24
    val around = 2 * PI * (column % 32) / 32
    val normal = point(sin(down) * cos(around), cos(down), sin(down) * sin(around))
    normal * radius to normal
}

/**
 * What a potter would make: the [profile] turned around the vertical axis,
 * told from the top to the bottom, `x` being how far from the axis it is, and `y` how high.
 */
public fun turned(profile: List<Vector2>, sides: Int = 48): Mesh = surface(rows = profile.lastIndex, columns = sides) { row, column ->
    val around = 2 * PI * (column % sides) / sides
    val down = profile[minOf(row + 1, profile.lastIndex)] - profile[maxOf(row - 1, 0)]
    val normal = Vector2(-down.y, down.x).normalized
    val at = profile[row]
    Vector3(at.x * cos(around), at.y, at.x * sin(around)) to
            Vector3(normal.x * cos(around), normal.y, normal.x * sin(around))
}

/** The same profile with an edge at each of its points between the ends, where it would be smooth otherwise. */
public fun List<Vector2>.crisp(): List<Vector2> =
    flatMapIndexed { index, it -> if (index == 0 || index == lastIndex) listOf(it) else listOf(it, it) }

/** A box with sharp edges around the middle, for what is too small to have round ones. */
public fun box(width: Double, height: Double, depth: Double): Mesh {
    fun corner(x: Int, y: Int, z: Int) = point(x * width / 2, y * height / 2, z * depth / 2)
    return facets(
        listOf(corner(-1, -1, 1), corner(1, -1, 1), corner(1, 1, 1), corner(-1, 1, 1)),
        listOf(corner(1, -1, -1), corner(-1, -1, -1), corner(-1, 1, -1), corner(1, 1, -1)),
        listOf(corner(1, -1, 1), corner(1, -1, -1), corner(1, 1, -1), corner(1, 1, 1)),
        listOf(corner(-1, -1, -1), corner(-1, -1, 1), corner(-1, 1, 1), corner(-1, 1, -1)),
        listOf(corner(-1, 1, 1), corner(1, 1, 1), corner(1, 1, -1), corner(-1, 1, -1)),
        listOf(corner(-1, -1, -1), corner(1, -1, -1), corner(1, -1, 1), corner(-1, -1, 1))
    )
}

/** A body of flat faces, the corners of each going counterclockwise when seen from the outside. */
public fun facets(vararg faces: List<Vector3>): Mesh {
    val positions = mutableListOf<Vector3>()
    val normals = mutableListOf<Vector3>()
    val indices = mutableListOf<Int>()
    faces.forEach { face ->
        val first = positions.size
        val normal = ((face[1] - face[0]) cross (face[2] - face[0])).normalized
        positions += face
        repeat(face.size) { normals += normal }
        for (corner in 1..<face.lastIndex) indices += listOf(first, first + corner, first + corner + 1)
    }
    return Mesh(positions, normals, indices)
}

/**
 * A wire bent along the [path], round at both ends, unless they meet, being [closed].
 *
 * @param radius half of how thick the wire is, at a part of its length from 0 to 1.
 * @param across a direction the wire never goes in.
 */
public fun wire(
    path: List<Vector3>,
    closed: Boolean = false,
    across: Vector3 = Vector3.UNIT_Z,
    radius: (at: Double) -> Double
): Mesh {
    val sides = 20
    val caps = if (closed) 0 else 6
    val last = if (closed) path.size else path.lastIndex
    fun along(index: Int) = if (closed) path[(index + path.size) % path.size] else path[index.coerceIn(0, last)]
    return surface(rows = last + 2 * caps, columns = sides) { row, column ->
        val index = (row - caps).coerceIn(0, last)
        val ahead = (along(index + 1) - along(index - 1)).normalized
        val side = (ahead cross across).normalized
        val around = 2 * PI * (column % sides) / sides
        val outwards = side * cos(around) + (side cross ahead) * sin(around)
        // over the round end, from its tip to where the wire begins, and the same way back
        val over = when {
            row < caps -> -PI / 2 * (caps - row) / caps
            row > last + caps -> PI / 2 * (row - last - caps) / caps
            else -> 0.0
        }
        val normal = outwards * cos(over) + ahead * sin(over)
        along(index) + normal * radius(index.toDouble() / last) to normal
    }
}

/** A wire of the same thickness everywhere. */
public fun wire(
    path: List<Vector3>,
    thickness: Double,
    closed: Boolean = false,
    across: Vector3 = Vector3.UNIT_Z
): Mesh = wire(path, closed, across) { thickness / 2 }
