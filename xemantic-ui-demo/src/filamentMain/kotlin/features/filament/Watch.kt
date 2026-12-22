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

import com.xemantic.ui.filament.FilamentCamera
import com.xemantic.ui.mesh.Material
import com.xemantic.ui.mesh.Mesh
import com.xemantic.ui.mesh.ModelBuilder
import com.xemantic.ui.mesh.arc
import com.xemantic.ui.mesh.box
import com.xemantic.ui.mesh.circle
import com.xemantic.ui.mesh.cog
import com.xemantic.ui.mesh.crisp
import com.xemantic.ui.mesh.grown
import com.xemantic.ui.mesh.meshed
import com.xemantic.ui.mesh.model
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.polar
import com.xemantic.ui.mesh.rounded
import com.xemantic.ui.mesh.slab
import com.xemantic.ui.mesh.spiral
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
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.sin

/**
 * A pocket watch, looked at from all around while it comes apart along the axis of its hands, and together again.
 *
 * Its movement is a working one: each wheel is turned by the teeth of the one before it, from the barrel with the mainspring
 * to the escape wheel, let go by the balance tooth by tooth, and the second hand turns 60 times faster than the minute one.
 */
internal fun watchIllustration() = Illustration(
    model = model {
        Layer.entries.forEach { layer ->
            group(layer.name, move(z = layer.closed)) {
                when (layer) {
                    Layer.CRYSTAL -> crystal()
                    Layer.SECOND_HAND -> group("second", move(Fourth.at)) { secondHand() }
                    Layer.MINUTE_HAND -> group("minute") { minuteHand() }
                    Layer.HOUR_HAND -> group("hour") { hourHand() }
                    Layer.DIAL -> dial()
                    Layer.MOTION_WORKS -> motionWorks()
                    Layer.MAIN_PLATE -> mainPlate()
                    Layer.BARREL -> wheel(Barrel)
                    Layer.CENTER_WHEEL -> wheel(Center)
                    Layer.THIRD_WHEEL -> wheel(Third)
                    Layer.FOURTH_WHEEL -> wheel(Fourth)
                    Layer.ESCAPEMENT -> escapement()
                    Layer.BRIDGES -> bridges()
                    Layer.BALANCE -> balance()
                    Layer.BALANCE_COCK -> balanceCock()
                    Layer.CASE -> case()
                    Layer.BACK -> back()
                }
            }
        }
    },
    camera = ::watchCamera,
    motion = { seconds ->
        val apart = keyed(seconds, 0.0 to 0.0, 4.0 to 0.0, 8.0 to 1.0, 13.0 to 1.0, 17.5 to 0.0, CYCLE to 0.0)
        // the hands are set by the crown now and then, as nobody has the patience to wait for the hour one
        val round = floor(seconds / CYCLE)
        val set = (round + keyed(seconds, 0.0 to 0.0, 0.8 to 0.0, 3.8 to 1.0, CYCLE to 1.0)) * SET_MINUTES
        val passed = SPEED * ticking(seconds)
        // starts at ten past ten, as the watches in the shops do
        val minutes = 10 * 60 + 10 + set + passed / 60

        val center = -6 * passed / 60
        val third = Center.turns(Third, center)
        val fourth = Third.turns(Fourth, third)
        val escape = Fourth.turns(Escape, fourth)
        val cannon = -6 * minutes
        val minuteWheel = meshed(cannon, CANNON_TEETH, MINUTE_TEETH, MINUTE_WHEEL_DIRECTION)
        val swing = sin(2 * PI * BEAT * seconds)
        buildMap {
            Layer.entries.forEachIndexed { index, layer ->
                // the outer ones leave first, and are back last
                val inside = minOf(index, Layer.entries.lastIndex - index) / (Layer.entries.size / 2.0)
                val away = smoothstep(0.35 * inside, 0.65 + 0.35 * inside, apart)
                put(layer.name, move(z = (layer.open - layer.closed) * away))
            }
            put("second", Matrix44.rotateZ(fourth - Fourth.start))
            put("minute", Matrix44.rotateZ(-6 * minutes))
            put("hour", Matrix44.rotateZ(-minutes / 2))
            put("cannon", Matrix44.rotateZ(cannon))
            put("minute-wheel", Matrix44.rotateZ(minuteWheel))
            put("hour-wheel", Matrix44.rotateZ(meshed(minuteWheel, MINUTE_PINION_TEETH, HOUR_TEETH, MINUTE_WHEEL_DIRECTION + 180)))
            put("crown", Matrix44.rotateX(set * 4))
            put(Barrel.name, Matrix44.rotateZ(Center.turnedBy(Barrel, center)))
            put(Center.name, Matrix44.rotateZ(center))
            put(Third.name, Matrix44.rotateZ(third))
            put(Fourth.name, Matrix44.rotateZ(fourth))
            put(Escape.name, Matrix44.rotateZ(escape))
            // thrown from one side to the other while the balance passes the middle
            put("pallet", Matrix44.rotateZ(7 * (3 * swing).coerceIn(-1.0, 1.0)))
            put("balance", Matrix44.rotateZ(140 * swing))
            put("hairspring", (1 + 0.05 * swing).let { Matrix44.rotateZ(20 * swing) * Matrix44.scale(it, it, 1.0) })
        }
    }
)

