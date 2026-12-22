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
import com.xemantic.ui.mesh.box
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.plate
import com.xemantic.ui.mesh.point
import com.xemantic.ui.mesh.rounded
import com.xemantic.ui.mesh.wire
import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.transforms.rotateZ
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

private const val WHEEL_RADIUS = 0.6
private const val FRONT = -7.4
private const val BACK = -13.9

/** Its middle. */
internal const val TENDER = -10.7

/** Where its axles are. */
private val Axles = List(4) { -8.3 - 1.6 * it }

private val Coal = Material(0x15151A, roughness = 0.38)

/** Has the wheels of the tender turned after so many meters. */
internal fun MutableMap<String, Matrix44>.tenderWheels(way: Double) =
    Axles.indices.forEach { put("tender-$it", Matrix44.rotateZ((-way / WHEEL_RADIUS * 180 / PI) % 360)) }

/** What the locomotive lives on: the coal, sliding down to the shovel, and the water around and below it. */
internal fun ModelBuilder.tender() {
    with(WheelShape(WHEEL_RADIUS, spokes = 12)) { Axles.forEachIndexed { index, x -> axle("tender-$index", x, Green) } }

    // the frames are on the outer side of the wheels here, where nothing is in the way of looking after the axle boxes
    val arches = Axles.dropLast(1).map { rectangle(it - 1.25, 0.72, it - 0.35, 1.06).rounded(0.16) }
    val frame = listOf(
        Vector2(FRONT, 1.38), Vector2(FRONT, 0.8), Vector2(Axles.first() + 0.45, 0.5), Vector2(Axles.last() - 0.45, 0.5), Vector2(BACK, 0.8), Vector2(BACK, 1.38)
    )
    listOf(-1, 1).forEach { side ->
        part(plate(frame, depth = 0.04, arches, bevel = 0.008), Iron, move(z = side * 1.02))
        Axles.forEach { x ->
            part(box(0.26, 0.3, 0.16), Iron, move(x, WHEEL_RADIUS, side * 1.09))
            part(drum(0.08, 0.04), Brass, move(x, WHEEL_RADIUS, side * 1.18) * Facing)
            spring(x, WHEEL_RADIUS + 0.2, side * 1.12)
        }
        // the way up to the footplate
        part(box(0.36, 0.035, 0.22), Iron, move(FRONT - 0.25, 0.55, side * 1.2))
        part(box(0.03, 0.85, 0.03), Iron, move(FRONT - 0.25, 0.95, side * 1.28))
    }
    beam(rectangle(-1.33, 1.36, 1.33, 1.46), BACK, FRONT, Iron)
    bufferBeam(BACK - 0.02, facing = -1)

    // the tank
    val bulkhead = -11.9
    beam(rectangle(-1.3, 1.46, 1.3, 2.55).rounded(0.05), BACK + 0.1, FRONT - 0.15, Green, bevel = 0.02)
    beam(rectangle(-1.27, 2.5, 1.27, 2.68), BACK + 0.12, bulkhead, Iron)
    val side = listOf(Vector2(1.28, 2.5), Vector2(1.28, 2.95)) + arc(Vector2(1.44, 2.95), 0.16, 180.0, 120.0, points = 8).drop(1)
    listOf(-1, 1).forEach { sign ->
        val board = sheet(side, 0.035).map { Vector2(sign * it.x, it.y) }
        beam(board, BACK + 0.1, FRONT - 0.15, Green)
        rod(point(BACK + 0.1, 3.09, sign * 1.36), point(FRONT - 0.15, 3.09, sign * 1.36), 0.035, Gold)
        // a line around it, as on the cab
        val line = rectangle(BACK + 0.25, 1.62, FRONT - 0.3, 2.75).rounded(0.12)
        part(wire(line.map { point(it.x, it.y) }, thickness = 0.02, closed = true), Gold, move(z = sign * 1.302))
        part(wire(listOf(point(FRONT - 0.12, 1.55), point(FRONT - 0.12, 2.9)), thickness = 0.035), Silver, move(z = sign * 1.3))
    }
    listOf(bulkhead, BACK + 0.12).forEach { x -> beam(rectangle(-1.28, 2.4, 1.28, 3.0), x - 0.02, x + 0.02, Green) }
    beam(rectangle(-1.28, 1.6, 1.28, 2.5), FRONT - 0.17, FRONT - 0.13, Green)
    // where the water is filled in, and the way up there
    part(drum(0.27, 0.22, bevel = 0.03), Iron, move(-12.9, 2.78))
    part(box(0.06, 0.05, 0.62), Steel, move(-12.9, 2.9))
    listOf(-0.2, 0.2).forEach { z -> rod(point(BACK - 0.02, 1.3, z), point(BACK - 0.02, 3.05, z), 0.035, Iron) }
    repeat(6) { rod(point(BACK - 0.02, 1.5 + 0.25 * it, -0.2), point(BACK - 0.02, 1.5 + 0.25 * it, 0.2), 0.03, Iron) }
    lampAtTheBack()

    // a heap, the lower the closer to the shovel, as they have used some of it
    val random = Random(1929)
    val rear = bulkhead + 0.12
    val front = FRONT - 0.3
    part(
        assembled {
            repeat(760) {
                // most of it at the back
                val part = random.nextDouble().let { it * (0.35 + 0.65 * it) }
                val z = random.nextDouble(-1.0, 1.0)
                val top = 2.62 + 0.75 * (1 - part * part) * (1 - 0.55 * abs(z) * abs(z))
                val size = random.nextDouble(0.07, 0.15)
                add(lump(random, size), move(rear + (front - rear) * part, max(2.6, top - random.nextDouble(0.0, 0.12)), z * 1.12))
            }
        },
        Coal
    )
    // what is below the lumps, seen between them
    beam(rectangle(-1.26, 2.54, 1.26, 2.58), bulkhead, FRONT - 0.17, Coal)
    val slope = List(9) { it / 8.0 }.map { Vector2(rear + 0.3 + (front - rear - 0.3) * it, 2.5 + 0.55 * (1 - it * it)) }
    part(plate(slope + listOf(Vector2(front, 2.45), Vector2(rear + 0.1, 2.45)), depth = 1.2, bevel = 0.02), Coal)
}

/** The red one, telling whoever comes from behind that this is the end of the train. */
private fun ModelBuilder.lampAtTheBack() {
    part(box(0.17, 0.24, 0.19), Iron, move(BACK - 0.12, 1.55, 0.87))
    part(drum(0.07, 0.04), Material(0xFF2030, glow = 1.5), move(BACK - 0.21, 1.57, 0.87) * Rolled)
}
