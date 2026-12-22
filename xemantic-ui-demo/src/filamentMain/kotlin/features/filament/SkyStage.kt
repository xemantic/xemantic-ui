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
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.IndexBuffer
import io.github.erkko68.filament.MaterialInstance
import io.github.erkko68.filament.RenderTarget
import io.github.erkko68.filament.RenderableManager
import io.github.erkko68.filament.Renderer
import io.github.erkko68.filament.Texture
import io.github.erkko68.filament.TextureSampler
import io.github.erkko68.filament.VertexBuffer
import io.github.erkko68.filament.Viewport
import io.github.erkko68.filament.gltfio.AlphaMode
import io.github.erkko68.filament.gltfio.MaterialKey
import io.github.erkko68.filament.gltfio.UV_MAP_SIZE
import io.github.erkko68.filament.gltfio.UvSet
import io.github.erkko68.filament.gltfio.createUbershaderProvider
import io.github.erkko68.filament.utils.IBLPrefilterContext
import org.openrndr.math.Vector3
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

/** How many pixels each side of the cube the sky is rendered to has, a power of two. */
private const val SIDE = 256

/** How many times blurred the sky is, for what is rough. */
private const val BLURS = 5

/** The clouds are slow: more frames than these would not be seen. */
private val Pace = 30.milliseconds

/**
 * Where the sky is rendered: a scene of its own, looked at from its middle in all the six directions, the images being a cube around it.
 *
 * What is far away is triangles with the colors of the [Dusk],
 * while the clouds are two layers of a repeated texture, the graphics card moving it,
 * at a speed of its own each, so that they never look the same.
 * The cube is then blurred, also by the graphics card, for the rough materials to reflect.
 */