/** How many seconds it takes to see the watch from everywhere. */
private const val CYCLE = 26.0

private const val SET_MINUTES = 5 * 60 + 25

/** How many times faster than a real one the watch runs, so that the second hand is seen moving. */
private const val SPEED = 3.0

/** How many times in a second the balance swings there and back, which is what a real one does. */
private const val BEAT = 3.0

/** The seconds, with the train standing still between the ticks, two of which there are each time the balance swings. */
private fun ticking(seconds: Double): Double {
    val ticks = seconds * 2 * BEAT
    return (floor(ticks) + smoothstep(0.0, 0.5, ticks - floor(ticks))) / (2 * BEAT)
}

private fun watchCamera(seconds: Double): FilamentCamera {
    val open = keyed(seconds, 0.0 to 0.0, 4.0 to 0.0, 8.0 to 1.0, 13.0 to 1.0, 17.5 to 0.0, CYCLE to 0.0)
    // from the front over the right side to the back, and on to the front again
    val azimuth = keyed(seconds, 0.0 to -8.0, 3.5 to 10.0, 8.0 to 45.0, 12.0 to 56.0, 17.0 to 158.0, 21.5 to 196.0, CYCLE to 352.0)
    return isometric(
        azimuth = azimuth,
        elevation = keyed(seconds, 0.0 to 8.0, 3.5 to 10.0, 8.0 to 35.264, 13.0 to 30.0, 17.0 to 16.0, 21.5 to 12.0, CYCLE to 8.0),
        height = mix(4.9, 6.6, open),
        // the crown and the bow are above the middle
        lift = mix(0.3, 0.1, open)
    )
}

/**
 * What is at the same place along the axis, from the front to the back.
 *
 * @param closed where it is in the watch, and [open] where it is with the watch taken apart.
 */
private enum class Layer(val closed: Double, val open: Double) {
    CRYSTAL(0.34, 3.9),
    SECOND_HAND(0.18, 3.4),
    MINUTE_HAND(0.27, 3.15),
    HOUR_HAND(0.21, 2.9),
    DIAL(0.13, 2.55),
    MOTION_WORKS(0.05, 2.1),
    MAIN_PLATE(-0.05, 1.7),
    BARREL(-0.19, 1.15),
    CENTER_WHEEL(-0.16, 0.75),
    THIRD_WHEEL(-0.21, 0.35),
    FOURTH_WHEEL(-0.16, -0.05),
    ESCAPEMENT(-0.22, -0.5),
    BRIDGES(-0.34, -1.05),
    BALANCE(-0.36, -1.7),
    BALANCE_COCK(-0.47, -2.35),
    CASE(-0.08, -3.3),
    BACK(-0.5, -4.1)
}

private const val PLATE_RADIUS = 1.4

/**
 * A wheel of the train, on an arbor with a pinion, which the wheel before it turns.
 *
 * @param at where the arbor is.
 * @param direction where it is seen from the wheel before it, in degrees.
 * @param pinion how many teeth the pinion has, and how far from the arbor they are.
 */
