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

import com.xemantic.kotlin.test.assert
import org.openrndr.math.Matrix44
import org.openrndr.math.transforms.scale
import kotlin.test.Test

class ModelTest {

    private fun ByteArray.int(at: Int): Int =
        (0..3).sumOf { (this[at + it].toInt() and 0xff) shl (8 * it) }

    @Test
    fun `should write a glTF binary of two chunks as long as they tell`() {
        // when
        val model = model { group("box") { part(box(1.0, 2.0, 3.0), Material(0xff8000)) } }

        // then
        val text = model.int(12)
        val data = model.int(20 + text)
        assert(model.decodeToString(0, 4) == "glTF")
        assert(model.int(4) == 2)
        assert(model.int(8) == model.size)
        assert(text % 4 == 0)
        assert(data % 4 == 0)
        assert(20 + text + 8 + data == model.size)
        assert("\"name\": \"box\"" in model.decodeToString(20, 20 + text))
    }

    @Test
    fun `should write the triangles of a shape of more points than 16 bits tell`() {
        // given
        val path = List(4000) { point(it * 0.01, 0.0) }
        val shape = wire(path, thickness = 0.1)
        assert(shape.positions.size > 65536)

        // when
        val model = model { part(shape, Material(0xffffff)) }

        // then
        // the indices are the last ones written, each of 32 bits
        val start = model.size - shape.indices.size * 4
        val written = shape.indices.indices.map { model.int(start + 4 * it) }
        assert(written == shape.indices)
    }

    @Test
    fun `should tell the place of a part to Filament column by column`() {
        // when
        val place = move(x = 1.0) * Matrix44.scale(2.0, 2.0, 2.0) * move(y = 3.0)

        // then
        assert(place.columns.toList().takeLast(4) == listOf(1.0, 6.0, 0.0, 1.0))
        assert(matrixOf(place.columns) == place)
    }

    @Test
    fun `should tell the name of a material only where it has one`() {
        // when
        val named = model { part(box(1.0, 1.0, 1.0), Material(0xFFFFFF, name = "glass")) }.decodeToString()
        val nameless = model { part(box(1.0, 1.0, 1.0), Material(0xFFFFFF)) }.decodeToString()

        // then
        assert("\"materials\": [{ \"name\": \"glass\", " in named)
        assert("\"materials\": [{ \"pbrMetallicRoughness\"" in nameless)
    }

}
