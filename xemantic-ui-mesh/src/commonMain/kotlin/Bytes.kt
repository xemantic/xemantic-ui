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

import org.openrndr.math.Vector3

/** Numbers written one after another, as glTF and the graphics cards have them, the least significant byte first. */
public class Bytes {

    private var bytes = ByteArray(1024)

    public var size: Int = 0
        private set

    public fun byte(value: Int) {
        if (size == bytes.size) bytes = bytes.copyOf(size * 2)
        bytes[size++] = value.toByte()
    }

    public fun short(value: Int) {
        byte(value)
        byte(value shr 8)
    }

    public fun int(value: Int) {
        short(value)
        short(value shr 16)
    }

    public fun float(value: Double) {
        int(value.toFloat().toRawBits())
    }

    public fun vector(vector: Vector3) {
        float(vector.x)
        float(vector.y)
        float(vector.z)
    }

    public fun toByteArray(): ByteArray = bytes.copyOf(size)

}
