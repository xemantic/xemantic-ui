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

import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.IndirectLight
import io.github.erkko68.filament.LightManager
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.Skybox
import kotlin.time.Duration

/**
 * What is around the illustrations: a sky over the hills, with clouds drifting by,
 * seen behind them, and reflected by whatever is glossy, and the sun shining on them.
 *
 * All the illustrations rendered by the same engine share them, see [SkyStage].
 *
 * @param isSeen whether it is seen behind the illustrations, or only what is reflected of it, and the light coming from everywhere, without the one of the sun.
 * @param strength how much of its light there is, less than 1 leaving more of it to the lamps of the scene.
 */
internal class Sky(
    private val engine: Engine,
    private val scene: Scene,
    isSeen: Boolean = true,
    strength: Double = 1.0
) {

    private val stage = SkyStage.enter(engine)

    private val sun = engine.entityManager.create()

    // always as bright as the skybox is
    private val surroundings = IndirectLight.Builder()
        .reflections(stage.reflections)
        // the same everywhere, and then what is added towards the top, the front, and the right:
        // some more of it comes from the side of the sun, with the color of its light
        .irradiance(
            2,
            (Dusk.sunColor * 0.12).let { side -> listOf(Dusk.ambient, Dusk.above, side * Dusk.sun.z, side * Dusk.sun.x) }
                .flatMap { listOf(it.x.toFloat(), it.y.toFloat(), it.z.toFloat()) }
                .toFloatArray()
        )
        .intensity((38_000 * strength).toFloat())
        .build(engine)

    // as bright as the surroundings are
    private val skybox = if (isSeen) Skybox.Builder().environment(stage.sky).build(engine) else null

    init {
        scene.indirectLight = surroundings
        scene.skybox = skybox
        val [direction, color] = listOf(-Dusk.sun, Dusk.sunColor)
        if (isSeen) LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .direction(direction.x.toFloat(), direction.y.toFloat(), direction.z.toFloat())
            .color(color.x.toFloat(), color.y.toFloat(), color.z.toFloat())
            .intensity((Dusk.SUN_INTENSITY * strength).toFloat())
            .castShadows(true)
            .build(engine, sun)
        if (isSeen) scene.addEntity(sun)
    }

    /** How much later the clouds of the stage are than the time of this scene, which may have been shown after another one. */
    private var ahead: Duration? = null

    /**
     * Has the clouds where they are after the [time], for all the scenes under this sky.
     * Not to be called while a frame is being rendered, as another one is.
     */
    fun update(time: Duration) {
        val offset = ahead ?: (stage.time - time).also { ahead = it }
        stage.render(time + offset)
    }

    fun destroy() {
        scene.remove(sun)
        engine.destroy(sun)
        engine.entityManager.destroy(sun)
        scene.skybox = null
        skybox?.let(engine::destroy)
        scene.indirectLight = null
        engine.destroy(surroundings)
        SkyStage.leave(engine)
    }

}
