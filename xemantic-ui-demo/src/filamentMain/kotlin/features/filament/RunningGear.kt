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
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.polar
import com.xemantic.ui.mesh.turned
import com.xemantic.ui.mesh.wire
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.rotateZ
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.sqrt

/*
 * What turns the push of the steam into the way of a locomotive, all in meters: x is how far to the front of the middle one
 * of the coupled axles it is, y how high above the rails, and z how far from the middle of the track.
 */

/** Half of a coupled wheel: with large ones it gets far with each stroke, so it is a fast one. */
internal const val COUPLED_RADIUS = 1.015
internal const val BOGIE_RADIUS = 0.483
internal const val TRAILING_RADIUS = 0.56

/** How far from one coupled axle to the next one. */
internal const val COUPLED_BASE = 2.21

/** Where the cylinders are: between the wheels of the bogie, and right below the chimney, which their steam leaves through. */
internal const val CYLINDER = 4.84

/** How high the valves are, above the cylinders. */
internal const val VALVE_HEIGHT = 1.535

/** How far from the middle of the track the wheels are. */
internal const val WHEELS = 0.75

private const val THROW = 0.33
private const val CONNECTING_ROD = 3.0
private const val ECCENTRIC_THROW = 0.14
private val Trunnion = Vector2(2.05, 1.72)
private const val LINK_TAIL = 0.52
private const val GEAR = 0.22
private val EccentricRod = (Trunnion - Vector2(0.0, LINK_TAIL) - Vector2(0.0, COUPLED_RADIUS)).length
private val DropArm = Vector2(0.2, -0.36)
private const val UNION_LINK = 0.55
private const val LEVER_BELOW = 0.9
private const val LEVER_ABOVE = 0.123
private const val RADIUS_ROD = 1.707

/**
 * Where the rods of one side of the locomotive are with its crank at an angle, in degrees: the valve gear of Egide Walschaerts.
 *
 * The valve lets the steam in, so it has to be ahead of the piston, by a quarter of a turn and a bit.
 * The quarter comes from the [eccentric], a second crank, which has the link swinging, and the bit from the [crosshead] itself:
 * the combination lever adds one to the other.
 */
internal class ValveGear(crank: Double) {

    private val axle = Vector2(0.0, COUPLED_RADIUS)

    /** What the connecting rod turns. */
    val pin: Vector2 = axle + polar(THROW, crank)

    /** What the piston pushes, sliding between its bars. */
    val crosshead: Vector2 = reach(pin, CONNECTING_ROD, COUPLED_RADIUS)

    /** The steam is let in from the middle of the valve, so it follows the crank. */
    val eccentric: Vector2 = axle + polar(ECCENTRIC_THROW, crank + 90)

    /** The lower end of the link swinging around the [trunnion]. */
    val tail: Vector2

    val trunnion: Vector2 get() = Trunnion

    /** What the link moves the radius rod by: below the trunnion the locomotive goes forward, and above it backward. */
    val die: Vector2

    /** The upper end of the combination lever, moved by the radius rod. */
    val leverTop: Vector2

    /** The lower end of the combination lever, moved by the crosshead. */
    val leverBottom: Vector2

    val dropArm: Vector2 = crosshead + DropArm

    /** The spindle of the valve, close to the upper end of the lever. */
    val valve: Vector2

    init {
        // as far from the eccentric as its rod is long, and from the trunnion as the link is
        val way = trunnion - eccentric
        val along = (EccentricRod * EccentricRod - LINK_TAIL * LINK_TAIL + way.length * way.length) / (2 * way.length)
        val ahead = way.normalized
        tail = eccentric + ahead * along + Vector2(ahead.y, -ahead.x) * sqrt(EccentricRod * EccentricRod - along * along)
        die = trunnion + (tail - trunnion).normalized * GEAR
        // the spindle only goes to and fro, so how the lever leans tells how high its ends are, which tells how it leans
        var lean = Vector2.UNIT_Y
        var top = Vector2.ZERO
        var bottom = Vector2.ZERO
        repeat(8) {
            top = reach(die, RADIUS_ROD, VALVE_HEIGHT + LEVER_ABOVE * lean.y)
            bottom = reach(dropArm, UNION_LINK, VALVE_HEIGHT - LEVER_BELOW * lean.y)
            val across = (top.x - bottom.x) / (LEVER_ABOVE + LEVER_BELOW)
            lean = Vector2(across, sqrt(1 - across * across))
        }
        leverTop = top
        leverBottom = bottom
        valve = bottom + lean * LEVER_BELOW
    }

