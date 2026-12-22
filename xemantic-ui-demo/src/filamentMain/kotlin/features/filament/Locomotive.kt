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

import com.xemantic.ui.filament.FilamentContent
import com.xemantic.ui.mesh.Material
import com.xemantic.ui.mesh.Mesh
import com.xemantic.ui.mesh.ModelBuilder
import com.xemantic.ui.mesh.arc
import com.xemantic.ui.mesh.box
import com.xemantic.ui.mesh.circle
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.grown
import com.xemantic.ui.mesh.model
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.polar
import com.xemantic.ui.mesh.rounded
import com.xemantic.ui.mesh.turned
import com.xemantic.ui.mesh.wire
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.Vector3
import org.openrndr.math.smoothstep
import org.openrndr.math.transforms.rotateX
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.rotateZ
import org.openrndr.math.transforms.scale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/** xemantic-ui-filament: the locomotive on its way, under a sky as the illustrations of the features are. */
fun locomotiveScene(engine: Engine, scene: Scene): FilamentContent = FeatureScene(locomotiveIllustration(), engine, scene)

/**
 * An express locomotive with its tender, on a track without an end.
 *
 * Each part is where it is for a reason, so the model follows them, all in meters, as in [RunningGear.kt][ValveGear]:
 * a fast locomotive has large wheels, three pairs of them coupled to hold on to the rails.
 * It burns much coal, on a grate too wide for the space between these, so it is behind them, over a pair of small wheels.
 * The fire goes through the long boiler to the smokebox, whose weight is carried by a bogie, leading the way into the curves,
 * and out of the chimney, drawn by the used steam of the cylinders, which are right below:
 * four times with each turn of the wheels, and so do the clouds of it leave.
 */
internal fun locomotiveIllustration() = Illustration(
    model = model {
        group(place = move(y = -0.95) * Matrix44.scale(SCALE, SCALE, SCALE) * move(x = -MIDDLE)) {
            group("track") { track() }
            ballast()
            train()
        }
    },
    camera = {
        isometric(azimuth = 14 + 34 * sin(it * 0.16 + 0.3), elevation = 17 + 6 * sin(it * 0.23), height = 5.0, distance = 16.0)
    },
    motion = { seconds ->
        val way = SPEED * seconds
        buildMap {
            // what is beneath is always the same after another length of a rail
            put("track", move(x = -(way % RAIL)))
            putAll(trainMotion(way))
        }
    }
)

/** The locomotive with its tender, and the steam it leaves behind, the middle one of the coupled axles being where `x` is 0. */
private fun ModelBuilder.train() {
    runningGear(Green)
    chassis()
    cylinders()
    boiler()
    cab()
    group("tender") { tender() }
    val puffs = List(3, ::puff)
    repeat(PUFFS) { group("puff-$it") { part(puffs[it % puffs.size], Steam) } }
}

/**
 * Where all that moves of the [train] is within it.
 *
 * @param way how many meters it has gone.
 */
private fun trainMotion(way: Double): Map<String, Matrix44> = buildMap {
    putAll(runningGear(way))
    tenderWheels(way)
    val beats = way / (2 * PI * COUPLED_RADIUS) * 4
    repeat(PUFFS) { put("puff-$it", puffed((beats - it).mod(PUFFS.toDouble()) / PUFFS)) }
}

/** How large the model is. */
private const val SCALE = 0.36

/** What of the train is in the middle of the scene. */
private const val MIDDLE = -3.3

/** How many meters it goes in a second: slowly enough to see the rods at work. */
private const val SPEED = 3.6

/** How many clouds of steam there are at a time. */
private const val PUFFS = 10

private const val CHIMNEY_TOP = 4.2
private const val BOILER_HEIGHT = 2.78
private const val BOILER_RADIUS = 0.97
private const val SMOKEBOX_RADIUS = 0.88

/** Half of how wide the locomotive is. */
internal const val HALF_WIDTH = 1.36

internal val Green = Material(0x0B5A3A, roughness = 0.3, varnish = true)
internal val Crimson = Material(0xB3122A, roughness = 0.35, varnish = true)
internal val Copper = Material(0xE08A5A, roughness = 0.25, metallic = 1.0)
private val Soot = Material(0x24252B, roughness = 0.5)
private val Steam = Material(0xF4F4F8, roughness = 1.0)
private val Flame = Material(0xFF6A10, glow = 0.7)
internal val Lantern = Material(0xFFE2A8, glow = 2.0)