private class Wheel(
    val name: String,
    val at: Vector2,
    val direction: Double,
    val teeth: Int,
    val radius: Double,
    val pinion: Pair<Int, Double>
) {

    /** The angle of the [next] wheel, turned by this one being at the [angle]. */
    fun turns(next: Wheel, angle: Double) = meshed(angle, teeth, next.pinion.first, next.direction)

    /** The angle of the wheel turning the pinion of this one. */
    fun turnedBy(before: Wheel, angle: Double) = meshed(angle, pinion.first, before.teeth, direction + 180)

    /** The next wheel of the train, [direction] being where it is, as far away as the teeth of both need it to. */
    fun next(name: String, direction: Double, teeth: Int, radius: Double, leaves: Int): Wheel {
        val leaf = this.radius * leaves / this.teeth
        return Wheel(name, at + polar(this.radius + leaf, direction), direction, teeth, radius, leaves to leaf)
    }

}

private val Barrel = Wheel("barrel", polar(0.7, 60.0), 0.0, teeth = 60, radius = 0.6, pinion = 10 to 0.1)
private val Center = Barrel.next("center", direction = 240.0, teeth = 48, radius = 0.444, leaves = 10)
private val Third = Center.next("third", direction = -46.0, teeth = 45, radius = 0.394, leaves = 6)
private val Fourth = Third.next("fourth", direction = 218.8, teeth = 36, radius = 0.324, leaves = 6)
private val Escape = Fourth.next("escape", direction = 200.0, teeth = 15, radius = 0.25, leaves = 9)

/** Where the wheel is at the beginning, when the second hand on it is to point up. */
private val Wheel.start: Double get() = Third.turns(Fourth, Center.turns(Third, 0.0))

private val Balance = Vector2(-0.8, -0.24)

/** Adds a pin going from the front to the back. */
private fun ModelBuilder.pin(at: Vector2, radius: Double, depth: Double, material: Material, z: Double = 0.0) =
    part(slab(2 * radius, 2 * radius, depth), material, move(at, z))

private fun ModelBuilder.wheel(wheel: Wheel) = group(wheel.name, move(wheel.at)) {
    val module = wheel.radius / wheel.teeth
    if (wheel === Barrel) {
        // a drum with the mainspring in it, seen where its lid is open
        part(plate(cog(wheel.teeth, wheel.radius), depth = 0.05, hole = 0.5, bevel = 0.006), Brass)
        part(turned(listOf(Vector2(0.5, 0.05), Vector2(0.54, 0.05), Vector2(0.54, -0.05), Vector2(0.5, -0.05), Vector2(0.5, 0.05)).crisp()), Brass, Facing)
        part(slab(1.04, 1.04, 0.02), Brass, move(z = 0.035))
        part(wire(spiral(0.1, 0.47, turns = 7.0, points = 336), thickness = 0.022), BlueSteel, move(z = -0.02))
        pin(Vector2.ZERO, 0.1, 0.1, Steel)
        pin(Vector2.ZERO, 0.04, 0.24, Steel)
        return@group
    }
    part(
        plate(cog(wheel.teeth, wheel.radius), depth = 0.035, windows(5, 0.09, wheel.radius - 6 * module, spoke = 0.036), bevel = 0.006),
        Gold
    )
    part(plate(circle(0.06), depth = 0.045, bevel = 0.008), Gold)
    arbor(wheel)
}

/** What is cut out of a wheel to leave only its [spokes], each this thick, between two radii. */
private fun windows(spokes: Int, inner: Double, outer: Double, spoke: Double): List<List<Vector2>> {
    // half of a spoke, in degrees, is wider the closer to the middle
    fun half(radius: Double) = asin(spoke / 2 / radius) * 180 / PI
    val step = 360.0 / spokes
    return List(spokes) {
        val start = it * step + 18
        val outside = arc(Vector2.ZERO, outer, start + half(outer), start + step - half(outer))
        val inside = arc(Vector2.ZERO, inner, start + step - half(inner), start + half(inner), points = 6)
        (outside + inside).rounded(0.02)
    }
}

private fun ModelBuilder.arbor(wheel: Wheel) {
    val [leaves, radius] = wheel.pinion
    part(plate(cog(leaves, radius), depth = 0.1, bevel = 0.006), Steel, move(z = 0.05))
    pin(Vector2.ZERO, 0.024, 0.26, Steel)
}

