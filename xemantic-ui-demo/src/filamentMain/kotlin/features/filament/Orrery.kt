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
import com.xemantic.ui.mesh.arc
import com.xemantic.ui.mesh.box
import com.xemantic.ui.mesh.circle
import com.xemantic.ui.mesh.cog
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.facets
import com.xemantic.ui.mesh.meshed
import com.xemantic.ui.mesh.model
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.slab
import com.xemantic.ui.mesh.sphere
import com.xemantic.ui.mesh.turned
import com.xemantic.ui.mesh.wire
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.Vector3
import org.openrndr.math.transforms.rotateX
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.rotateZ
import org.openrndr.math.transforms.scale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The day and the night: the Earth going around the Sun, and the Moon around the Earth, on the arms of a clockwork. */
internal fun orreryIllustration() = Illustration(
    model = model {
        group(place = move(y = -1.55)) {
            foot()
            part(sphere(0.52), Material(0xFF9416, roughness = 0.5, glow = 0.7), move(y = SUN_HEIGHT))
            part(plate(cog(48, 0.5), depth = 0.07, hole = 0.1), Gold, move(y = 0.62) * Lying)
            group("mercury", move(y = 1.05)) {
                rod(point(0.0, 0.0), point(0.95, 0.0), 0.05, Brass)
                rod(point(0.95, 0.0), point(0.95, SUN_HEIGHT - 1.05), 0.04, Brass)
                part(sphere(0.13), Material(0xE79A6B, roughness = 0.45), move(0.95, SUN_HEIGHT - 1.05))
                part(plate(circle(0.12, points = 32), depth = 0.1), Gold, Lying)
            }
            group("earth", move(y = 0.62)) {
                // two bars holding the wheels between them
                listOf(-0.09, 0.09).forEach { part(slab(2.2, 0.16, 0.035, corner = 0.08), Brass, move(0.95, it) * Lying) }
                group("idler", move(x = 0.75)) { arborOf(24, 0.25) }
                group("earth-wheel", move(x = 1.25)) { arborOf(24, 0.25) }
                group("moon-wheel", move(x = EARTH_DISTANCE)) { arborOf(38, 0.396) }
                rod(point(EARTH_DISTANCE, 0.0), point(EARTH_DISTANCE, SUN_HEIGHT - 0.62), 0.06, Steel)
                group(place = move(EARTH_DISTANCE, SUN_HEIGHT - 0.62)) {
                    earth()
                    group("moon") {
                        part(plate(circle(0.1, points = 32), depth = 0.07), Gold, move(y = -0.62) * Lying)
                        rod(point(0.0, -0.62), point(0.68, -0.62), 0.04, Brass)
                        rod(point(0.68, -0.62), point(0.68, 0.1), 0.03, Brass)
                        part(sphere(0.13), Material(0xF1EEE6, roughness = 0.7), move(0.68, 0.1))
                    }
                }
            }
        }
    },
    camera = { isometric(azimuth = 25 + 25 * sin(it * 0.3), elevation = 30 + 6 * sin(it * 0.21), height = 5.0, lift = -0.4) },
    motion = { seconds ->
        val year = 18 * seconds
        // the wheel in the middle stands still, so an arm going around it turns the next ones
        val idler = 180 - (180 - (0 + year) * 48) / 24
        val earthWheel = meshed(idler, 24, 24, 0.0)
        mapOf(
            "mercury" to Matrix44.rotateY(year * 2.6 + 140),
            "earth" to Matrix44.rotateY(year),
            "idler" to Matrix44.rotateY(idler),
            "earth-wheel" to Matrix44.rotateY(earthWheel),
            "moon-wheel" to Matrix44.rotateY(meshed(earthWheel, 24, 38, 0.0)),
            "moon" to Matrix44.rotateY(year * 3.5)
        )
    }
)

private const val SUN_HEIGHT = 1.75

/** Where the wheels of the arm end. */
private const val EARTH_DISTANCE = 1.896

