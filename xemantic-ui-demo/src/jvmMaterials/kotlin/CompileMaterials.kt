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

package com.xemantic.ui.demo.materials

import io.github.erkko68.filament.UserVariantFilterBit
import io.github.erkko68.filament.filamat.MaterialBuilder
import org.intellij.lang.annotations.Language
import java.io.File
import kotlin.io.encoding.Base64

/**
 * Compiles the [materials of Filament](https://google.github.io/filament/Materials.md.html) the demo has of its own into Kotlin sources,
 * for the web and for the desktop. Run by the `compileFilamentMaterials` task, never by the demo:
 * the compiler is another WebAssembly on the web, and takes longer than all the rest of a scene.
 *
 * What is compiled is a source, not a resource, so it is there at once on the web as well, with nothing to load.
 */
fun main(args: Array<String>) {
    val [web, desktop] = args.map(::File)
    MaterialBuilder.init()
    web.write { platform(MaterialBuilder.Platform.MOBILE).targetApi(MaterialBuilder.TargetApi.OPENGL) }
    desktop.write {
        platform(MaterialBuilder.Platform.DESKTOP)
            // of macOS, and of Linux and Windows
            .targetApi(MaterialBuilder.TargetApi.METAL)
            .targetApi(MaterialBuilder.TargetApi.VULKAN)
    }
    MaterialBuilder.shutdown()
}

/** A wall of glass too thin to bend anything, like the one of a light bulb: both of its sides are seen, one through the other. */
private fun glassFilm() = MaterialBuilder()
    .name("glassFilm")
    .parameter("tint", MaterialBuilder.UniformType.FLOAT3)
    .parameter("dust", MaterialBuilder.UniformType.FLOAT)
    .parameter("glow", MaterialBuilder.UniformType.FLOAT3)
    .shading(MaterialBuilder.Shading.LIT)
    // fades the color, and never what is reflected, unlike FADE, which gltfio has
    .blending(MaterialBuilder.BlendingMode.TRANSPARENT)
    // the glow is added to what is behind
    .postLightingBlending(MaterialBuilder.BlendingMode.ADD)
    .transparencyMode(MaterialBuilder.TransparencyMode.TWO_PASSES_TWO_SIDES)
    .doubleSided(true)
    .material(
        glsl(
            """
            void material(inout MaterialInputs material) {
                prepareMaterial(material);
                float facing = clamp(abs(dot(getWorldNormalVector(), getWorldViewVector())), 0.0, 1.0);
                // the light goes a longer way through the wall the more it is looked at from the side
                float edge = pow(1.0 - facing, 3.0);
                float opacity = mix(materialParams.dust, 0.42, edge);
                // premultiplied
                material.baseColor = vec4(materialParams.tint * opacity * 0.6, opacity);
                material.roughness = 0.04;
                material.metallic = 0.0;
                material.reflectance = 0.6;
                material.postLightingColor = vec4(materialParams.glow * (0.25 + 0.75 * facing * facing), 0.0);
            }
            """
        )
    )

