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

import com.xemantic.ui.mesh.Bytes
import com.xemantic.ui.mesh.Material
import io.github.erkko68.filament.Box
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.IndexBuffer
import io.github.erkko68.filament.RenderableManager
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.VertexBuffer
import org.openrndr.math.Vector3
import kotlin.math.sqrt
import io.github.erkko68.filament.Material as Shader

/** The shader of the lines, and of the ground between them, `grid` of `src/jvmMaterials`, compiled by the build. */
internal expect val gridShader: ByteArray

/** How long each side of a cell of the grid is, in meters: a thing stands in the middle of one. */
internal const val SQUARE = 3.2

/** How far the grid gets from the middle of the scene, in meters: farther than a camera in parallel sees, so there is no end of it. */
private const val EDGE = 60.0

private val Ground = Material(0x2E2550)
private val Line = Material(0xA98CFF)

/** An endless grid of lines at the height of the [ground] of the scene: there is no image of it, a shader works them out. */
internal class Grid(engine: Engine, scene: Scene, ground: Double) {

    // what is made is destroyed in the reverse order
    private val made = ArrayDeque<() -> Unit>()

    private fun <T> T.destroyedBy(destroy: (T) -> Unit): T = also { made.addFirst { destroy(it) } }

    init {
        val shader = checkNotNull(Shader.Builder().payload(gridShader).build(engine)) {
            "Not a material of this version of Filament"
        }.destroyedBy(engine::destroy)
        val material = shader.createInstance().destroyedBy(engine::destroy)
        listOf("ground" to Ground, "line" to Line).forEach { [name, color] ->
            val [red, green, blue] = color.light.map(Double::toFloat)
            material.setParameter(name, red, green, blue)
        }
        material.setParameter("cell", SQUARE.toFloat())
        val vertices = VertexBuffer.Builder()
            .bufferCount(1)
            .vertexCount(4)
            .attribute(VertexBuffer.VertexAttribute.POSITION, 0, VertexBuffer.AttributeType.FLOAT3, 0, 28)
            .attribute(VertexBuffer.VertexAttribute.TANGENTS, 0, VertexBuffer.AttributeType.FLOAT4, 12, 28)
            .build(engine)
            .destroyedBy(engine::destroy)
        val corners = Bytes()
        listOf(-1 to 1, 1 to 1, 1 to -1, -1 to -1).forEach { [x, z] ->
            corners.vector(Vector3(x * EDGE, ground, z * EDGE))
            // the normal, told by what turns the z axis to it: a quarter around the x axis
            listOf(-sqrt(0.5), 0.0, 0.0, sqrt(0.5)).forEach(corners::float)
        }
        vertices.setBufferAt(engine, 0, corners.toByteArray())
        val indices = IndexBuffer.Builder()
            .indexCount(6)
            .bufferType(IndexBuffer.IndexType.USHORT)
            .build(engine)
            .destroyedBy(engine::destroy)
        indices.setBuffer(engine, Bytes().apply { listOf(0, 1, 2, 0, 2, 3).forEach(::short) }.toByteArray())
        val plane = engine.entityManager.create().destroyedBy {
            scene.remove(it)
            engine.destroy(it)
            engine.entityManager.destroy(it)
        }
        RenderableManager.Builder(1)
            .boundingBox(Box(floatArrayOf(0f, ground.toFloat(), 0f), floatArrayOf(EDGE.toFloat(), 0.01f, EDGE.toFloat())))
            .geometry(0, RenderableManager.PrimitiveType.TRIANGLES, vertices, indices)
            .material(0, material)
            .castShadows(false)
            .receiveShadows(true)
            .build(engine, plane)
        scene.addEntity(plane)
    }

    fun destroy() = made.forEach { it() }

}