    /** Where a rod of the [length] ends in front of where it begins, at the [height]. */
    private fun reach(from: Vector2, length: Double, height: Double) =
        Vector2(from.x + sqrt(length * length - (height - from.y) * (height - from.y)), height)

}

/** The sides of the locomotive: the right one, in front when it goes to the right, and the left one. */
internal enum class Side(val sign: Int, val crank: Double) {

    RIGHT(1, 0.0),

    /** A quarter of a turn behind the other one: when one of the pistons is at its end, where it cannot turn anything, the other one can. */
    LEFT(-1, -90.0);

    fun named(part: String) = "$part-${name.lowercase()}"

}

/** Where all that turns and slides is, after so many meters. */
internal fun runningGear(way: Double): Map<String, Matrix44> = buildMap {
    fun turned(radius: Double) = (-way / radius * 180 / PI) % 360
    repeat(3) { put("coupled-$it", Matrix44.rotateZ(turned(COUPLED_RADIUS))) }
    repeat(2) { put("bogie-$it", Matrix44.rotateZ(turned(BOGIE_RADIUS))) }
    put("trailing", Matrix44.rotateZ(turned(TRAILING_RADIUS)))
    Side.entries.forEach { side ->
        val gear = ValveGear(turned(COUPLED_RADIUS) + side.crank)
        fun between(from: Vector2, to: Vector2) = move(from) * Matrix44.rotateZ(atan2(to.y - from.y, to.x - from.x) * 180 / PI)
        // held by a crank at each of its ends, so always level
        put(side.named("coupling-rod"), move(gear.pin))
        put(side.named("connecting-rod"), between(gear.pin, gear.crosshead))
        put(side.named("crosshead"), move(gear.crosshead))
        put(side.named("eccentric-rod"), between(gear.eccentric, gear.tail))
        put(side.named("link"), between(gear.trunnion, gear.tail))
        put(side.named("radius-rod"), between(gear.die, gear.leverTop))
        put(side.named("union-link"), between(gear.dropArm, gear.leverBottom))
        put(side.named("lever"), between(gear.leverBottom, gear.leverTop))
        put(side.named("valve"), move(gear.valve))
    }
}

/**
 * The shapes of a wheel, all of the same size sharing them, its outer side to the front.
 *
 * @param crank whether rods turn it: it has a boss for their pin then, on the right, and a weight balancing them.
 */
internal class WheelShape(private val radius: Double, spokes: Int, private val crank: Boolean = false) {

    private val rim = radius - 0.075

    /** It wears off, so it is a ring of steel put onto the wheel, with the flange keeping it between the rails. */
    private val tyre = turned(
        listOf(
            Vector2(rim, 0.067), Vector2(radius - 0.012, 0.067), Vector2(radius, 0.055), Vector2(radius + 0.002, -0.03),
            Vector2(radius + 0.03, -0.045), Vector2(radius + 0.03, -0.06), Vector2(rim, -0.067), Vector2(rim, 0.067)
        ).crisp(),
        sides = 96
    )

    private val center = assembled {
        val inner = rim - radius * 0.06 - 0.02
        add(
            turned(
                listOf(Vector2(inner, 0.05), Vector2(rim, 0.05), Vector2(rim, -0.05), Vector2(inner, -0.05), Vector2(inner, 0.05)).crisp(),
                sides = 96
            ),
            Facing
        )
        val hub = 0.1 + 0.07 * radius
        add(drum(hub, 0.2, bevel = 0.02), Facing)
        repeat(spokes) {
            val spoke = wire(List(5) { at -> point(hub * 0.8 + (inner + 0.01 - hub * 0.8) * at / 4, 0.0) }) { at -> 0.046 - 0.014 * at }
            add(spoke, Matrix44.rotateZ(360.0 * (it + 0.5) / spokes))
        }
        if (crank) {
            add(plate(lever(THROW, 0.2, 0.36, 0.26), depth = 0.21, bevel = 0.02))
            // as heavy as what is on the other side of the axle, so that the wheel does not hammer on the rail
            add(plate(arc(Vector2.ZERO, inner + 0.01, 180.0 - 40, 180.0 + 40, points = 24), depth = 0.13, bevel = 0.015))
        }
    }