/** Where a cloud of steam is, and how large, [age] being 1 when there is nothing left of it. */
private fun puffed(age: Double): Matrix44 {
    val seconds = age * PUFFS / 4 * (2 * PI * COUPLED_RADIUS) / SPEED
    // thrown up, and slowed down by the air, which stays where it is while the locomotive goes on
    val behind = SPEED * (seconds - (1 - exp(-1.6 * seconds)) / 1.6)
    val up = 1.7 * (1 - exp(-1.6 * seconds)) + 0.12 * seconds
    val size = maxOf(0.01, (0.2 + 0.42 * sqrt(age)) * (1 - smoothstep(0.55, 1.0, age)))
    return move(CYLINDER - behind, CHIMNEY_TOP + up) * Matrix44.rotateZ(120 * age) * Matrix44.scale(size, size, size)
}

/** One of the shapes a cloud of steam has. */
private fun puff(index: Int): Mesh {
    val ball = turned(List(13) { (it / 12.0 * PI).let { at -> Vector2(sin(at), cos(at)) } }, sides = 20)
    return assembled {
        add(ball)
        repeat(7) {
            val around = it * 2.4 + index
            val up = sin(it * 1.7 + index)
            val out = sqrt(1 - up * up)
            val size = 0.55 + 0.12 * sin(it * 3.1 + index)
            add(ball, move(0.75 * out * cos(around), 0.75 * up, 0.75 * out * sin(around)) * Matrix44.scale(size, size, size))
        }
    }
}

/** The frames all of it is built on, with the wheels on their outer sides, and what is at their ends. */
private fun ModelBuilder.chassis() {
    val frame = listOf(
        6.95 to 1.38, 6.95 to 0.95, 3.3 to 0.95, 3.1 to 0.68, -3.0 to 0.68, -3.4 to 0.9, -6.9 to 0.9, -6.9 to 1.55, -3.4 to 1.55, -3.1 to 1.75, 3.5 to 1.75, 3.9 to 1.38
    ).map { [x, y] -> Vector2(x, y) }
    // cut out where nothing holds them, to be lighter
    val windows = listOf(-1, 0).map { rectangle(it * COUPLED_BASE + 0.62, 1.05, it * COUPLED_BASE + 1.59, 1.5).rounded(0.12) }
    listOf(-0.6, 0.6).forEach { part(plate(frame, depth = 0.035, windows, bevel = 0.006), Iron, move(z = it)) }
    listOf(-3.2, -1.1, 1.1, 3.0, 3.9).forEach { part(box(0.05, 0.7, 1.2), Iron, move(it, 1.2)) }
    // the smokebox is what the frames are bolted to, the boiler is free to grow with the heat
    beam(rectangle(-0.62, 1.38, 0.62, 2.15), CYLINDER - 0.55, CYLINDER + 0.55, Soot)

    // the boards to walk along the boiler on, higher than the wheels, and down to the front of it
    val way = (listOf(Vector2(-5.2, 2.13), Vector2(5.75, 2.13)) + listOf(Vector2(6.35, 1.42), Vector2(7.0, 1.42)))
        .let {
            buildList {
                addAll(listOf(it[0]))
                addAll(arc(Vector2(5.65, 1.83), 0.3, 90.0, 40.0, 6))
                addAll(arc(Vector2(6.42, 1.72), 0.3, 220.0, 270.0, 6))
                add(it.last())
            }
        }
    val board = plate(sheet(way, 0.045), depth = 0.72, bevel = 0.008, dome = 0.0)
    val valance = plate(sheet(way.map { it - Vector2(0.0, 0.07) }, 0.13), depth = 0.03, bevel = 0.006)
    val line = wire(way.map { point(it.x, it.y - 0.125) }, thickness = 0.022)
    listOf(-1, 1).forEach { side ->
        part(board, Iron, move(z = side * 1.0))
        part(valance, Green, move(z = side * HALF_WIDTH))
        part(line, Gold, move(z = side * (HALF_WIDTH + 0.012)))
    }
    part(box(0.75, 0.04, 2.0), Iron, move(6.6, 1.42))

    bufferBeam(6.97, facing = 1)
    // the lamps telling an express train, one above each buffer
    listOf(-0.87, 0.87).forEach { z -> lamp(move(6.82, 1.45, z)) }
    lamp(move(5.86, BOILER_HEIGHT + SMOKEBOX_RADIUS - 0.02))
    // the irons pushing aside what lies on the rails
    listOf(-WHEELS, WHEELS).forEach {
        part(plate(sheet(listOf(Vector2(6.85, 1.0), Vector2(6.75, 0.5), Vector2(6.85, 0.12)), 0.04), depth = 0.1, bevel = 0.006), Iron, move(z = it))
    }

    // each of the coupled wheels with its brake, and with the sand to hold on to wet rails before the first one
    val block = plate(sheet(arc(Vector2.ZERO, COUPLED_RADIUS + 0.045, 166.0, 194.0, points = 8), 0.07), depth = 0.12, bevel = 0.008)
    listOf(-1, 1).forEach { side ->
        repeat(3) {
            val x = (it - 1) * COUPLED_BASE
            part(block, Iron, move(x, COUPLED_RADIUS, side * WHEELS))
            rod(point(x - 1.07, 0.95, side * 0.66), point(x - 0.95, 1.7, side * 0.62), 0.045, Iron)
        }
        part(box(0.42, 0.34, 0.4), Iron, move(3.45, 1.92, side * 0.86))
        part(
            wire(listOf(point(3.5, 1.76, side * 0.86), point(3.5, 1.2, side * 0.82), point(3.42, 0.6, side * 0.77), point(3.28, 0.22, side * 0.75)), 0.04),
            Copper
        )
    }
}