internal class SkyStage private constructor(
    private val engine: Engine
) {

    // what is made is destroyed in the reverse order
    private val made = ArrayDeque<() -> Unit>()

    private fun <T> T.destroyedBy(destroy: (T) -> Unit): T = also { made.addFirst { destroy(it) } }

    /** The sky as it is seen. */
    val sky: Texture = cube(
        levels = SIDE.countTrailingZeroBits() + 1,
        // the blurring starts with a smaller sky
        Texture.Usage.BLIT_SRC or Texture.Usage.BLIT_DST or Texture.Usage.GEN_MIPMAPPABLE
    )

    /** The sky as it is reflected, blurred the more the smaller the level is. */
    val reflections: Texture = cube(BLURS)

    /** What the clouds were rendered at. */
    var time: Duration = Duration.ZERO
        private set

    private var isRendered = false

    private var users = 0

    private val scene = engine.createScene().destroyedBy(engine::destroy)

    private val renderer = engine.createRenderer().destroyedBy(engine::destroy).also {
        // what is there before may be no number at all, which is still none with something opaque blended over it
        it.clearOptions = Renderer.ClearOptions().apply { clear = true }
    }

    private val materials = createUbershaderProvider(engine).destroyedBy {
        it.destroyMaterials()
        it.destroy()
    }

    private val prefilter = IBLPrefilterContext(engine).destroyedBy { it.destroy() }

    private val blur = IBLPrefilterContext.SpecularFilter(
        prefilter,
        // the only thing small and bright in the sky is the sun, whose light is not only reflected from there: more samples would not be seen
        IBLPrefilterContext.SpecularFilter.Config(sampleCount = 64, levelCount = BLURS)
    ).destroyedBy { it.destroy() }

    private val clouds = listOf(
        Clouds(alpha = 0.9f, scale = 0.25, east = 0.12, north = 0.03),
        Clouds(alpha = 0.6f, scale = 0.43, east = 0.20, north = -0.04)
    )

    // from the farthest to the closest, the clouds being between the sky and the hills
    private val backdrop = Layer(skyBackdrop(), order = 0)
    private val farHills = Layer(farHills(), order = 3)
    private val land = Layer(land(), order = 4)
    private val nearHills = Layer(nearHills(), order = 5)

    private val views = Texture.CubemapFace.entries.map(::view)

    init {
        val side = 256
        val density = Texture.Builder()
            .width(side)
            .height(side)
            .levels(side.countTrailingZeroBits() + 1)
            .sampler(Texture.Sampler.SAMPLER_2D)
            .format(Texture.InternalFormat.RGBA8)
            .usage(
                Texture.Usage.DEFAULT or Texture.Usage.COLOR_ATTACHMENT or
                        Texture.Usage.BLIT_SRC or Texture.Usage.BLIT_DST or Texture.Usage.GEN_MIPMAPPABLE
            )
            .build(engine)
            .destroyedBy(engine::destroy)
        val puffs = paintClouds(side)
        density.setImage(engine, 0, Texture.PixelBufferDescriptor(puffs, puffs.size, Texture.Format.RGBA, Texture.Type.UBYTE))
        density.generateMipmaps(engine)

        val dome = Dome()
        clouds.forEachIndexed { index, layer ->
            layer.material.setParameter(
                "baseColorMap",
                density,
                TextureSampler(TextureSampler.MinFilter.LINEAR_MIPMAP_LINEAR, TextureSampler.MagFilter.LINEAR, TextureSampler.WrapMode.REPEAT)
            )
            show(dome.vertices, dome.indices, layer.material, order = 1 + index)
        }
        paint()
    }

    /** Adds what is all around the camera, the lower [order] being behind the higher one, from 0 to 5. */
    private fun show(vertices: VertexBuffer, indices: IndexBuffer, material: MaterialInstance, order: Int) {
        val entity = engine.entityManager.create().destroyedBy {
            scene.remove(it)
            engine.destroy(it)
            engine.entityManager.destroy(it)
        }
        RenderableManager.Builder(1)
            .geometry(0, RenderableManager.PrimitiveType.TRIANGLES, vertices, indices)
            .material(0, material)
            // all of it is as far away, so there is nothing else to tell the order by
            .priority(order)
            .culling(false)
            .castShadows(false)
            .receiveShadows(false)
            .build(engine, entity)
        scene.addEntity(entity)
    }

    /** Gives all there is its colors. */
    private fun paint() {
        backdrop.paint(Dusk::sky)
        farHills.paint { Dusk.farHills }
        nearHills.paint { Dusk.nearHills }
        land.paint { Dusk.land(it.y) }
        clouds.zip(Dusk.clouds) { layer, color -> layer.paint(color) }
    }

    /** Has the clouds where they are at the [now], unless they are there already, or all but there. */
    fun render(now: Duration) {
        if (isRendered && now < time + Pace) return
        isRendered = true
        time = now
        val seconds = now.toDouble(DurationUnit.SECONDS)
        clouds.forEach { it.move(seconds) }
        views.forEach(renderer::renderStandaloneView)
        blur(sky, reflections)
    }

    private fun cube(levels: Int, usage: Int = Texture.Usage.NONE): Texture = Texture.Builder()
        .width(SIDE)
        .height(SIDE)
        .levels(levels)
        .sampler(Texture.Sampler.SAMPLER_CUBEMAP)
        // brighter than white, and each browser with WebGL 2 Filament runs in renders to it
        .format(Texture.InternalFormat.R11F_G11F_B10F)
        .usage(Texture.Usage.SAMPLEABLE or Texture.Usage.COLOR_ATTACHMENT or usage)
        .build(engine)
        .destroyedBy(engine::destroy)

    private fun view(face: Texture.CubemapFace) = engine.createView().destroyedBy(engine::destroy).also { view ->
        val eye = engine.entityManager.create().destroyedBy {
            engine.destroyCameraComponent(it)
            engine.entityManager.destroy(it)
        }
        val camera = engine.createCamera(eye)
        camera.setProjection(90.0, 1.0, 0.1, 100.0)
        // the light is rendered as it is
        camera.setExposure(1f)
        // only OpenGL has the first row of what is rendered at the bottom, as the images of a cube are to have it
        if (engine.backend != Engine.Backend.OPENGL) camera.setScaling(1.0, -1.0)
        // the images of a cube are upside down
        val (forward, up) = when (face) {
            Texture.CubemapFace.POSITIVE_X -> Vector3.UNIT_X to -Vector3.UNIT_Y
            Texture.CubemapFace.NEGATIVE_X -> -Vector3.UNIT_X to -Vector3.UNIT_Y
            Texture.CubemapFace.POSITIVE_Y -> Vector3.UNIT_Y to Vector3.UNIT_Z
            Texture.CubemapFace.NEGATIVE_Y -> -Vector3.UNIT_Y to -Vector3.UNIT_Z
            Texture.CubemapFace.POSITIVE_Z -> Vector3.UNIT_Z to -Vector3.UNIT_Y
            Texture.CubemapFace.NEGATIVE_Z -> -Vector3.UNIT_Z to -Vector3.UNIT_Y
        }
        camera.lookAt(0.0, 0.0, 0.0, forward.x, forward.y, forward.z, up.x, up.y, up.z)
        view.scene = scene
        view.camera = camera
        view.viewport = Viewport(0, 0, SIDE, SIDE)
        view.isPostProcessingEnabled = false
        view.renderTarget = RenderTarget.Builder()
            .texture(RenderTarget.AttachmentPoint.COLOR, sky)
            .face(RenderTarget.AttachmentPoint.COLOR, face)
            .build(engine)
            .destroyedBy(engine::destroy)
    }

    /** The material of what gives light instead of reflecting it, of the colors of its vertices. */
    private fun material(textured: Boolean): MaterialInstance = checkNotNull(
        materials.createMaterialInstance(
            MaterialKey().apply {
                unlit = true
                doubleSided = true
                alphaMode = AlphaMode.BLEND
                hasVertexColors = true
                hasBaseColorTexture = textured
                hasTextureTransforms = textured
            },
            Array(UV_MAP_SIZE) { UvSet.UNUSED }
        )
    ) { "No material for the sky" }.destroyedBy(engine::destroy)

    /** A part of the sky far away, the lower [order] being behind the higher one. */
    private inner class Layer(private val shape: SkyShape, order: Int) {

        private val vertices = VertexBuffer.Builder()
            .bufferCount(2)
            .vertexCount(shape.directions.size)
            .attribute(VertexBuffer.VertexAttribute.POSITION, 0, VertexBuffer.AttributeType.FLOAT3, 0, 12)
            // the material asks for both, and does not use them
            .attribute(VertexBuffer.VertexAttribute.UV0, 0, VertexBuffer.AttributeType.FLOAT2, 0, 12)
            .attribute(VertexBuffer.VertexAttribute.UV1, 0, VertexBuffer.AttributeType.FLOAT2, 0, 12)
            .attribute(VertexBuffer.VertexAttribute.COLOR, 1, VertexBuffer.AttributeType.FLOAT4, 0, 16)
            .build(engine)
            .destroyedBy(engine::destroy)

        init {
            val indices = IndexBuffer.Builder()
                .indexCount(shape.indices.size)
                .bufferType(IndexBuffer.IndexType.USHORT)
                .build(engine)
                .destroyedBy(engine::destroy)
            indices.setBuffer(engine, Bytes().apply { shape.indices.forEach(::short) }.toByteArray())
            vertices.setBufferAt(engine, 0, shape.positions())
            val material = material(textured = false)
            // multiplied by the colors of the vertices, and black if it is not told
            material.setParameter("baseColorFactor", 1f, 1f, 1f, 1f)
            show(vertices, indices, material, order)
        }

        fun paint(color: (Vector3) -> Vector3) = vertices.setBufferAt(engine, 1, shape.colors(color))

    }

    /**
     * A layer of clouds.
     *
     * @param scale how many times the texture is repeated within as far as the layer is high.
     * @param east how far it drifts in a second, and [north] as well.
     */
    private inner class Clouds(
        private val alpha: Float,
        private val scale: Double,
        private val east: Double,
        private val north: Double
    ) {

        val material: MaterialInstance = material(textured = true)

        fun paint(color: Vector3) {
            material.setParameter(
                "baseColorFactor", color.x.toFloat(), color.y.toFloat(), color.z.toFloat(), alpha
            )
        }

        fun move(seconds: Double) {
            // within a single repetition, or a day later there would be no precision left
            fun shift(speed: Double) = (-speed * scale * seconds).mod(1.0).toFloat()
            // row by row, unlike any other matrix of Filament: the material has it on the right side of what it multiplies
            material.setParameter(
                "baseColorUvMatrix",
                MaterialInstance.FloatElement.MAT3,
                floatArrayOf(scale.toFloat(), 0f, shift(east), 0f, scale.toFloat(), shift(north), 0f, 0f, 1f),
                0, 1
            )
        }

    }

    /** What the clouds are on: the half of a ball above the horizon, its texture being the one of a flat layer above. */
    private inner class Dome {

        private val corners = cloudDome()

        val vertices: VertexBuffer = VertexBuffer.Builder()
            .bufferCount(1)
            .vertexCount(corners.vertexCount)
            .attribute(VertexBuffer.VertexAttribute.POSITION, 0, VertexBuffer.AttributeType.FLOAT3, 0, CloudDome.STRIDE)
            .attribute(VertexBuffer.VertexAttribute.UV0, 0, VertexBuffer.AttributeType.FLOAT2, 12, CloudDome.STRIDE)
            // the material asks for a second one, and does not use it
            .attribute(VertexBuffer.VertexAttribute.UV1, 0, VertexBuffer.AttributeType.FLOAT2, 12, CloudDome.STRIDE)
            .attribute(VertexBuffer.VertexAttribute.COLOR, 0, VertexBuffer.AttributeType.FLOAT4, 20, CloudDome.STRIDE)
            .build(engine)
            .destroyedBy(engine::destroy)
            .also { it.setBufferAt(engine, 0, corners.vertices) }

        val indices: IndexBuffer = IndexBuffer.Builder()
            .indexCount(corners.indexCount)
            .bufferType(IndexBuffer.IndexType.USHORT)
            .build(engine)
            .destroyedBy(engine::destroy)
            .also { it.setBuffer(engine, corners.indices) }

    }

    companion object {

        private val stages = mutableMapOf<Engine, SkyStage>()

        /** The stage of the [engine], there until each who entered it has left. */
        fun enter(engine: Engine): SkyStage =
            (stages[engine] ?: SkyStage(engine).also { stages[engine] = it }).also { it.users++ }

        fun leave(engine: Engine) {
            val stage = stages.getValue(engine)
            if (--stage.users > 0) return
            stages -= engine
            stage.made.forEach { it() }
        }

    }

}