    /** Adds two wheels on an axle, as a group of the [name] turning around it. */
    fun ModelBuilder.axle(name: String, x: Double, material: Material, pin: Double = 0.0, build: ModelBuilder.() -> Unit = {}) =
        group(name, move(x, radius)) {
            part(drum(0.085, 2 * WHEELS), Iron, Facing)
            Side.entries.forEach { side ->
                // the one of the left side is turned around, which has its crank on the other side of the axle
                val facing = if (side == Side.RIGHT) Matrix44.IDENTITY else Matrix44.rotateZ(180 + side.crank) * Matrix44.rotateY(180.0)
                group(place = facing * move(z = WHEELS)) {
                    part(tyre, Steel, Facing)
                    part(center, material)
                    part(drum(0.07, 0.24, bevel = 0.015), Steel, Facing)
                    if (crank) part(drum(0.065, pin - WHEELS), Steel, move(THROW, 0.0, (pin - WHEELS) / 2) * Facing)
                }
            }
            build()
        }

}

/** The outline of a rod between two eyes, the first one of them in the middle, and the other one to the right. */
internal fun lever(length: Double, height: Double, first: Double, second: Double): List<Vector2> {
    fun half(eye: Double) = asin(minOf(1.0, height / 2 / eye)) * 180 / PI
    return arc(Vector2.ZERO, first / 2, half(first / 2), 360 - half(first / 2), points = 28) +
            arc(Vector2(length, 0.0), second / 2, half(second / 2) - 180, 180 - half(second / 2), points = 28)
}

/** A rod between two eyes, thinner between its edges, as strong as a solid one, but lighter. */
private fun rodShape(length: Double, height: Double, eye: Double, depth: Double): Mesh = assembled {
    val edge = height * 0.22
    val slot = rectangle(eye * 0.85, edge - height / 2, length - eye * 0.85, height / 2 - edge)
    add(plate(lever(length, height, eye, eye), depth, listOf(slot), bevel = 0.006, dome = 0.3))
    add(box(slot[1].x - slot[0].x, slot[2].y - slot[1].y, depth * 0.35), move(length / 2, 0.0))
}

/** Adds the wheels of the locomotive, and all the rods. */
internal fun ModelBuilder.runningGear(paint: Material) {
    with(WheelShape(COUPLED_RADIUS, spokes = 20, crank = true)) {
        repeat(3) { index ->
            // the middle ones are the ones the pistons turn, the others following them
            val driven = index == 1
            axle("coupled-$index", (index - 1) * COUPLED_BASE, paint, pin = if (driven) 1.14 else 0.985) {
                if (driven) Side.entries.forEach { side ->
                    // on the end of the pin, leading back towards the axle
                    val from = polar(THROW, side.crank)
                    val to = polar(ECCENTRIC_THROW, side.crank + 90)
                    val along = to - from
                    val place = move(from) * Matrix44.rotateZ(atan2(along.y, along.x) * 180 / PI)
                    part(plate(lever(along.length, 0.09, 0.15, 0.1), depth = 0.04, bevel = 0.006), Bright, move(z = side.sign * 1.115) * place)
                    part(drum(0.03, 0.1), Steel, move(to, side.sign * 1.17) * Facing)
                }
            }
        }
    }
    with(WheelShape(BOGIE_RADIUS, spokes = 10)) {
        group("bogie") {
            bogieFrame()
            repeat(2) { axle("bogie-$it", CYLINDER + (it - 0.5) * BOGIE_BASE, paint) }
        }
    }
    with(WheelShape(TRAILING_RADIUS, spokes = 10)) {
        group("trailing-truck") {
            trailingFrame()
            axle("trailing", TRAILING, paint)
        }
    }
    rods()
}

internal const val BOGIE_BASE = 1.9

/** Where the trailing axle is: carrying the fire, which is too wide to be between the coupled wheels. */
internal const val TRAILING = -4.55