private fun ModelBuilder.escapement() {
    group(Escape.name, move(Escape.at)) {
        // the teeth are hooks, which the pallets catch
        val hooks = List(Escape.teeth) { tooth ->
            listOf(0.0 to 0.25, 0.1 to 0.25, 0.22 to 0.19, 0.5 to 0.175, 0.8 to 0.18)
                .map { [part, radius] -> polar(radius, 360.0 * (tooth + part) / Escape.teeth) }
        }.flatten()
        part(plate(hooks, depth = 0.03, windows(4, 0.06, 0.14, spoke = 0.03), bevel = 0.005), Silver)
        arbor(Escape)
    }
    // between the escape wheel and the balance, its lever pointing to the latter
    val way = Balance - Escape.at
    val pivot = Escape.at + way.normalized * 0.31
    val angle = atan2(way.y, way.x) * 180 / PI
    group(place = move(pivot) * Matrix44.rotateZ(angle)) {
        group("pallet") {
            part(box(0.27, 0.035, 0.028), Steel, move(x = 0.13))
            listOf(1, -1).forEach { side ->
                part(box(0.07, 0.022, 0.028), Steel, move(0.27, side * 0.028) * Matrix44.rotateZ(side * 25.0))
                part(box(0.2, 0.04, 0.028), Steel, move(-0.045, side * 0.085) * Matrix44.rotateZ(side * 118.0))
                part(box(0.1, 0.03, 0.03), Ruby, move(-0.115, side * 0.165))
            }
            pin(Vector2.ZERO, 0.035, 0.05, Steel)
            pin(Vector2.ZERO, 0.014, 0.2, Steel)
        }
    }
}

private fun ModelBuilder.balance() = group(place = move(Balance)) {
    group("balance") {
        part(plate(circle(0.46), depth = 0.07, hole = 0.4, bevel = 0.012), Gold)
        repeat(3) { part(box(0.36, 0.045, 0.03), Gold, Matrix44.rotateZ(120.0 * it) * move(x = 0.22)) }
        part(plate(circle(0.07, points = 32), depth = 0.05), Gold)
        // the screws it is balanced with
        repeat(12) {
            part(slab(0.045, 0.045, 0.05), if (it % 2 == 0) Gold else BlueSteel, Matrix44.rotateZ(30.0 * it + 15) * move(x = 0.475) * Turned)
        }
        pin(Vector2.ZERO, 0.02, 0.3, Steel)
        // the pin moving the lever of the pallets
        pin(Vector2(0.05, 0.0), 0.014, 0.08, Ruby, z = 0.05)
    }
    group("hairspring", move(z = -0.06)) {
        part(wire(spiral(0.05, 0.3, turns = 7.0, points = 336), thickness = 0.012), BlueSteel)
    }
}

/** Turns the front of what is seen from behind to the back, everything staying above and below, left and right of the same. */
private val Back: Matrix44 = Matrix44.scale(1.0, 1.0, -1.0)

/**
 * The stripes of Geneva, polished across the flat back of a bridge: each reflects as if it was a bit round.
 *
 * It is thinner than anything, and mirrored to be seen from behind, so its triangles go the other way round.
 *
 * @param edges the outline of what is polished, and of the holes in it.
 */
private fun stripes(edges: List<List<Vector2>>): Mesh {
    val width = 0.17
    val slant = polar(1.0, 20.0)
    val across = Vector2(-slant.y, slant.x)
    val sides = edges.flatMap { edge -> edge.indices.map { edge[it] to edge[(it + 1) % edge.size] } }

    // no side starts or ends between two of the rows, so what is there is as many stretches, each with straight ends
    val corners = sides.map { [from, _] -> from dot across }
    val first = floor(corners.min() / width).toInt()
    val last = floor(corners.max() / width).toInt()
    val bends = (first..last).flatMap { stripe -> List(8) { (stripe + it / 8.0) * width } }
    val rows = (corners + bends).filter { it in corners.min()..corners.max() }.sorted()

    val positions = mutableListOf<Vector3>()
    val normals = mutableListOf<Vector3>()
    val indices = mutableListOf<Int>()
    rows.zipWithNext().filter { [bottom, top] -> top - bottom > 1e-6 }.forEach { [bottom, top] ->
        val middle = (bottom + top) / 2
        val stripe = floor(middle / width)
        val crossed = sides
            .filter { [from, to] -> (from dot across < middle) != (to dot across < middle) }
            .map { [from, to] ->
                listOf(bottom, middle, top).map { row ->
                    val part = (row - (from dot across)) / ((to - from) dot across)
                    mix(from dot slant, to dot slant, part)
                }
            }
            .sortedBy { [_, along, _] -> along }
        crossed.chunked(2).forEach { [left, right] ->
            val start = positions.size
            listOf(bottom to 0, top to 2).forEach { [row, end] ->
                val bend = across * (0.28 * ((row / width - stripe) * 2 - 1))
                listOf(left[end], right[end]).forEach { along ->
                    (slant * along + across * row).let { at -> positions += point(at.x, at.y, 0.0015) }
                    normals += point(bend.x, bend.y, 1.0).normalized
                }
            }
            indices += listOf(start, start + 1, start + 3, start, start + 3, start + 2)
        }
    }
    return Mesh(positions, normals, indices)
}