/** What holds the wheels leading the way, turning below the smokebox where the track does. */
internal fun ModelBuilder.bogieFrame() {
    listOf(-0.5, 0.5).forEach { z ->
        part(plate(listOf(-1.25 to 0.4, -0.35 to 0.32, 0.35 to 0.32, 1.25 to 0.4, 1.25 to 0.62, 0.4 to 0.8, -0.4 to 0.8, -1.25 to 0.62)
            .map { [x, y] -> Vector2(x, y) }, depth = 0.04, bevel = 0.008), Iron, move(CYLINDER, 0.0, z))
    }
    part(box(0.6, 0.12, 1.0), Iron, move(CYLINDER, 0.72))
}

/** What holds the wheels below the fire, outside of them, on springs: it gives way to the side in a curve. */
internal fun ModelBuilder.trailingFrame() {
    listOf(-1, 1).forEach { side ->
        part(box(1.7, 0.1, 0.05), Iron, move(TRAILING, 0.98, side * 1.0))
        part(box(0.26, 0.3, 0.16), Iron, move(TRAILING, TRAILING_RADIUS, side * 1.0))
        part(drum(0.08, 0.04), Brass, move(TRAILING, TRAILING_RADIUS, side * 1.09) * Facing)
        listOf(-0.17, 0.17).forEach { part(box(0.05, 0.62, 0.08), Iron, move(TRAILING + it, 0.7, side * 1.0)) }
        spring(TRAILING, 0.82, side * 1.05)
    }
}

/** A spring of leaves of steel, the shorter ones below, resting on an axle. */
internal fun ModelBuilder.spring(x: Double, y: Double, z: Double) = part(
    assembled {
        repeat(5) { leaf ->
            val half = 0.52 - 0.09 * leaf
            val path = List(9) { ((it - 4) / 4.0 * half).let { at -> Vector2(at, 0.2 * at * at - leaf * 0.028) } }
            add(plate(sheet(path, 0.022), depth = 0.09, bevel = 0.003), move(y = 0.12))
        }
        add(box(0.08, 0.17, 0.11), move(y = 0.06))
    },
    Steel,
    move(x, y, z)
)

