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

import com.xemantic.kotlin.test.assert
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.mesh.columns
import com.xemantic.ui.mesh.move
import com.xemantic.ui.mesh.turned
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.test.Test

/**
 * Filament ends the whole process on some of the models which are broken, so what it is given is checked here.
 */
class IllustrationTest {

    private val features = Destination.Feature.entries

    private val illustrations = features.map { it.illustration } + locomotiveIllustration()

    private fun ByteArray.int(at: Int): Int =
        (0..3).sumOf { (this[at + it].toInt() and 0xff) shl (8 * it) }

    private fun ByteArray.json() = decodeToString(20, 20 + int(12))

    @Test
    fun `should be a glTF binary of two chunks as long as they tell`() {
        // when
        val models = illustrations.map { it.model }

        // then
        models.forEach { model ->
            val text = model.int(12)
            val data = model.int(20 + text)
            assert(model.decodeToString(0, 4) == "glTF")
            assert(model.int(4) == 2)
            assert(model.int(8) == model.size)
            assert(model.decodeToString(16, 20) == "JSON")
            assert(text % 4 == 0)
            assert(data % 4 == 0)
            assert(20 + text + 8 + data == model.size)
        }
    }

    @Test
    fun `should have no number which is none`() {
        // when
        val texts = illustrations.map { it.model.json() }

        // then
        assert(texts.none { "NaN" in it || "Infinity" in it })
    }

    @Test
    fun `should move only what is in the model and the same groups all the time`() {
        illustrations.forEach { illustration ->
            // when
            val moved = illustration.motion(0.0).keys

            // then
            val json = illustration.model.json()
            assert(moved.all { "\"name\": \"$it\"" in json })
            assert(listOf(0.5, 3.0, 7.7, 100.0).all { illustration.motion(it).keys == moved })
            assert(listOf(0.0, 3.0, 100.0).all { at -> illustration.motion(at).values.all { it.columns.all(Double::isFinite) } })
        }
    }

    @Test
    fun `should have the triangles of a hand turned to the outside of it`() {
        // when
        val shape = hand(length = 1.0, tail = 0.3, width = 0.2, height = 0.1)

        // then
        assert(shape.indices.chunked(3).all { [first, second, third] ->
            val start = shape.positions[first]
            val outside = (shape.positions[second] - start) cross (shape.positions[third] - start)
            outside dot shape.normals[first] > 0
        })
    }

    @Test
    fun `should turn the second hand of the watch 60 times faster than the minute wheel`() {
        // given
        val motion = Destination.Feature.TIME.illustration.motion
        // of a rotation around the axis of the watch, in degrees
        fun angle(name: String, seconds: Double) = motion(seconds).getValue(name).columns.let { atan2(it[1], it[0]) * 180 / PI }

        // when
        val center = angle("center", 1.0) - angle("center", 0.0)
        val second = angle("second", 1.0) - angle("second", 0.0)

        // then
        assert(center < 0) // clockwise
        assert(abs(second / center - 60) < 0.001)
    }

    @Test
    fun `should look at each model in parallel from in front of all of it`() {
        illustrations.forEach { illustration ->
            // when
            val cameras = listOf(0.0, 9.0, 20.0, 1000.0).map { illustration.camera(it) }

            // then
            assert(cameras.all { it.parallelHeight != null && it.near > 0 && it.near < it.far })
            assert(cameras.all { listOf(it.eye.x, it.eye.y, it.eye.z).all(Float::isFinite) })
        }
    }

    @Test
    fun `should have the lamp shining only for as long as the bulb is screwed in and never switched at once`() {
        // given
        val lamp = Destination.Feature.FILAMENT.illustration.lamp!!

        // when
        val [screwedIn, takenOut, screwedInAgain] = listOf(0.0, 9.0, 14.0).map(lamp.brightness)
        val brightnesses = List(40 * 60) { lamp.brightness(it / 60.0) } // each frame

        // then
        assert(screwedIn == 1.0)
        assert(takenOut == 0.0)
        assert(screwedInAgain == 1.0)
        assert(brightnesses.all { it in 0.0..1.0 })
        assert(brightnesses.zipWithNext().all { [before, after] -> abs(after - before) < 0.5 })
    }

    @Test
    fun `should have the lamp in a group of the model`() {
        illustrations.forEach { illustration ->
            // when
            val lamp = illustration.lamp ?: return@forEach

            // then
            assert("\"name\": \"${lamp.group}\"" in illustration.model.json())
        }
    }

    @Test
    fun `should have each kind of glass named in a model`() {
        // when
        val texts = illustrations.map { it.model.json() }

        // then
        assert(Glass.entries.all { glass -> texts.any { "\"name\": \"${glass.material.name}\"" in it } })
    }

    @Test
    fun `should have the beer seen through and nothing in front of it hiding it`() {
        // when
        val json = Destination.Feature.BEERCSS.illustration.model.json()

        // then
        assert("\"name\": \"glass-beer\"" in json)
        // glass bending what is behind it shows only what is opaque there, so the beer would be gone
        assert(Glass.MUG.thickness == 0.0)
    }

}