/** Turns what faces whoever looks at it to the right. */
private val Turned: Matrix44 = Matrix44.rotateY(90.0)

/** What an arbor turns in: a ruby, set in gold, in a hole of a plate. */
private class Jewel(val at: Vector2, val radius: Double = 0.05) {
    val hole = circle(radius * 1.5, points = 40).map { it + at }
}

/** What holds a plate: a screw of blued steel, in a hole of it. */
private class Screw(val at: Vector2, val radius: Double = 0.055) {
    val hole = circle(radius * 1.1, points = 40).map { it + at }
}

/** Adds the jewel, on the [side] of a plate, 1 being the front, a bit below its [face]. */
private fun ModelBuilder.jewel(jewel: Jewel, face: Double, side: Int) {
    val radius = jewel.radius
    part(plate(circle(radius * 1.5, points = 40), depth = 0.02, hole = radius, bevel = 0.004), Gold, move(jewel.at, face - side * 0.018))
    part(plate(circle(radius, points = 40), depth = 0.02, hole = radius * 0.3, bevel = 0.006, dome = 0.6), Ruby, move(jewel.at, face - side * 0.02))
}

/** Adds the screw, on the [side] of a plate, 1 being the front. */
private fun ModelBuilder.screw(screw: Screw, face: Double, side: Int) {
    pin(screw.at, screw.radius, 0.05, BlueSteel, face - side * 0.01)
    // its slot, each turned as it came
    part(
        box(screw.radius * 1.7, screw.radius * 0.3, 0.052), Night,
        move(screw.at, face - side * 0.0095) * Matrix44.rotateZ(screw.at.x * 300)
    )
}

private fun ModelBuilder.mainPlate() {
    val jewels = listOf(Third, Fourth, Escape).map { Jewel(it.at) } + Jewel(Balance, radius = 0.06) + Jewel(Center.at, radius = 0.07)
    val screws = listOf(20.0, 125.0, 215.0, 318.0).map { Screw(polar(1.24, it)) }
    part(plate(circle(PLATE_RADIUS, points = 120), depth = 0.09, jewels.map { it.hole } + screws.map { it.hole }, bevel = 0.015), Steel)
    // both sides of it are seen
    listOf(1, -1).forEach { side ->
        val face = side * 0.045
        jewels.forEach { jewel(it, face, side) }
        screws.forEach { screw(it, face, side) }
        // a turned groove
        part(wire(circle(1.34, points = 120).map { point(it.x, it.y) }, thickness = 0.012, closed = true), Gold, move(z = face))
    }
}

/** Adds a plate polished on its back, held by the [screws] there, with the [jewels] arbors turn in. */
private fun ModelBuilder.bridge(outline: List<Vector2>, depth: Double, jewels: List<Jewel>, screws: List<Screw>) {
    val bevel = 0.016
    val holes = jewels.map { it.hole } + screws.map { it.hole }
    part(plate(outline, depth, holes, bevel), Steel)
    // up to where the edges are taken away
    part(stripes(listOf(outline.grown(-bevel)) + holes.map { it.grown(bevel) }), Steel, Back * move(z = depth / 2))
    jewels.forEach { jewel(it, -depth / 2, side = -1) }
    screws.forEach { screw(it, -depth / 2, side = -1) }
}

