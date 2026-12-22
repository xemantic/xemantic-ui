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
import com.xemantic.ui.mesh.circle
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.facets
import com.xemantic.ui.mesh.model
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.polar
import com.xemantic.ui.mesh.slab
import com.xemantic.ui.mesh.sphere
import com.xemantic.ui.mesh.turned
import com.xemantic.ui.mesh.wire
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.Vector3
import org.openrndr.math.mix
import org.openrndr.math.smoothstep
import org.openrndr.math.transforms.rotateX
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.rotateZ
import org.openrndr.math.transforms.scale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** A compass on a map, and a pin going from place to place on it. */
internal fun compassIllustration() = Illustration(
    model = model {
        group(place = move(y = -0.75)) {
            map()
            group(place = move(-0.95, 0.2, -0.05)) { compass() }
            group("pin", move(y = 0.12)) {
                // its tip is where it is
                val drop = List(20) {
                    val angle = PI * 0.62 * it / 19
                    Vector2(0.36 * sin(angle), 1.0 + 0.36 * cos(angle))
                } + Vector2(0.0, 0.0)
                part(turned(drop), Violet)
                part(slab(0.3, 0.3, 0.8), Paper, move(y = 1.0))
            }
            group("shadow", move(y = 0.115)) { part(slab(0.2, 0.2, 0.01), Material(0x24155C, alpha = 0.35), Lying) }
        }
    },
    camera = { isometric(azimuth = 30 + 18 * sin(it * 0.3), height = 5.7, lift = 0.05) },
    motion = { seconds ->
        val step = seconds / PACE
        val stop = floor(step).toInt()
        val way = smoothstep(0.55, 1.0, step - stop)
        val from = Places[stop % Places.size]
        val to = Places[(stop + 1) % Places.size]
        val at = move(mix(from.x, to.x, way), 0.0, mix(from.y, to.y, way))
        // the needle is never quite at rest
        val needle = 9 * sin(seconds * 0.9) + 4 * sin(seconds * 2.3) + 14 * sin(2 * PI * way) * (1 - way)
        mapOf(
            "pin" to at * move(y = 0.8 * sin(PI * way)) * Matrix44.rotateY(180 * way),
            "shadow" to at,
            "needle" to Matrix44.rotateZ(needle)
        )
    }
)

/** How many seconds the pin takes from a place to the next one. */
private const val PACE = 2.6

/** Where the pin stops, `x` to the right, and `y` to the front. */
private val Places = listOf(Vector2(1.0, 1.25), Vector2(1.75, 0.15), Vector2(1.15, -1.2), Vector2(2.35, -0.85), Vector2(2.3, 1.1))

private fun ModelBuilder.map() {
    // four pages, folded up and down
    val width = 1.45
    val rise = 0.14
    fun height(x: Double): Double {
        val page = (x / width + 2).coerceIn(0.0, 4.0)
        val part = page - floor(page)
        return rise * if (floor(page).toInt() % 2 == 0) part else 1 - part
    }
    repeat(4) {
        val left = (it - 2) * width
        val [start, end] = if (it % 2 == 0) 0.0 to rise else rise to 0.0
        fun corner(right: Boolean, z: Double, down: Double) = point(if (right) left + width else left, (if (right) end else start) - down, z)
        val depth = 0.05
        val front = 1.95
        part(
            facets(
                listOf(corner(false, front, 0.0), corner(true, front, 0.0), corner(true, -front, 0.0), corner(false, -front, 0.0)),
                listOf(corner(false, front, depth), corner(true, front, depth), corner(true, front, 0.0), corner(false, front, 0.0)),
                listOf(corner(true, -front, depth), corner(false, -front, depth), corner(false, -front, 0.0), corner(true, -front, 0.0)),
                listOf(corner(true, front, depth), corner(true, -front, depth), corner(true, -front, 0.0), corner(true, front, 0.0)),
                listOf(corner(false, -front, depth), corner(false, front, depth), corner(false, front, 0.0), corner(false, -front, 0.0)),
                listOf(corner(false, -front, depth), corner(true, -front, depth), corner(true, front, depth), corner(false, front, depth))
            ),
            Paper
        )
    }
    // a river, and the roads
    fun line(thickness: Double, material: Material, z: (x: Double) -> Double) = part(
        wire(List(59) { ((it - 29) * 0.1).let { x -> point(x, height(x), z(x)) } }, thickness, across = Vector3.UNIT_Y),
        material
    )
    line(0.14, Material(0x8FB4FF, roughness = 0.15, varnish = true)) { 0.75 * sin(it * 1.1 + 0.6) + 0.2 * it }
    line(0.05, Lavender) { -1.2 + 0.25 * sin(it * 1.9) }
    line(0.05, Lavender) { 1.35 + 0.2 * sin(it * 1.4 + 1) }
    // the way of the pin
    val dot = sphere(0.045)
    Places.indices.forEach { index ->
        val from = Places[index]
        val to = Places[(index + 1) % Places.size]
        val dots = ((to - from).length / 0.17).toInt()
        repeat(dots) {
            val at = mix(from, to, (it + 0.5) / dots)
            part(dot, Violet, move(at.x, height(at.x) + 0.02, at.y))
        }
        part(slab(0.24, 0.24, 0.05), Gold, move(from.x, height(from.x) + 0.03, from.y) * Lying)
    }
}