private fun ModelBuilder.rods() {
    val coupling = rodShape(COUPLED_BASE, 0.12, eye = 0.2, depth = 0.055)
    val connecting = rodShape(CONNECTING_ROD, 0.14, eye = 0.22, depth = 0.065)
    val cap = drum(0.06, 0.02, bevel = 0.005)
    val small = drum(0.025, 0.07, bevel = 0.005, sides = 16)
    fun slim(length: Double, height: Double = 0.05) = plate(lever(length, height, height * 1.5, height * 1.7), depth = 0.03, bevel = 0.005, dome = 0.3)
    Side.entries.forEach { side ->
        fun moving(part: String, z: Double, build: ModelBuilder.() -> Unit) = group(side.named(part), move(z = side.sign * z), build)
        fun outside(by: Double) = move(z = side.sign * by)
        moving("coupling-rod", 0.93) {
            listOf(-1, 0).forEach { part(coupling, Bright, move(x = it * COUPLED_BASE)) }
            part(drum(0.125, 0.065), Bright, Facing)
            listOf(-1, 1).forEach { part(cap, Brass, move(x = it * COUPLED_BASE) * outside(0.055) * Facing) }
        }
        moving("connecting-rod", 1.04) { part(connecting, Bright) }
        moving("crosshead", 1.04) {
            part(plate(listOf(-0.2 to -0.1, -0.12 to -0.15, 0.2 to -0.15, 0.24 to -0.07, 0.24 to 0.07, 0.2 to 0.15, -0.12 to 0.15, -0.2 to 0.1)
                .map { [x, y] -> Vector2(x, y) }, depth = 0.12, bevel = 0.015), Steel)
            part(drum(0.05, 0.16), Brass, Facing)
            // the piston rod, going into the cylinder
            part(drum(0.042, 1.55), Bright, move(x = 0.95) * Rolled)
            // the arm moving the lever
            part(plate(sheet(listOf(Vector2(0.1, -0.1), DropArm), 0.07), depth = 0.03, bevel = 0.005), Steel, outside(0.09))
            part(small, Steel, move(DropArm) * outside(0.11) * Facing)
        }
        moving("eccentric-rod", 1.17) { part(slim(EccentricRod, 0.06), Bright) }
        moving("link", 1.17) {
            // lying along its way from the trunnion to the tail
            val slot = sheet(listOf(Vector2(-0.3, 0.02), Vector2(-0.15, 0.005), Vector2(0.0, 0.0), Vector2(0.15, 0.005), Vector2(0.3, 0.02)), 0.05)
            val outline = sheet(listOf(Vector2(-0.36, 0.03), Vector2(-0.18, 0.007), Vector2(0.0, 0.0), Vector2(0.18, 0.007), Vector2(0.36, 0.03)), 0.13)
            part(plate(outline, depth = 0.05, listOf(slot), bevel = 0.006, dome = 0.3), Steel)
            part(plate(lever(LINK_TAIL - 0.36, 0.05, 0.07, 0.09), depth = 0.045, bevel = 0.005), Steel, move(x = 0.36))
            part(small, Steel, move(x = LINK_TAIL) * Facing)
        }
        moving("radius-rod", 1.21) {
            part(slim(RADIUS_ROD), Bright)
            part(drum(0.024, 0.1, bevel = 0.004, sides = 16), Brass, Facing)
        }
        moving("union-link", 1.17) { part(slim(UNION_LINK), Bright) }
        moving("lever", 1.205) {
            part(slim(LEVER_BELOW + LEVER_ABOVE), Bright)
            listOf(0.0, LEVER_BELOW, LEVER_BELOW + LEVER_ABOVE).forEach { part(small, Steel, move(x = it) * Facing) }
        }
        moving("valve", 1.04) {
            part(drum(0.028, 0.9), Bright, move(x = 0.45) * Rolled)
            part(box(0.1, 0.09, 0.09), Steel)
            part(drum(0.024, 0.18, sides = 16), Steel, outside(0.08) * Facing)
        }
    }
}

/** Polished by being wiped after each journey, but not as a mirror, or the rods would be as dark as the land they reflect. */
private val Bright = Material(0xF4F4F7, roughness = 0.42, metallic = 0.85)

internal val Iron = Material(0x1B1C22, roughness = 0.42)