private fun ModelBuilder.bridges() {
    val depth = 0.08
    // over the barrel and the center wheel
    bridge(
        (arc(Vector2.ZERO, 1.38, 5.0, 138.0, points = 40) +
                listOf(Vector2(-0.55, 0.3), Vector2(-0.2, 0.17), Vector2(-0.17, -0.17), Vector2(0.17, -0.17), Vector2(0.22, 0.12))).rounded(0.12),
        depth,
        jewels = listOf(Jewel(Center.at, radius = 0.07)),
        screws = listOf(14.0, 128.0).map { Screw(polar(1.24, it)) }
    )
    // over the third, the fourth and the escape wheel
    bridge(
        (arc(Vector2.ZERO, 1.38, 250.0, 356.0, points = 32) +
                listOf(Vector2(0.4, 0.0), Vector2(0.27, -0.24), Vector2(-0.12, -0.42), Vector2(-0.52, -0.6), Vector2(-0.56, -0.98))).rounded(0.12),
        depth,
        jewels = listOf(Third, Fourth, Escape).map { Jewel(it.at) },
        screws = listOf(262.0, 305.0, 346.0).map { Screw(polar(1.22, it)) }
    )
    val back = -depth / 2
    // the wheels winding the mainspring
    group(place = move(z = back - 0.02)) {
        val ratchet = 0.36
        part(plate(cog(40, ratchet), depth = 0.04, bevel = 0.006), Silver, move(Barrel.at))
        part(plate(circle(0.2), depth = 0.012), Gold, move(Barrel.at, z = -0.022))
        val crown = 0.216
        val direction = 137.0
        val angle = meshed(0.0, 40, 24, direction)
        part(plate(cog(24, crown), depth = 0.04, bevel = 0.006), Silver, move(Barrel.at + polar(ratchet + crown, direction)) * Matrix44.rotateZ(angle))
        screw(Screw(Barrel.at, radius = 0.09), -0.052, side = -1)
        screw(Screw(Barrel.at + polar(ratchet + crown, direction), radius = 0.08), -0.042, side = -1)
    }
}

private fun ModelBuilder.balanceCock() {
    val outline = arc(Vector2.ZERO, 1.38, 146.0, 177.0, points = 12) +
            arc(Balance, 0.17, 195.0, 368.0, points = 20) +
            listOf(Vector2(-0.7, 0.3))
    // it stands on the main plate, as the balance is below it
    val foot = polar(1.19, 158.0)
    bridge(outline.rounded(0.08), depth = 0.07, jewels = listOf(Jewel(Balance, radius = 0.06)), screws = listOf(Screw(foot, radius = 0.07)))
    pin(foot, 0.12, 0.36, Steel, z = 0.2)
}

private const val CANNON_TEETH = 12
private const val MINUTE_TEETH = 36
private const val MINUTE_PINION_TEETH = 10
private const val HOUR_TEETH = 40
private const val MINUTE_WHEEL_DIRECTION = 20.0

/** What makes the hour hand 12 times slower than the minute one, below the dial. */
private fun ModelBuilder.motionWorks() {
    val distance = 0.5
    group("cannon") {
        part(plate(cog(CANNON_TEETH, distance * CANNON_TEETH / (CANNON_TEETH + MINUTE_TEETH)), depth = 0.03, bevel = 0.005), Steel, move(z = -0.02))
        pin(Vector2.ZERO, 0.04, 0.3, Steel, z = 0.08)
    }
    group("minute-wheel", move(polar(distance, MINUTE_WHEEL_DIRECTION))) {
        part(plate(cog(MINUTE_TEETH, distance * MINUTE_TEETH / (CANNON_TEETH + MINUTE_TEETH)), depth = 0.024, hole = 0.03, bevel = 0.005), Brass, move(z = -0.02))
        part(plate(cog(MINUTE_PINION_TEETH, distance * MINUTE_PINION_TEETH / (MINUTE_PINION_TEETH + HOUR_TEETH)), depth = 0.04, bevel = 0.005), Steel, move(z = 0.012))
    }
    group("hour-wheel") {
        part(plate(cog(HOUR_TEETH, distance * HOUR_TEETH / (MINUTE_PINION_TEETH + HOUR_TEETH)), depth = 0.024, hole = 0.07, bevel = 0.005), Gold, move(z = 0.014))
        part(plate(circle(0.075, points = 40), depth = 0.16, hole = 0.05, bevel = 0.005), Gold, move(z = 0.08))
    }
}

