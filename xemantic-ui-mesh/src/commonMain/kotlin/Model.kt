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

import org.openrndr.math.Matrix44
import org.openrndr.math.Vector3

/**
 * Puts parts together into a model.
 *
 * @see model
 */
public class ModelBuilder {

    internal class Node(
        val name: String?,
        val place: Matrix44,
        val part: Pair<Mesh, Material>?,
        val children: List<Node>
    )

    internal val nodes = mutableListOf<Node>()

    /** Adds a part of the given shape and material. */
    public fun part(shape: Mesh, material: Material, place: Matrix44 = Matrix44.IDENTITY) {
        nodes += Node(name = null, place, part = shape to material, children = emptyList())
    }

    /** Adds parts belonging together, placed within the [place], and called the [name] by what moves them, if anything does. */
    public fun group(name: String? = null, place: Matrix44 = Matrix44.IDENTITY, build: ModelBuilder.() -> Unit) {
        nodes += Node(name, place, part = null, children = ModelBuilder().apply(build).nodes)
    }

}

/**
 * A 3D model: a [glTF](https://www.khronos.org/gltf/) binary (`.glb`), worked out instead of read from a file,
 * so that it is the same on each platform, without a resource to load.
 *
 * All of it is in a group called `model`.
 */
public fun model(build: ModelBuilder.() -> Unit): ByteArray {
    val data = Bytes()
    val views = mutableListOf<String>()
    val accessors = mutableListOf<String>()
    val materials = mutableListOf<Material>()
    val shapes = mutableListOf<Mesh>()
    val meshes = mutableListOf<Pair<Mesh, Material>>()
    val nodes = mutableListOf<String>()

    /** Adds what the [write] writes as a view of the data, with the accessor telling what is there, and gives its index. */
    fun accessor(target: Int, description: String, write: () -> Unit) {
        val start = data.size
        write()
        views += """{ "buffer": 0, "byteOffset": $start, "byteLength": ${data.size - start}, "target": $target }"""
        accessors += """{ "bufferView": ${views.lastIndex}, $description }"""
        while (data.size % 4 != 0) data.byte(0)
    }

    fun shape(shape: Mesh): Int {
        val known = shapes.indexOfFirst { it === shape }
        if (known >= 0) return known
        shapes += shape
        val count = shape.positions.size
        fun corner(pick: (List<Double>) -> Double) =
            listOf(Vector3::x, Vector3::y, Vector3::z).map { axis -> pick(shape.positions.map(axis)).toFloat() }
        accessor(
            target = 34962,
            description = """"componentType": 5126, "count": $count, "type": "VEC3", """ +
                    """"min": ${corner { it.min() }}, "max": ${corner { it.max() }}"""
        ) { shape.positions.forEach(data::vector) }
        accessor(34962, """"componentType": 5126, "count": $count, "type": "VEC3"""") { shape.normals.forEach(data::vector) }
        // 16 bits tell the points of most of the shapes, and take half of the space
        val short = count <= 0xffff
        accessor(34963, """"componentType": ${if (short) 5123 else 5125}, "count": ${shape.indices.size}, "type": "SCALAR"""") {
            shape.indices.forEach(if (short) data::short else data::int)
        }
        return shapes.lastIndex
    }

    fun add(node: ModelBuilder.Node): Int {
        val children = node.children.map(::add)
        val name = node.name?.let { """"name": "$it", """ }.orEmpty()
        val mesh = node.part?.let { part ->
            shape(part.first)
            if (part.second !in materials) materials += part.second
            var index = meshes.indexOfFirst { it.first === part.first && it.second == part.second }
            if (index < 0) {
                meshes += part
                index = meshes.lastIndex
            }
            """"mesh": $index, """
        }.orEmpty()
        // glTF knows no empty list
        val nested = if (children.isEmpty()) "" else """"children": $children, """
        nodes += """{ $name$mesh$nested"matrix": ${node.place.columns.map { it.toFloat() }} }"""
        return nodes.lastIndex
    }

    val root = add(ModelBuilder().apply { group("model", build = build) }.nodes.single())
    val json = """
        {
          "asset": { "version": "2.0" },
          "extensionsUsed": ["KHR_materials_clearcoat", "KHR_materials_emissive_strength"],
          "scene": 0,
          "scenes": [{ "nodes": [$root] }],
          "nodes": $nodes,
          "meshes": ${
              meshes.map { [mesh, material] ->
                  val first = shapes.indexOfFirst { it === mesh } * 3
                  """{ "primitives": [{ "attributes": { "POSITION": $first, "NORMAL": ${first + 1} }, """ +
                          """"indices": ${first + 2}, "material": ${materials.indexOf(material)} }] }"""
              }
          },
          "materials": ${materials.map { it.json() }},
          "accessors": $accessors,
          "bufferViews": $views,
          "buffers": [{ "byteLength": ${data.size} }]
        }
    """.trimIndent().encodeToByteArray()
    val text = json + ByteArray((4 - json.size % 4) % 4) { ' '.code.toByte() }
    val header = Bytes().apply {
        int(0x46546C67) // glTF
        int(2) // the version
        int(12 + 8 + text.size + 8 + data.size)
        int(text.size)
        int(0x4E4F534A) // JSON
    }
    val dataHeader = Bytes().apply {
        int(data.size)
        int(0x004E4942) // BIN
    }
    return header.toByteArray() + text + dataHeader.toByteArray() + data.toByteArray()
}

private fun Material.json(): String {
    val extensions = buildList {
        if (varnish) add(""""KHR_materials_clearcoat": { "clearcoatFactor": 1, "clearcoatRoughnessFactor": 0.05 }""")
        if (glow > 0) add(""""KHR_materials_emissive_strength": { "emissiveStrength": $glow }""")
    }
    val called = name?.let { """"name": "$it", """ }.orEmpty()
    return """{ $called"pbrMetallicRoughness": { "baseColorFactor": ${light + alpha}, """ +
            """"metallicFactor": $metallic, "roughnessFactor": $roughness }, """ +
            (if (glow > 0) """"emissiveFactor": $light, """ else "") +
            """"alphaMode": "${if (alpha < 1) "BLEND" else "OPAQUE"}", "extensions": { ${extensions.joinToString()} } }"""
}

/** The numbers of the matrix one column after another, as glTF and Filament have them, and not row by row. */
public val Matrix44.columns: DoubleArray get() = transposed.toDoubleArray()

/** The matrix of the [columns]. */
public fun matrixOf(columns: DoubleArray): Matrix44 = Matrix44.fromDoubleArray(columns).transposed
