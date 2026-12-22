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
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.scale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** What Filament is called after: the filament of a light bulb, shining for as long as the bulb is screwed into its socket. */
internal fun bulbIllustration() = Illustration(
    model = model {
        group(place = move(y = -1.95)) {
            lampFoot()
            group("bulb", move(y = 0.95)) { bulb() }
        }
    },
    camera = { isometric(azimuth = 30 + 24 * sin(it * 0.33), elevation = 24 + 6 * sin(it * 0.27), height = 5.2, lift = 0.05) },
    lamp = Lamp(
        group = "bulb",
        // the middle of the filament
        at = Vector3(0.0, 1.75, 0.0),
        color = 0xFFB469,
        intensity = 1_600_000.0,
        // the filament takes a moment to get hot, and to cool down
        brightness = { 1 - smoothstep(0.0, CONTACT, unscrewed(it)) }
    ),
    motion = { seconds ->
        val out = unscrewed(seconds)
        val isLit = out < CONTACT
        fun shown(isShown: Boolean) = (if (isShown) 1.0 else 0.001).let { Matrix44.scale(it, it, it) }
        mapOf(
            // up by the pitch of the thread with each turn
            "bulb" to move(y = TURNS * PITCH * out) * Matrix44.rotateY(360 * TURNS * out),
            "lit" to shown(isLit),
            "dark" to shown(!isLit)
        )
    }
)

/**
 * How far the bulb is out of its socket, from 0 to 1.
 * Only for a few seconds, over and over again: it shines for most of the time.
 */
private fun unscrewed(seconds: Double) = keyed(seconds, 0.0 to 0.0, 6.0 to 0.0, 8.5 to 1.0, 10.0 to 1.0, 12.5 to 0.0, 40.0 to 0.0)

/** How far out the bulb still has contact: at the very end only. */
private const val CONTACT = 0.02

private const val PITCH = 0.13

/** How many times the bulb is turned to get it out of the socket. */
private const val TURNS = 4.0

private fun ModelBuilder.lampFoot() {
    val wood = Material(0x3A1F6E, roughness = 0.3, varnish = true)
    part(slab(2.3, 2.3, 0.3, corner = 0.35, bevel = 0.07), wood, move(y = 0.0) * Lying)
    val socket = listOf(
        Vector2(0.47, 1.0), Vector2(0.55, 1.0), Vector2(0.57, 0.96), Vector2(0.55, 0.9), Vector2(0.55, 0.45), Vector2(0.62, 0.4),
        Vector2(0.62, 0.32), Vector2(0.72, 0.24), Vector2(0.76, 0.15)
    )
    part(turned(socket.crisp(), sides = 64), Brass)
    part(turned(listOf(Vector2(0.0, 0.4), Vector2(0.47, 0.4), Vector2(0.47, 1.0)), sides = 64), Material(0x2A2036, roughness = 0.6))
    // the switch
    part(plate(circle(0.13, points = 32), depth = 0.1), Gold, move(0.8, 0.18, 0.8) * Lying)
    part(box(0.05, 0.2, 0.09), Gold, move(0.8, 0.26, 0.8) * Matrix44.rotateY(40.0) * Lying)
    listOf(-1, 1).forEach { x -> part(slab(0.12, 0.12, 0.05), Gold, move(0.9 * x, 0.15, -0.9) * Lying) }
}

private fun ModelBuilder.bulb() {
    // a ball going over to a long neck
    val center = 1.75
    val round = List(29) { (PI * 0.68 * it / 28).let { angle -> Vector2(1.0 * sin(angle), center + 1.0 * cos(angle)) } }
    val neck = List(16) {
        val part = (it + 1) / 16.0
        Vector2(mix(round.last().x, 0.43, smoothstep(0.0, 1.0, part).pow(0.75)), mix(round.last().y, 0.12, part))
    }
    part(turned(round + neck, sides = 72), Glass.BULB.material)
    // the drop left where the air was pumped out
    part(sphere(0.06), Glass.BULB.material, move(y = center + 1.02))
    // the thread, and the contact at its end
    val bottom = -0.42
    part(turned(listOf(Vector2(0.0, 0.16), Vector2(0.44, 0.16), Vector2(0.44, 0.1), Vector2(0.4, 0.06), Vector2(0.4, bottom), Vector2(0.0, bottom)).crisp()), Brass)
    part(
        wire(List(150) { (2 * PI * it / 40).let { angle -> point(0.41 * cos(angle), bottom + 0.04 + PITCH * it / 40, -0.41 * sin(angle)) } }, thickness = 0.075, across = Vector3.UNIT_Y),
        Brass
    )
    part(turned(listOf(Vector2(0.0, 0.0), Vector2(0.39, 0.0), Vector2(0.24, -0.1), Vector2(0.0, -0.1)).crisp()), Night, move(y = bottom))
    part(turned(listOf(Vector2(0.0, 0.0), Vector2(0.14, 0.0), Vector2(0.1, -0.05), Vector2(0.0, -0.06))), Silver, move(y = bottom - 0.1))
    // the stem of glass, with the wires and the hooks holding the filament
    part(
        turned(listOf(Vector2(0.0, 1.2), Vector2(0.07, 1.18), Vector2(0.09, 1.1), Vector2(0.07, 1.0), Vector2(0.08, 0.6), Vector2(0.2, 0.3), Vector2(0.3, 0.16))),
        Glass.STEM.material
    )
    rod(point(0.0, 1.1), point(0.0, 2.3), 0.035, Glass.STEM.material)
    val loops = 7
    val low = 1.25
    val high = 2.25
    repeat(loops) {
        val above = polar(0.42, 360.0 * (it + 0.5) / loops)
        val below = polar(0.42, 360.0 * it / loops)
        rod(point(0.0, high - 0.06), point(above.x, high + 0.02, above.y), 0.014, Steel)
        rod(point(0.0, low + 0.06), point(below.x, low - 0.02, below.y), 0.014, Steel)
    }
    listOf(-1, 1).forEach { side ->
        part(wire(listOf(point(0.05 * side, 0.2), point(0.05 * side, 1.0), point(0.16 * side, low)), thickness = 0.022), Steel)
    }
    // up and down around the stem, a smooth wave
    val cage = List(loops * 40) {
        val turn = it / (loops * 40.0)
        val wave = -cos(2 * PI * loops * turn)
        val at = polar(0.42, 360 * turn)
        point(at.x, mix(low, high, (wave * 1.08).coerceIn(-1.0, 1.0) / 2 + 0.5), at.y)
    }
    fun filament(thickness: Double) = wire(cage, thickness, closed = true, across = Vector3.UNIT_Y)
    group("lit", move(y = (low + high) / 2)) {
        group(place = move(y = -(low + high) / 2)) {
            part(filament(0.04), Material(0xFF7A12, glow = 3.0))
        }
    }
    group("dark", move(y = (low + high) / 2)) {
        group(place = move(y = -(low + high) / 2)) { part(filament(0.035), Material(0x5A4038, roughness = 0.5, metallic = 0.6)) }
    }
}
