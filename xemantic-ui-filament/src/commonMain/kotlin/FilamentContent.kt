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

package com.xemantic.ui.filament

import kotlin.time.Duration

/**
 * What a view shows: the lights, and the things they shine on, put into the scene of the view.
 *
 * It is common code, made by the view, on the web and with Compose, out of the engine and the empty scene given to it:
 *
 * ```kotlin
 * class Planet(private val engine: Engine, private val scene: Scene) : FilamentContent {
 *
 *     private val sun = engine.entityManager.create()
 *
 *     init {
 *         LightManager.Builder(LightManager.Type.SUN).direction(0.5f, -1f, -0.5f).build(engine, sun)
 *         scene.addEntity(sun)
 *     }
 *
 *     override val camera = FilamentCamera(eye = Point(0f, 1f, 5f))
 *
 *     override fun update(time: Duration) {
 *         // move what moves
 *     }
 *
 *     override fun destroy() {
 *         scene.remove(sun)
 *         engine.destroy(sun)
 *         engine.entityManager.destroy(sun)
 *     }
 *
 * }
 * ```
 *
 * so a view of it is `filamentView(scope, content = ::Planet)` on the web, and `FilamentView(content = ::Planet)` with Compose.
 *
 * The API it is made with is the one of [Filament](https://google.github.io/filament/Filament.md.html) itself,
 * brought to Kotlin by [filament-kmp](https://github.com/Erkko68/filament-kmp).
 * All of it is called from the thread the view lives on.
 */
public interface FilamentContent {

    /** Where the scene is looked at from, asked for again after each [update], so a camera can move. */
    public val camera: FilamentCamera get() = FilamentCamera()

    /**
     * Called before each frame is rendered.
     *
     * @param time how long the content has been shown.
     */
    public fun update(time: Duration) {}

    /**
     * Destroys all that the content made with the engine, which fails when something made with it is still there.
     * Called once, before the view destroys the scene and the engine.
     */
    public fun destroy()

}

/**
 * Where a scene is looked at from, in perspective, or in parallel, as an isometric drawing is, see [parallelHeight].
 *
 * @property eye where the camera is.
 * @property target what it looks at, the middle of the scene by default.
 * @property fieldOfView how much it sees from the bottom to the top of the view, in degrees:
 *   how much it sees from side to side follows from the proportions of the view.
 * @property near how far from the camera what it sees begins.
 * @property far how far from the camera what it sees ends.
 * @property parallelHeight how high what it sees is, in meters, when nothing gets smaller the farther away it is:
 *   the [fieldOfView] means nothing then. `null` for a camera seeing in perspective, as an eye does.
 */
public data class FilamentCamera(
    public val eye: Point = Point(0f, 0f, 5f),
    public val target: Point = Point(0f, 0f, 0f),
    public val fieldOfView: Double = 45.0,
    public val near: Double = 0.1,
    public val far: Double = 100.0,
    public val parallelHeight: Double? = null
)

/**
 * A point of a scene, in meters: [x] to the right, [y] up, and [z] towards whoever looks at it.
 */
public data class Point(
    public val x: Float,
    public val y: Float,
    public val z: Float
)
