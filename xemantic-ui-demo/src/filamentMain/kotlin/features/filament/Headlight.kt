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

import com.xemantic.ui.filament.FilamentCamera
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.LightManager
import io.github.erkko68.filament.Scene
import org.openrndr.math.Vector3
import kotlin.math.atan

/** How far from what the camera looks at the light begins to fade, and where there is none of it, in meters: slowly, so no edge is seen. */
private const val BRIGHT = 0.5
private const val FADED = 8.0

/** How much light there is on what the camera looks at, in lux. */
private const val LUX = 170_000.0

/**
 * A light where the camera is, shining on what it looks at, the less the farther aside.
 *
 * @param distance how far the camera is from what it looks at, in meters, all the time.
 */
internal class Headlight(
    private val engine: Engine,
    private val scene: Scene,
    distance: Double
) {

    private val light = engine.entityManager.create()

    init {
        fun angle(radius: Double) = atan(radius / distance).toFloat()
        LightManager.Builder(LightManager.Type.SPOT)
            .color(1f, 0.95f, 0.88f)
            .intensityCandela((LUX * distance * distance).toFloat())
            .spotLightCone(angle(BRIGHT), angle(FADED))
            // it fades out until there, so far behind all there is
            .falloff((3 * distance).toFloat())
            // each one would be right behind what casts it, where the camera does not see it
            .castShadows(false)
            .build(engine, light)
        scene.addEntity(light)
    }

    /** Has it where the [camera] is. */
    fun follow(camera: FilamentCamera) {
        val lights = engine.lightManager
        val lamp = lights.getInstance(light)
        val [eye, target] = listOf(camera.eye, camera.target).map { Vector3(it.x.toDouble(), it.y.toDouble(), it.z.toDouble()) }
        val ahead = (target - eye).normalized
        lights.setPosition(lamp, camera.eye.x, camera.eye.y, camera.eye.z)
        lights.setDirection(lamp, ahead.x.toFloat(), ahead.y.toFloat(), ahead.z.toFloat())
    }

    fun destroy() {
        scene.remove(light)
        engine.destroy(light)
        engine.entityManager.destroy(light)
    }

}