private fun ModelBuilder.compass() {
    val radius = 1.2
    val bowl = listOf(
        Vector2(radius - 0.1, 0.42), Vector2(radius - 0.02, 0.45), Vector2(radius + 0.06, 0.42), Vector2(radius + 0.1, 0.3),
        Vector2(radius + 0.06, 0.08), Vector2(radius - 0.1, 0.0), Vector2(0.0, 0.0)
    )
    part(turned(bowl.crisp(), sides = 96), Gold)
    part(turned(listOf(Vector2(radius - 0.12, 0.2), Vector2(radius - 0.1, 0.2), Vector2(radius - 0.1, 0.42)).reversed(), sides = 96), Brass)
    // all there is on the dial, seen from above
    group(place = move(y = 0.2) * Lying) {
        part(plate(circle(radius - 0.08, points = 96), depth = 0.03, bevel = 0.0), Material(0xF7F1E3, roughness = 0.5))
        val degrees = box(0.06, 0.012, 0.01)
        val tens = box(0.1, 0.022, 0.012)
        repeat(72) { part(if (it % 6 == 0) tens else degrees, Night, Matrix44.rotateZ(5.0 * it) * move(x = if (it % 6 == 0) 1.03 else 1.05, z = 0.017)) }
        part(plate(circle(0.7), depth = 0.012, hole = 0.68, bevel = 0.002), Gold, move(z = 0.018))
        // the rose of the winds
        val between = hand(length = 0.5, tail = 0.0001, width = 0.2, height = 0.05)
        val main = hand(length = 0.68, tail = 0.0001, width = 0.22, height = 0.07)
        repeat(4) {
            part(between, Lilac, move(z = 0.016) * Matrix44.rotateZ(90.0 * it + 45))
            part(main, Violet, move(z = 0.018) * Matrix44.rotateZ(90.0 * it))
        }
        letters.forEachIndexed { index, letter ->
            val at = polar(0.84, 90 - 90.0 * index)
            part(wire(letter.map { it * 0.2 }, thickness = 0.034), if (index == 0) Red else Night, move(at, 0.02))
        }
        part(turned(listOf(Vector2(0.0, 0.12), Vector2(0.05, 0.1), Vector2(0.07, 0.0))), Brass, Facing)
        group("needle", move(z = 0.12)) {
            part(hand(length = 0.88, tail = 0.0001, width = 0.16, height = 0.035), Red)
            part(hand(length = 0.88, tail = 0.0001, width = 0.16, height = 0.035), Silver, Matrix44.rotateZ(180.0))
            part(slab(0.12, 0.12, 0.08), Gold, move(z = 0.02))
        }
    }
    part(turned(List(9) { (it / 8.0).let { part -> Vector2((radius - 0.08) * part, 0.39 + 0.05 * (1 - part * part)) } }, sides = 64), Glass.CRYSTAL.material)
    // the ring to hold it by
    part(wire(circle(0.2, points = 40).map { point(it.x, it.y) }, thickness = 0.06, closed = true), Gold, move(-radius - 0.26, 0.24) * Lying)
    // the lid, its hinge at the back
    part(wire(listOf(point(-0.3, 0.0), point(0.3, 0.0)), thickness = 0.12, across = Vector3.UNIT_Z), Gold, move(0.0, 0.44, -radius - 0.08))
    group(place = move(0.0, 0.46, -radius - 0.08) * Matrix44.rotateX(-68.0) * move(z = radius + 0.08)) {
        val lid = listOf(
            Vector2(0.0, 0.1), Vector2(radius - 0.1, 0.1), Vector2(radius + 0.04, 0.06), Vector2(radius + 0.08, 0.0),
            Vector2(radius - 0.02, 0.0), Vector2(radius - 0.06, 0.04), Vector2(0.0, 0.04)
        )
        part(turned(lid.crisp(), sides = 96), Gold)
        part(plate(circle(radius - 0.14, points = 96), depth = 0.02, bevel = 0.004, dome = 0.3), Silver, move(y = 0.03) * Matrix44.rotateX(90.0))
    }
}

private val Red = Material(0xE0263C, roughness = 0.25, varnish = true)

/** The letters of north, east, south and west, each a line drawn at once, of the height of 1. */
private val letters = listOf(
    listOf(point(-0.35, -0.5), point(-0.35, 0.5), point(0.35, -0.5), point(0.35, 0.5)),
    listOf(point(0.35, 0.5), point(-0.3, 0.5), point(-0.3, 0.0), point(0.2, 0.0), point(-0.3, 0.0), point(-0.3, -0.5), point(0.35, -0.5)),
    listOf(
        point(0.3, 0.35), point(0.15, 0.48), point(-0.12, 0.48), point(-0.3, 0.3), point(-0.2, 0.08),
        point(0.2, -0.08), point(0.3, -0.3), point(0.12, -0.48), point(-0.15, -0.48), point(-0.3, -0.35)
    ),
    listOf(point(-0.5, 0.5), point(-0.25, -0.5), point(0.0, 0.3), point(0.25, -0.5), point(0.5, 0.5))
)
