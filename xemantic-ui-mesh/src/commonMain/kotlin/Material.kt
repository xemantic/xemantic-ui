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

import kotlin.math.pow

/**
 * What a part of a model is made of, as physically based rendering tells it.
 *
 * @param color of the material itself, as in a style sheet: `0xRRGGBB`.
 * @param roughness from 0 of a mirror to 1 of chalk.
 * @param metallic 1 of a metal, 0 of anything else.
 * @param alpha less than 1 of glass, seen through.
 * @param glow how much light of its color it gives on its own.
 * @param varnish whether there is a clear, glossy coat over it.
 * @param name what whoever loads the model tells the material by, like to replace it with one of its own, `null` when there is nothing to tell.
 */
public data class Material(
    public val color: Int,
    public val roughness: Double = 0.4,
    public val metallic: Double = 0.0,
    public val alpha: Double = 1.0,
    public val glow: Double = 0.0,
    public val varnish: Boolean = false,
    public val name: String? = null
) {

    /** The amounts of red, green and blue light, which is not what a style sheet tells. */
    public val light: List<Double>
        get() = listOf(16, 8, 0).map { (color shr it and 0xff) / 255.0 }
            .map { if (it <= 0.04045) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }

}