/** The end of a vehicle: what it pushes another one with, and what it pulls it by. */
internal fun ModelBuilder.bufferBeam(x: Double, facing: Int) {
    part(plate(rectangle(-1.3, 0.8, 1.3, 1.36).rounded(0.04), depth = 0.08, bevel = 0.01), Crimson, move(x) * Matrix44.rotateY(90.0))
    val buffer = turned(
        listOf(
            Vector2(0.0, 0.56), Vector2(0.14, 0.55), Vector2(0.23, 0.52), Vector2(0.23, 0.49), Vector2(0.06, 0.47), Vector2(0.06, 0.28),
            Vector2(0.11, 0.28), Vector2(0.13, 0.05), Vector2(0.2, 0.04), Vector2(0.2, 0.0), Vector2(0.0, 0.0)
        ).crisp()
    )
    group(place = move(x + facing * 0.03, 1.07) * if (facing > 0) Matrix44.IDENTITY else Matrix44.rotateY(180.0)) {
        listOf(-0.87, 0.87).forEach { part(buffer, Steel, move(z = it) * Rolled) }
        // the hook, with the chain hanging from it
        part(wire(List(11) { (it / 10.0 * PI * 1.25 - PI / 2).let { at -> point(0.24 + 0.08 * cos(at), 0.08 + 0.08 * sin(at)) } }, thickness = 0.05), Steel)
        part(drum(0.04, 0.25), Steel, move(0.12, 0.0) * Rolled)
        repeat(3) {
            val link = wire(circle(0.055, points = 20).map { at -> point(at.x, at.y * 1.7) }, thickness = 0.028, closed = true)
            part(link, Steel, move(0.27, -0.11 - 0.15 * it) * Matrix44.rotateY(90.0 * (it % 2)))
        }
    }
}

/** A lamp shining to the front. */
private fun ModelBuilder.lamp(place: Matrix44) = group(place = place) {
    part(box(0.17, 0.24, 0.19), Iron, move(y = 0.12))
    part(drum(0.07, 0.1), Iron, move(y = 0.27))
    part(turned(listOf(Vector2(0.075, 0.03), Vector2(0.085, 0.03), Vector2(0.085, -0.02), Vector2(0.075, -0.02), Vector2(0.075, 0.03)).crisp()), Brass, move(0.095, 0.13) * Rolled)
    part(turned(listOf(Vector2(0.0, 0.025), Vector2(0.04, 0.018), Vector2(0.075, 0.0))), Lantern, move(0.09, 0.13) * Rolled)
}

private fun ModelBuilder.cylinders() {
    val bolts = assembled { repeat(12) { add(drum(0.02, 0.03, bevel = 0.004, sides = 6), move(polar(0.29, 30.0 * it)) * Facing) } }
    listOf(-1, 1).forEach { side ->
        group(place = move(CYLINDER, 0.0, side * 1.04)) {
            // the block of the cylinder and of the chest its valve is in, bolted to the frames
            part(box(0.92, 0.85, 0.42), Iron, move(0.0, 1.27, side * -0.2))
            part(drum(0.37, 0.96, sides = 64), Green, move(y = COUPLED_RADIUS) * Rolled)
            part(drum(0.21, 1.06, sides = 48), Green, move(y = VALVE_HEIGHT) * Rolled)
            listOf(-1, 1).forEach { end ->
                part(wire(circle(0.372, points = 48).map { point(it.x, it.y) }, 0.022, closed = true), Gold, move(end * 0.42, COUPLED_RADIUS) * Matrix44.rotateY(90.0))
                part(drum(0.33, 0.1, bevel = 0.03, sides = 48), Steel, move(end * 0.5, COUPLED_RADIUS) * Rolled)
                part(bolts, Steel, move(end * 0.55, COUPLED_RADIUS) * Matrix44.rotateY(90.0))
                part(drum(0.16, 0.08, bevel = 0.02), Steel, move(end * 0.56, VALVE_HEIGHT) * Rolled)
                // the cocks letting out the water the steam becomes in a cold cylinder
                rod(point(end * 0.38, 0.66), point(end * 0.38, 0.52), 0.035, Copper)
            }
            part(drum(0.12, 0.12, bevel = 0.03), Steel, move(0.58, COUPLED_RADIUS) * Rolled)
            // what the rods go through, tight against the steam
            part(drum(0.08, 0.2, bevel = 0.02), Brass, move(-0.6, COUPLED_RADIUS) * Rolled)
            part(drum(0.06, 0.12, bevel = 0.015), Brass, move(-0.63, VALVE_HEIGHT) * Rolled)
        }
        // the steam comes down from the boiler, through the smokebox
        val pipe = listOf(0.45 to 2.95, 0.7 to 2.92, 0.88 to 2.79, 0.97 to 2.6, 1.02 to 2.4, 1.04 to 2.15, 1.04 to 1.65)
        part(wire(pipe.map { [z, y] -> point(CYLINDER, y, side * z) }, thickness = 0.26, across = Vector3.UNIT_X), Green)
        // the bars the crosshead slides between, held at their other end by a bracket
        listOf(-0.18, 0.18).forEach { part(box(1.95, 0.05, 0.11), Silver, move(3.3, COUPLED_RADIUS + it, side * 1.04)) }
        part(plate(rectangle(2.32, 0.78, 2.4, 2.1), depth = 0.05, bevel = 0.006), Iron, move(z = side * 1.13))
        part(box(0.08, 0.5, 0.45), Iron, move(2.36, 1.87, side * 0.88))
        // what the link swings in, and the shaft lifting its rod to go the other way, moved from the cab
        listOf(1.1, 1.29).forEach { z -> part(plate(rectangle(1.95, 1.62, 2.15, 2.1).rounded(0.04), depth = 0.025, bevel = 0.005), Iron, move(z = side * z)) }
        part(drum(0.035, 0.24), Steel, move(2.05, 1.72, side * 1.2) * Facing)
        rod(point(-5.1, 1.97, side * 1.22), point(1.7, 1.97, side * 1.22), 0.045, Steel)
        rod(point(1.7, 1.97, side * 1.22), point(1.98, 1.8, side * 1.22), 0.05, Steel)
    }
}

