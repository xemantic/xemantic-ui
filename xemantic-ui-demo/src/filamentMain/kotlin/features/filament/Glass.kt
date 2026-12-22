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
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.MaterialInstance
import io.github.erkko68.filament.Material as Shader

/**
 * The shader of a wall of glass too thin to bend what is seen through it, `glassFilm` of `src/jvmMaterials`,
 * compiled by the build for what Filament renders with on the platform.
 */
internal expect val glassFilmShader: ByteArray

/** The shader of glass, or of a liquid, bending what is seen through it, `solidGlass` of `src/jvmMaterials`. */
internal expect val solidGlassShader: ByteArray

/**
 * The kinds of glass of the illustrations, and the beer, which is seen through as well.
 *
 * What is bent by a thick one is only what is opaque behind it, any other glass there being gone:
 * so whatever stands in front of the beer is a thin wall, bending nothing.
 *
 * The one of `gltfio` is only a surface partly opaque, reflecting the less the more is seen through it,
 * so [GlassWorks] gives the parts of these materials shaders of our own instead.
 *
 * @param color what the light has once it went through some of the glass, as in a style sheet.
 * @param dust how opaque it is when looked at straight, only for a thin wall.
 * @param thickness how far the light goes through it, in meters, `0` for a thin wall.
 * @param bending how much slower the light is in it, only for a thick one: the index of refraction.
 * @param haze how much of the light does not get through, but is scattered within, only for a thick one.
 */
internal enum class Glass(
    val color: Int,
    val dust: Double = 0.0,
    val thickness: Double = 0.0,
    val bending: Double = 1.5,
    val haze: Double = 0.0
) {

    /** The one around the filament of the bulb. */
    BULB(0xFFE3B8, dust = 0.02),

    /** The one over the dial of the watch, and over the compass. */
    CRYSTAL(0xDCD0FF, dust = 0.01),

    /** What holds the filament within the bulb. */
    STEM(0xE4DCFF, thickness = 0.12),

    /** The wall of the mug, and its handle. */
    MUG(0xE8E4FF, dust = 0.04),

    /** The bottom of the mug, and its rim. */
    THICK(0xD8D0FF, thickness = 0.3),

    /** What is in the mug: mostly water, with a bit of what makes it glow in the sun. */
    BEER(0xFFC400, thickness = 1.1, bending = 1.33, haze = 0.45);

    /** What a part of a model is made of. An engine knowing nothing of our shaders would show what the numbers tell. */
    val material: Material = Material(
        color,
        roughness = 0.05,
        alpha = if (thickness > 0) 0.35 else 0.1,
        name = "glass-${name.lowercase()}"
    )

}

/** Makes the materials of each [Glass] with the shaders. */
internal class GlassWorks(private val engine: Engine) {

    private val film = shader(glassFilmShader)

    private val solid = shader(solidGlassShader)

    private val made = mutableListOf<MaterialInstance>()

    private fun shader(compiled: ByteArray): Shader =
        checkNotNull(Shader.Builder().payload(compiled).build(engine)) { "Not a material of this version of Filament" }

    /** Makes the material of a kind of [glass]. */
    fun make(glass: Glass): MaterialInstance {
        val [red, green, blue] = glass.material.light.map(Double::toFloat)
        val material = if (glass.thickness > 0) solid.createInstance() else film.createInstance()
        made += material
        material.setParameter("tint", red, green, blue)
        if (glass.thickness > 0) {
            material.setParameter("thickness", glass.thickness.toFloat())
            material.setParameter("bending", glass.bending.toFloat())
            material.setParameter("haze", glass.haze.toFloat())
        } else {
            material.setParameter("dust", glass.dust.toFloat())
            material.setParameter("glow", 0f, 0f, 0f)
        }
        return material
    }

    /** Destroys all the materials, once nothing is made of them anymore. */
    fun destroy() {
        made.forEach(engine::destroy)
        engine.destroy(film)
        engine.destroy(solid)
    }

}