/** Glass, or a liquid, thick enough to bend what is seen through it, taking some of the light away, and scattering some of it. */
private fun solidGlass() = MaterialBuilder()
    .name("solidGlass")
    .parameter("tint", MaterialBuilder.UniformType.FLOAT3)
    .parameter("thickness", MaterialBuilder.UniformType.FLOAT)
    .parameter("bending", MaterialBuilder.UniformType.FLOAT)
    .parameter("haze", MaterialBuilder.UniformType.FLOAT)
    .shading(MaterialBuilder.Shading.LIT)
    // what is opaque is rendered first, and then looked up where the bent ray leaves the glass
    .refractionMode(MaterialBuilder.RefractionMode.SCREEN_SPACE)
    .refractionType(MaterialBuilder.RefractionType.SOLID)
    .material(
        glsl(
            """
            void material(inout MaterialInputs material) {
                prepareMaterial(material);
                // what is scattered is of the tint, and what is clear scatters nothing
                material.baseColor = vec4(materialParams.haze > 0.0 ? materialParams.tint : vec3(1.0), 1.0);
                material.roughness = 0.04;
                material.metallic = 0.0;
                material.ior = materialParams.bending;
                material.transmission = 1.0 - materialParams.haze;
                material.thickness = materialParams.thickness;
                // the law of Beer and Lambert: of the tint once the light went as far as the glass is thick
                material.absorption = -log(max(materialParams.tint, vec3(0.001))) / materialParams.thickness;
                if (materialParams.haze > 0.0) {
                    // a round body of a liquid: the light goes a longer way through its middle than at its sides
                    float facing = clamp(dot(getWorldNormalVector(), getWorldViewVector()), 0.0, 1.0);
                    material.absorption *= mix(0.3, 1.5, facing * facing);
                }
            }
            """
        )
    )

/** The lines of a grid, worked out from where in the scene they are, so there is no end of them, and the ground between them. */
private fun grid() = MaterialBuilder()
    .name("grid")
    .parameter("ground", MaterialBuilder.UniformType.FLOAT3)
    .parameter("line", MaterialBuilder.UniformType.FLOAT3)
    .parameter("cell", MaterialBuilder.UniformType.FLOAT)
    .shading(MaterialBuilder.Shading.LIT)
    .material(
        glsl(
            """
            void material(inout MaterialInputs material) {
                prepareMaterial(material);
                // the origin is in the middle of a cell
                highp vec2 at = getUserWorldPosition().xz / materialParams.cell + 0.5;
                highp vec2 pixel = max(fwidth(at), 0.0001);
                // how many pixels away the closest line of each direction is, so all of them are as thin, however close the camera is
                highp vec2 away = (0.5 - abs(fract(at) - 0.5)) / pixel;
                vec2 lines = 1.0 - smoothstep(0.4, 1.4, away);
                float line = max(lines.x, lines.y);
                material.baseColor = vec4(mix(materialParams.ground, materialParams.line, line), 1.0);
                material.roughness = 1.0;
                material.metallic = 0.0;
                // no reflections: seen in parallel, all of the ground would reflect the same point of the sky, all of it changing at once
                material.reflectance = 0.0;
                // the lines are also seen in the shadows, and while the bulb is out
                material.emissive = vec4(materialParams.line * line * 0.3, 0.0);
            }
            """
        )
    )

private fun glsl(@Language("GLSL") code: String) = code.trimIndent()

private fun File.write(target: MaterialBuilder.() -> MaterialBuilder) {
    deleteRecursively()
    mkdirs()
    resolve("Shaders.kt").writeText(
        buildString {
            appendLine("package com.xemantic.ui.demo.features.filament")
            appendLine()
            appendLine("import kotlin.io.encoding.Base64")
            listOf("glassFilm" to glassFilm(), "solidGlass" to solidGlass(), "grid" to grid()).forEach { [name, material] ->
                val compiled = material
                    .target()
                    .optimization(MaterialBuilder.Optimization.PERFORMANCE)
                    // what no scene of the demo has: the fewer variants, the smaller the bundle
                    .variantFilter(
                        UserVariantFilterBit.SKINNING or UserVariantFilterBit.FOG or UserVariantFilterBit.VSM or
                                UserVariantFilterBit.SSR or UserVariantFilterBit.STE
                    )
                    .build()
                check(compiled.isValid) { "The material $name does not compile" }
                appendLine()
                appendLine("internal actual val ${name}Shader: ByteArray get() = Base64.decode(")
                // a class file has no longer constants than 65535 bytes
                appendLine(Base64.encode(compiled.data).chunked(60_000).joinToString(",\n", "    listOf(\n", "\n    ).joinToString(\"\")") { "        \"$it\"" })
                appendLine(")")
            }
        }
    )
}