private fun ModelBuilder.arborOf(teeth: Int, radius: Double) {
    part(plate(cog(teeth, radius), depth = 0.05, hole = radius * 0.62, bevel = 0.008), Gold, Lying)
    part(plate(circle(0.05, points = 24), depth = 0.26), Steel, Lying)
    repeat(4) { part(box(radius * 0.64, 0.035, 0.04), Gold, Matrix44.rotateY(90.0 * it) * move(x = radius * 0.32)) }
}

/** The light half of it is always where the Sun is, to the left, as it does not turn on its arm. */
private fun ModelBuilder.earth() {
    val radius = 0.4
    fun half(material: Material, side: Double) = part(
        turned(List(17) { (PI / 2 * it / 16).let { angle -> Vector2(radius * sin(angle), radius * cos(angle)) } } + Vector2(0.0, 0.0), sides = 48),
        material,
        Matrix44.rotateZ(side * 90)
    )
    half(Material(0x9FC4FF, roughness = 0.3, varnish = true), side = 1.0)
    half(Material(0x170C44, roughness = 0.3, varnish = true), side = -1.0)
    // clouds on the one, and the lights of the cities on the other
    val cloud = sphere(0.07)
    listOf(-0.6 to 0.4, 0.5 to 0.7, 0.1 to -0.2, -0.2 to -0.9, 0.9 to -0.1, -0.9 to 0.0).forEach { [up, around] ->
        val at = Vector3(-cos(up) * cos(around), sin(up), cos(up) * sin(around)) * (radius - 0.012)
        part(cloud, Paper, move(at.x, at.y, at.z) * Matrix44.scale(0.6, 0.5, 1.6))
    }
    val light = sphere(0.014)
    repeat(46) {
        val up = 1.1 * sin(it * 2.7)
        val around = 1.25 * sin(it * 4.1 + 1)
        val at = Vector3(cos(up) * cos(around), sin(up), cos(up) * sin(around)) * radius
        part(light, Material(0xFFC95C, glow = 2.0), move(at.x, at.y, at.z))
    }
}

private fun ModelBuilder.foot() {
    val wood = Material(0x3A1F6E, roughness = 0.3, varnish = true)
    part(
        turned(listOf(Vector2(0.0, 0.16), Vector2(2.0, 0.16), Vector2(2.06, 0.1), Vector2(2.1, 0.02), Vector2(2.1, -0.1), Vector2(0.0, -0.1)).crisp(), sides = 96),
        wood
    )
    // one half of the year is light, the other one dark
    listOf(0.0 to Paper, 180.0 to Night).forEach { [start, material] ->
        val outline = arc(Vector2.ZERO, 1.85, start, start + 180, points = 48) + arc(Vector2.ZERO, 1.45, start + 180, start, points = 48)
        part(band(outline), material, move(y = 0.175) * Lying)
    }
    listOf(1.87, 1.43).forEach { radius ->
        part(wire(circle(radius, points = 96).map { point(it.x, it.y) }, thickness = 0.035, closed = true), Gold, move(y = 0.18) * Lying)
    }
    val month = box(0.4, 0.02, 0.02)
    repeat(12) { part(month, Gold, move(y = 0.19) * Matrix44.rotateY(30.0 * it) * move(x = 1.65) * Lying) }
    part(
        turned(
            listOf(
                Vector2(0.0, 1.3), Vector2(0.06, 1.3), Vector2(0.06, 0.8), Vector2(0.11, 0.78), Vector2(0.11, 0.5), Vector2(0.2, 0.46),
                Vector2(0.2, 0.4), Vector2(0.12, 0.34), Vector2(0.16, 0.24), Vector2(0.4, 0.18), Vector2(0.44, 0.12)
            )
        ),
        Gold
    )
}

/** Half of a ring lying flat, given by its outer side and then its inner one, as many points each. */
private fun band(outline: List<Vector2>): Mesh {
    val count = outline.size / 2
    fun at(index: Int, z: Double) = outline[index].let { point(it.x, it.y, z) }
    return facets(
        *List(count - 1) { listOf(at(it, 0.0), at(it + 1, 0.0), at(2 * count - 2 - it, 0.0), at(2 * count - 1 - it, 0.0)) }.toTypedArray()
    )
}