private fun ModelBuilder.boiler() = group(place = move(y = BOILER_HEIGHT)) {
    fun shell(material: Material, vararg profile: Pair<Double, Double>) =
        part(turned(profile.map { [x, radius] -> Vector2(radius, x) }.crisp(), sides = 96), material, Rolled)
    // wider the closer to the fire: more of the water is there
    shell(Soot, 6.0 to 0.0, 6.0 to 0.8, 5.95 to SMOKEBOX_RADIUS, 4.0 to SMOKEBOX_RADIUS, 4.0 to 0.0)
    shell(Green, 4.02 to 0.86, 4.0 to SMOKEBOX_RADIUS + 0.005, 2.0 to SMOKEBOX_RADIUS + 0.005, -0.4 to BOILER_RADIUS, -2.7 to BOILER_RADIUS)
    fun radius(x: Double) = when {
        x > 2.0 -> SMOKEBOX_RADIUS
        x < -0.4 -> BOILER_RADIUS
        else -> BOILER_RADIUS + (SMOKEBOX_RADIUS - BOILER_RADIUS) * (x + 0.4) / 2.4
    }
    // the bands holding the sheets around the lagging, which keeps the heat within
    listOf(3.95, 2.95, 2.0, 0.8, -0.4, -1.55, -2.6).forEach { x ->
        val band = radius(x) + 0.006
        part(turned(listOf(Vector2(band, 0.03), Vector2(band + 0.008, 0.024), Vector2(band + 0.008, -0.024), Vector2(band, -0.03)).crisp(), sides = 96), Gold, move(x) * Rolled)
    }

    // the door the ashes are shoveled out of the smokebox through, tight all around, or there would be no draught
    part(
        turned(listOf(Vector2(0.0, 0.16), Vector2(0.25, 0.145), Vector2(0.45, 0.105), Vector2(0.6, 0.05), Vector2(0.68, 0.03), Vector2(0.68, 0.0)), sides = 64),
        Soot,
        move(6.0) * Rolled
    )
    part(wire(circle(0.69, points = 64).map { point(it.x, it.y) }, thickness = 0.04, closed = true), Steel, move(6.01) * Matrix44.rotateY(90.0))
    listOf(-0.24, 0.24).forEach { y ->
        part(wire(List(9) { (0.05 + 0.085 * it).let { z -> point(6.17 - 0.2 * z * z, y, -z) } }, thickness = 0.05, across = Vector3.UNIT_Y), Steel)
    }
    part(drum(0.035, 0.3), Steel, move(6.27) * Rolled)
    listOf(40.0 to 6.3, -65.0 to 6.37).forEach { [angle, x] ->
        polar(0.24, angle).let { rod(point(x, 0.0), point(x, it.y, it.x), 0.035, Steel) }
    }

    // right above the cylinders, whose steam draws the fire through the boiler on its way out
    val chimney = listOf(
        Vector2(0.21, 1.42), Vector2(0.3, 1.42), Vector2(0.33, 1.39), Vector2(0.33, 1.34), Vector2(0.27, 1.3), Vector2(0.24, 1.2), Vector2(0.25, 1.05),
        Vector2(0.3, 0.93), Vector2(0.42, 0.84), Vector2(0.46, 0.7)
    )
    part(turned(chimney.drop(3)), Soot, move(CYLINDER))
    part(turned(chimney.take(5) , sides = 48), Copper, move(CYLINDER))
    part(turned(listOf(Vector2(0.21, 0.9), Vector2(0.21, 1.42))), Soot, move(CYLINDER))
    // where the steam is the driest, as far above the water as it gets
    part(
        turned(List(13) { (it / 12.0 * PI / 2).let { at -> Vector2(0.36 * sin(at), 1.0 + 0.3 * cos(at)) } } + listOf(Vector2(0.37, 0.95), Vector2(0.45, 0.88), Vector2(0.52, 0.78))),
        Gold,
        move(0.2)
    )
    // the water comes in from the tender, pressed into the boiler by the steam itself
    listOf(-1, 1).forEach { side ->
        part(drum(0.07, 0.2, bevel = 0.02), Brass, move(2.6, 0.35, side * 0.87) * Matrix44.rotateX(90.0))
        val pipe = listOf(point(2.6, 0.35, side * 0.95), point(2.55, 0.1, side * 0.99), point(2.35, -0.28, side * 0.99), point(2.0, -0.42, side * 0.99), point(1.0, -0.44, side * 1.0), point(-5.1, -0.44, side * 1.08))
        part(wire(pipe, thickness = 0.055), Copper)
        // what to hold on to while walking on the board
        rod(point(5.8, 0.42, side * 1.0), point(-5.1, 0.42, side * 1.06), 0.035, Silver)
        listOf(5.7, 4.1, 2.2, 0.3, -1.6, -3.4, -5.0).forEach { x -> rod(point(x, 0.4, side * 0.74), point(x, 0.42, side * (1.0 + (5.8 - x) * 0.0055)), 0.03, Silver) }
    }

    // the fire: as high as the boiler, and below, behind the coupled wheels, as wide as the locomotive may be
    val arch = arc(Vector2.ZERO, 1.0, 0.0, 180.0, points = 40)
    beam(arch + listOf(Vector2(-1.07, -0.62), Vector2(1.07, -0.62)), -5.3, -2.65, Green, bevel = 0.03)
    beam(listOf(Vector2(1.07, -0.6), Vector2(-1.07, -0.6), Vector2(-1.07, -1.2), Vector2(-0.7, -1.62), Vector2(0.7, -1.62), Vector2(1.07, -1.2)), -5.4, -3.4, Soot, bevel = 0.02)
    listOf(-2.72, -4.0, -5.1).forEach { x ->
        part(wire((arch + listOf(Vector2(-1.065, -0.6))).map { point(it.x * 1.003, it.y * 1.003) }, thickness = 0.03), Gold, move(x) * Matrix44.rotateY(90.0))
        part(wire(listOf(point(1.003, 0.0), point(1.068, -0.6)), thickness = 0.03), Gold, move(x) * Matrix44.rotateY(90.0))
    }
    listOf(-1, 1).forEach { side ->
        // the plugs to wash it out through
        repeat(4) { part(drum(0.05, 0.05, bevel = 0.01, sides = 24), Brass, move(-3.1 - 0.55 * it, 0.62, side * 0.79) * Matrix44.rotateX(side * 52.0)) }
    }
    // the valves letting the steam out before there is too much of it, and the whistle
    part(drum(0.2, 0.1), Green, move(-3.6, 1.02))
    listOf(-0.09, 0.09).forEach { z ->
        part(turned(listOf(Vector2(0.0, 0.26), Vector2(0.04, 0.26), Vector2(0.06, 0.2), Vector2(0.05, 0.12), Vector2(0.08, 0.0))), Brass, move(-3.6, 1.05, z))
    }
    part(turned(listOf(Vector2(0.0, 0.28), Vector2(0.05, 0.25), Vector2(0.05, 0.13), Vector2(0.02, 0.12), Vector2(0.02, 0.0))), Brass, move(-4.75, 0.96, 0.3))
}

