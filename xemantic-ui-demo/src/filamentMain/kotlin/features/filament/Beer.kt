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
import com.xemantic.ui.mesh.arc
import com.xemantic.ui.mesh.circle
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.frame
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
import org.openrndr.math.transforms.rotateY
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** A beer standing on a card as on a tray, next to the colors and the buttons of a style sheet. */
internal fun beerIllustration() = Illustration(
    model = model {
        group(place = move(y = -1.3)) {
            // the card, its top at the height of 0
            part(slab(5.2, 3.4, 0.16, corner = 0.4), Paper, move(y = -0.08) * Lying)
            group(place = move(1.25, 0.0, -0.35)) { mug() }
            group(place = move(-1.0, 0.0, 0.95)) {
                CHIPS.forEachIndexed { index, color ->
                    group("chip-$index", move(y = 0.04 + 0.055 * index)) {
                        part(slab(0.56, 1.75, 0.05, corner = 0.1), Material(color, roughness = 0.35, varnish = true), move(z = -0.65) * Lying)
                        part(slab(0.34, 0.07, 0.02), Paper, move(0.0, 0.025, -0.02) * Lying)
                    }
                }
                part(slab(0.14, 0.14, 0.1), Gold, move(y = 0.04 + 0.055 * CHIPS.size) * Lying)
            }
            group("button", move(0.75, 0.1, 1.2)) {
                part(slab(1.3, 0.46, 0.2), Violet, Lying)
                part(slab(0.6, 0.07, 0.02), Paper, move(0.1, 0.1) * Lying)
                part(slab(0.13, 0.13, 0.02), Paper, move(-0.36, 0.1) * Lying)
            }
            part(wire(frame(0.78, 0.44, 0.21), thickness = 0.05, closed = true), Violet, move(1.98, 0.03, 1.2) * Lying)
            part(slab(0.4, 0.07, 0.02), Violet, move(1.98, 0.01, 1.2) * Lying)
        }
    },
    camera = { isometric(azimuth = 32 + 18 * sin(it * 0.35), height = 5.2, lift = -0.25) },
    motion = { seconds ->
        buildMap {
            val spread = keyed(seconds, 0.0 to 0.35, 3.0 to 1.0, 6.0 to 1.0, 9.0 to 0.35)
            CHIPS.indices.forEach { put("chip-$it", Matrix44.rotateY(spread * (52 - 24.0 * it))) }
            // pressed for a moment, now and then
            put("button", move(y = -0.09 * maxOf(0.0, sin(seconds * 1.6)).pow(8)))
            repeat(BUBBLES) {
                val way = (it * 0.618 + seconds * (0.16 + 0.05 * (it % 3))).mod(1.0)
                put("bubble-$it", move(0.012 * sin(seconds * 3 + it), 1.75 * way))
            }
        }
    }
)

/** The tones of a palette, as Material Design has them, the darkest one at the bottom. */
private val CHIPS = listOf(0x24155C, 0x5B35C8, 0x8A68E8, 0xB79CFA, 0xE9DDFF)

private const val BUBBLES = 36

/** Bright enough to be seen through the beer. */
internal val Bubble = Material(0xFFF3D0, roughness = 0.2, glow = 1.0, name = "bubble")

private fun ModelBuilder.mug() {
    val foam = Material(0xFFF6E3, roughness = 0.8)
    // the thick bottom of the glass
    part(turned(listOf(Vector2(0.0, 0.16), Vector2(0.8, 0.16), Vector2(0.86, 0.08), Vector2(0.82, 0.0), Vector2(0.0, 0.0)).crisp()), Glass.THICK.material)
    part(turned(listOf(Vector2(0.0, 2.1), Vector2(0.75, 2.1), Vector2(0.75, 0.24), Vector2(0.68, 0.17), Vector2(0.0, 0.17)).crisp()), Glass.BEER.material)
    // cut into flutes
    val flutes = 12
    val outline = List(flutes * 8) {
        val angle = 2 * PI * it / (flutes * 8)
        val radius = 0.85 + 0.055 * cos(flutes * angle).pow(2)
        Vector2(radius * cos(angle), radius * sin(angle))
    }
    part(plate(outline, depth = 2.35, hole = 0.8, bevel = 0.02), Glass.MUG.material, move(y = 1.2) * Lying)
    part(wire(circle(0.85).map { point(it.x, it.y) }, thickness = 0.05, closed = true), Glass.THICK.material, move(y = 2.38) * Lying)
    // the handle, away from the colors
    val handle = buildList {
        addAll(listOf(point(0.82, 1.95), point(1.0, 1.98)))
        arc(0.34, PI / 2, 0.0, points = 10).mapTo(this) { it + point(1.08, 1.64) }
        arc(0.34, 0.0, -PI / 2, points = 10).mapTo(this) { it + point(1.08, 0.86) }
        addAll(listOf(point(1.0, 0.52), point(0.82, 0.55)))
    }
    part(wire(handle, thickness = 0.2), Glass.MUG.material, Matrix44.rotateY(-35.0))
    val bubble = sphere(0.022)
    repeat(BUBBLES) {
        // all over the beer, more of them close to the wall
        val at = polar(0.7 * sqrt((it + 0.5) / BUBBLES), it * 137.5)
        group("bubble-$it", move(at.x, 0.3, at.y)) { part(bubble, Bubble) }
    }
    // the foam, over the edge at some places
    part(turned(listOf(Vector2(0.0, 2.62), Vector2(0.45, 2.6), Vector2(0.74, 2.48), Vector2(0.79, 2.3), Vector2(0.77, 2.08), Vector2(0.0, 2.08))), foam)
    repeat(26) {
        val ring = it % 13
        val outer = it < 13
        val at = polar(if (outer) 0.62 else 0.3, ring * 360.0 / 13 + (if (outer) 0 else 14))
        val size = 0.19 + 0.05 * sin(it * 2.4)
        part(sphere(size), foam, move(at.x, (if (outer) 2.46 else 2.55) + 0.04 * sin(it * 1.7), at.y))
    }
    listOf(62.0 to 0.55, 84.0 to 0.28, 205.0 to 0.4, 330.0 to 0.35).forEach { [angle, length] ->
        val at = polar(0.89, angle)
        part(
            wire(listOf(point(0.0, 2.46), point(0.0, 2.4), point(0.0, 2.4 - length / 2), point(0.0, 2.4 - length)), across = Vector3.UNIT_X) { 0.09 - 0.02 * it },
            foam,
            move(at.x, 0.0, at.y)
        )
        val edge = polar(0.8, angle)
        part(sphere(0.17), foam, move(edge.x, 2.45, edge.y))
    }
}