private fun ModelBuilder.dial() {
    val front = 0.02
    part(plate(circle(1.44, points = 120), depth = 2 * front, bevel = 0.008, dome = 0.35), Material(0x4A27B5, roughness = 0.3, metallic = 0.65))
    // the small dial of the seconds
    part(plate(circle(0.36), depth = 0.012, bevel = 0.003, dome = 0.5), Material(0x2C1580, roughness = 0.4, metallic = 0.5), move(Fourth.at, front))
    part(wire(circle(0.36).map { point(it.x, it.y) }, thickness = 0.016, closed = true), Gold, move(Fourth.at, front))
    val second = box(0.05, 0.008, 0.01)
    repeat(12) { part(second, Paper, move(Fourth.at, front + 0.006) * Matrix44.rotateZ(30.0 * it) * move(x = 0.31)) }
    val minute = box(0.05, 0.01, 0.01)
    val fifth = box(0.07, 0.026, 0.014)
    repeat(60) { part(if (it % 5 == 0) fifth else minute, if (it % 5 == 0) Gold else Paper, Matrix44.rotateZ(6.0 * it) * move(x = 1.35, z = front)) }
    // the hours, each a bar with a ridge
    val bar = hand(length = 0.17, tail = 0.17, width = 0.11, height = 0.05)
    repeat(12) {
        val angle = 90 - 30.0 * it
        // the small dial is there
        if (it == 6) return@repeat
        val at = polar(1.08, angle)
        if (it == 0) {
            listOf(-0.07, 0.07).forEach { x -> part(bar, Gold, move(at.x + x, at.y, front)) }
        } else {
            part(bar, Gold, move(at, front) * Matrix44.rotateZ(angle - 90))
        }
    }
}

private fun ModelBuilder.hourHand() {
    part(hand(length = 0.72, tail = 0.18, width = 0.22, height = 0.035), Silver)
    part(plate(circle(0.095, points = 40), depth = 0.03, hole = 0.045), Silver)
}

private fun ModelBuilder.minuteHand() {
    part(hand(length = 1.2, tail = 0.22, width = 0.17, height = 0.035), Silver)
    pin(Vector2.ZERO, 0.065, 0.06, Gold, z = 0.01)
}

private fun ModelBuilder.secondHand() {
    part(hand(length = 0.29, tail = 0.09, width = 0.05, height = 0.014), Material(0xFF7A1A, roughness = 0.3, glow = 0.3))
    pin(Vector2.ZERO, 0.028, 0.03, Gold)
}

/** The glass, and the ring holding it. */
private fun ModelBuilder.crystal() {
    val bezel = listOf(
        Vector2(1.46, 0.06), Vector2(1.5, 0.08), Vector2(1.58, 0.07), Vector2(1.68, 0.0), Vector2(1.72, -0.1), Vector2(1.7, -0.14),
        Vector2(1.46, -0.14), Vector2(1.44, -0.12), Vector2(1.46, 0.06)
    )
    part(turned(bezel.crisp(), sides = 120), Gold, Facing)
    glass(rise = 0.1)
}

/** Adds a slightly bulged glass, facing the front. */
private fun ModelBuilder.glass(rise: Double) {
    val profile = List(13) { (it / 12.0).let { part -> Vector2(1.46 * part, rise * (1 - part * part)) } }
    part(turned(profile, sides = 96), Glass.CRYSTAL.material, Facing)
}

/** The band around the movement, with the crown, and the bow for a chain. */
private fun ModelBuilder.case() {
    val band = listOf(
        Vector2(1.48, 0.28), Vector2(1.68, 0.28), Vector2(1.74, 0.2), Vector2(1.77, 0.0), Vector2(1.74, -0.24), Vector2(1.68, -0.32),
        Vector2(1.48, -0.32), Vector2(1.48, 0.28)
    )
    part(turned(band.crisp(), sides = 120), Gold, Facing)
    val up = Matrix44.rotateX(-90.0)
    part(slab(0.3, 0.3, 0.2), Gold, move(y = 1.8) * up)
    group(place = move(y = 2.0) * Matrix44.rotateZ(90.0)) {
        group("crown") { part(plate(cog(24, 0.19), depth = 0.2, bevel = 0.006), Gold, Turned) }
    }
    // from one side of the crown to the other
    part(
        wire(arc(0.36, -0.22 * PI, 1.22 * PI, points = 48), across = Vector3.UNIT_Z) { 0.045 },
        Gold,
        move(y = 2.06)
    )
}

private fun ModelBuilder.back() = group(place = Matrix44.rotateX(180.0)) {
    val ring = listOf(
        Vector2(1.38, 0.03), Vector2(1.42, 0.05), Vector2(1.56, 0.03), Vector2(1.68, -0.06), Vector2(1.68, -0.1), Vector2(1.4, -0.1), Vector2(1.38, 0.03)
    )
    part(turned(ring.crisp(), sides = 120), Gold, Facing)
    group(place = Matrix44.scale(0.96, 0.96, 1.0)) { glass(rise = 0.04) }
}