/** Where those driving it stand, behind the fire they look after, and next to it looking ahead. */
private fun ModelBuilder.cab() {
    val front = -5.15
    val back = -6.95
    val eaves = 3.2
    val crown = 3.97
    val rise = crown - eaves
    val radius = (HALF_WIDTH * HALF_WIDTH + rise * rise) / (2 * rise)
    val center = Vector2(0.0, crown - radius)
    fun roof(radius: Double, half: Double) = (acos(half / radius) * 180 / PI).let { arc(center, radius, it, 180 - it, points = 24) }

    val spectacles = listOf(-1, 1).map { side ->
        listOf(Vector2(1.03, 2.95), Vector2(1.27, 2.95), Vector2(1.27, 3.22), Vector2(1.0, 3.42)).map { Vector2(side * it.x, it.y) }.rounded(0.04)
    }
    beam(listOf(Vector2(-HALF_WIDTH, 1.5), Vector2(HALF_WIDTH, 1.5)) + roof(radius, HALF_WIDTH), front - 0.02, front + 0.02, Green, spectacles)
    val window = rectangle(-6.3, 2.62, -5.5, 3.08).rounded(0.08)
    val sheet = listOf(
        Vector2(front, 1.5), Vector2(-6.75, 1.5), Vector2(back, 1.7), Vector2(back, 2.3), Vector2(-6.75, 2.42), Vector2(-6.6, 2.65), Vector2(-6.6, eaves), Vector2(front, eaves)
    )
    val handrail = wire(listOf(point(back, 1.75), point(back, eaves)), thickness = 0.035)
    listOf(-1, 1).forEach { side ->
        part(plate(sheet, depth = 0.04, listOf(window), bevel = 0.008), Green, move(z = side * HALF_WIDTH))
        part(plate(window.grown(0.045), depth = 0.06, listOf(window), bevel = 0.008), Gold, move(z = side * HALF_WIDTH))
        part(wire((sheet.grown(-0.09)).map { point(it.x, it.y) }, thickness = 0.018, closed = true), Gold, move(z = side * (HALF_WIDTH + 0.018)))
        part(plate(rectangle(-6.35, 1.95, -5.5, 2.25).rounded(0.04), depth = 0.03, bevel = 0.008), Gold, move(z = side * (HALF_WIDTH + 0.025)))
        part(plate(rectangle(-6.3, 1.99, -5.55, 2.21).rounded(0.03), depth = 0.03, bevel = 0.006), Crimson, move(z = side * (HALF_WIDTH + 0.031)))
        part(handrail, Silver, move(z = side * HALF_WIDTH))
        // the way up
        listOf(0.55, 1.0).forEach { y -> part(box(0.42, 0.035, 0.24), Iron, move(-6.65, y, side * 1.24)) }
        listOf(-0.2, 0.2).forEach { x -> part(box(0.03, 1.0, 0.03), Iron, move(-6.65 + x, 1.05, side * 1.33)) }
        part(box(0.5, 0.08, 0.36), Material(0x5A3420, roughness = 0.7), move(-5.75, 2.25, side * 1.12))
    }
    beam(sheet(roof(radius + 0.02, HALF_WIDTH + 0.08).reversed(), 0.05), back - 0.25, front + 0.12, Soot)
    beam(rectangle(-0.4, crown - 0.05, 0.4, crown + 0.09), -6.4, -5.8, Soot, bevel = 0.02)
    part(box(2.1, 0.06, 2.6), Material(0x6B4A2E, roughness = 0.8), move(-6.2, 1.62))

    // the end of the boiler, with the door to the fire open
    group(place = move(-5.42)) {
        beam(arc(Vector2(0.0, BOILER_HEIGHT), 0.94, 0.0, 180.0, points = 32) + listOf(Vector2(-0.98, 1.65), Vector2(0.98, 1.65)), -0.12, 0.12, Soot, bevel = 0.04)
        part(plate(circle(0.27, points = 40).map { Vector2(it.x * 1.25, it.y) }, depth = 0.06, bevel = 0.015), Iron, move(-0.13, 2.1) * Matrix44.rotateY(90.0))
        part(plate(circle(0.2, points = 40).map { Vector2(it.x * 1.25, it.y) }, depth = 0.02, bevel = 0.004), Flame, move(-0.165, 2.1) * Matrix44.rotateY(90.0))
        listOf(-0.5 to 3.2, 0.0 to 3.4, 0.5 to 3.2).forEach { [z, y] ->
            part(drum(0.12, 0.06), Brass, move(-0.15, y, z) * Rolled)
            part(drum(0.1, 0.07, bevel = 0.004), Paper, move(-0.15, y, z) * Rolled)
        }
        // the glass telling how high the water is, and the handle letting the steam to the cylinders
        rod(point(-0.17, 2.55, -0.35), point(-0.17, 2.95, -0.35), 0.04, Lavender)
        rod(point(-0.2, 2.85, 0.0), point(-0.2, 2.6, 0.45), 0.05, Crimson)
        rod(point(-0.1, 2.85, 0.0), point(-0.22, 2.85, 0.0), 0.08, Steel)
    }
}
