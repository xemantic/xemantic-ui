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
import org.openrndr.shape.FillRule
import org.openrndr.shape.triangulate
import kotlin.math.abs

/**
 * A flat plate cut out along an [outline], with the [holes] cut out of it, the front facing whoever looks at it.
 *
 * The outline may be of any shape not crossing itself, told in either direction, and so may each of the holes,
 * all of them being within the outline, and none touching another one.
 *
 * @param bevel how much of the edges, the ones of the holes included, is taken away at the front and at the back,
 *   which makes them catch the light.
 * @param dome how much the faces reflect as if they were not flat, but bulged: a flat one is of a single color when seen in parallel.
 * @throws IllegalArgumentException if the outline and the holes, wider by the [bevel], cross themselves or each other.
 */
public fun plate(
    outline: List<Vector2>,
    depth: Double,
    holes: List<List<Vector2>> = emptyList(),
    bevel: Double = depth * 0.15,
    dome: Double = 0.12
): Mesh {
    val positions = mutableListOf<Vector3>()
    val normals = mutableListOf<Vector3>()
    val indices = mutableListOf<Int>()
    // what is outside a hole is the plate, so it is told the other way round
    val edges = listOf(Edge(outline.turning(1))) + holes.map { Edge(it.turning(-1)) }

    fun vertex(at: Vector2, z: Double, normal: Vector3): Int {
        positions += Vector3(at.x, at.y, z)
        normals += normal.normalized
        return positions.lastIndex
    }

    val rims = edges.map { it.inset(bevel) }
    val points = rims.flatten()
    val face = triangulate(rims, FillRule.ODD)
    // crossing lines get no triangles of their own, but wrong ones
    val area = rims.sumOf { it.area }
    val covered = face.chunked(3).sumOf { corners -> corners.map(points::get).area }
    require(rims.first().area > 0 && rims.drop(1).all { it.area < 0 } && abs(covered - area) <= area * 1e-6) {
        "The outline of a plate and its holes must not cross themselves or each other, once the bevel is taken away"
    }

    val center = Vector2(points.minOf { it.x } + points.maxOf { it.x }, points.minOf { it.y } + points.maxOf { it.y }) / 2.0
    val size = points.maxOf { (it - center).length }
    listOf(1.0, -1.0).forEach { side ->
        val first = positions.size
        points.forEach { at ->
            val bulge = (at - center) * (dome / size)
            vertex(at, side * depth / 2, Vector3(bulge.x, bulge.y, side))
        }
        (if (side > 0) face else face.reversed()).mapTo(indices) { first + it }
    }

    edges.forEach { edge ->
        edge.sides.indices.forEach { side ->
            val next = (side + 1) % edge.sides.size
            val from = edge.smooth(side, (side + edge.sides.size - 1) % edge.sides.size)
            val to = edge.smooth(side, next)
            fun strip(top: Double, bottom: Double, topInset: Double, bottomInset: Double, facing: Double) {
                fun corner(index: Int, inset: Double, z: Double, normal: Vector2) =
                    vertex(edge.inset(index, inset), z, Vector3(normal.x, normal.y, facing))
                val corners = listOf(
                    corner(side, bottomInset, bottom, from), corner(next, bottomInset, bottom, to),
                    corner(next, topInset, top, to), corner(side, topInset, top, from)
                )
                listOf(0, 1, 2, 0, 2, 3).mapTo(indices) { corners[it] }
            }
            val straight = depth / 2 - bevel
            if (bevel > 0) strip(depth / 2, straight, bevel, 0.0, facing = 1.0)
            strip(straight, -straight, 0.0, 0.0, facing = 0.0)
            if (bevel > 0) strip(-straight, -depth / 2, 0.0, bevel, facing = -1.0)
        }
    }
    return Mesh(positions, normals, indices)
}

/**
 * A flat plate cut out along an [outline] around the middle, with a round hole there.
 *
 * @param hole the radius of the hole.
 */
public fun plate(
    outline: List<Vector2>,
    depth: Double,
    hole: Double,
    bevel: Double = depth * 0.15,
    dome: Double = 0.12
): Mesh = plate(outline, depth, listOf(circle(hole)), bevel, dome)

/** The outline this much wider everywhere, or narrower, [by] being negative. */
public fun List<Vector2>.grown(by: Double): List<Vector2> = Edge(turning(1)).inset(-by)

/** How large the outline is, less than 0 if it goes clockwise. */
private val List<Vector2>.area: Double
    get() = indices.sumOf {
        val from = this[it]
        val to = this[(it + 1) % size]
        from.x * to.y - to.x * from.y
    } / 2

/** The outline going counterclockwise, or clockwise, the [direction] being -1, without the points which are there twice. */
private fun List<Vector2>.turning(direction: Int): List<Vector2> {
    val points = filterIndexed { index, it -> (it - this[(index + size - 1) % size]).length > 1e-9 }
    require(points.size > 2) { "An outline must have 3 different points at least" }
    return if (points.area * direction < 0) points.reversed() else points
}

/** What is cut along the [points], with the material on their left. */
private class Edge(private val points: List<Vector2>) {

    /** Perpendicular to each of the sides, away from the material. */
    val sides = points.indices.map {
        val along = (points[(it + 1) % points.size] - points[it]).normalized
        Vector2(along.y, -along.x)
    }

    /** What is between the ones of both sides at each point. */
    private val between = points.indices.map { (sides[(it + points.size - 1) % points.size] + sides[it]).normalized }

    /** The point this far within the material. */
    fun inset(index: Int, by: Double): Vector2 = points[index] - between[index] * by

    fun inset(by: Double): List<Vector2> = points.indices.map { inset(it, by) }

    /** What the end of a side reflects as: it is flat, unless it all but goes on as the [other] one does, as the ones of a circle do. */
    fun smooth(side: Int, other: Int): Vector2 =
        if (sides[side] dot sides[other] > 0.85) (sides[side] + sides[other]).normalized else sides[side]

}
