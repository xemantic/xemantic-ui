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

import com.xemantic.ui.demo.Destination
import com.xemantic.ui.filament.FilamentCamera
import com.xemantic.ui.filament.FilamentContent
import com.xemantic.ui.mesh.move
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import org.openrndr.math.Matrix44
import org.openrndr.math.transforms.rotateY
import org.openrndr.math.transforms.scale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.DurationUnit

/**
 * xemantic-ui-filament: the illustrations of all the features in a single scene, under a single [Sky]:
 * standing on an endless [Grid], the light bulb in the middle, and the other ones around it,
 * the camera turning to one after another, see [Tour], with a [Headlight] on what it looks at.
 *
 * The sky itself is not seen, the grid being all there is behind them: it only gives some light, and what the metals reflect.
 */
class HomeScene(
    engine: Engine,
    scene: Scene
) : FilamentContent {

    private val models = Models(engine, scene)

    private val things = Destination.Feature.entries.map { feature ->
        val illustration = feature.illustration
        models.add(illustration).also { it.put(feature.place(illustration)) }
    }

    private val sky = Sky(engine, scene, isSeen = false, strength = 0.22)

    private val grid = Grid(engine, scene, GROUND)

    private val headlight = Headlight(engine, scene, DISTANCE)

    private val tour = Tour(seed = Random.nextInt())

    override var camera: FilamentCamera = tour.camera(0.0)
        private set

    override fun update(time: Duration) {
        sky.update(time)
        val seconds = time.toDouble(DurationUnit.SECONDS)
        camera = tour.camera(seconds)
        headlight.follow(camera)
        things.forEach { it.update(seconds, LAMP) }
    }

    override fun destroy() {
        grid.destroy()
        headlight.destroy()
        models.destroy()
        sky.destroy()
    }

}

/** Where the grid is, all the others standing on it. */
internal const val GROUND = -2.4

/** How many times stronger the light bulb is here than on its own. */
private const val LAMP = 2.5

/** How large the light bulb is, being in the middle of all the others. */
private const val BULB_SCALE = 1.3

/** How large the watch is: taken apart it is still to fit between the light bulb and its neighbors. */
private const val WATCH_SCALE = 0.85

/** The square of the ground the feature stands on, counted to the right and to the front from the one of the light bulb. */
internal val Destination.Feature.square: Pair<Int, Int>
    get() = when (this) {
        Destination.Feature.FILAMENT -> 0 to 0
        // two squares ahead, and all the others as far as a knight gets from the light bulb
        Destination.Feature.BEERCSS -> 0 to 2
        Destination.Feature.NAVIGATION -> 2 to 1
        Destination.Feature.THEME -> 1 to -2
        Destination.Feature.TREE -> -1 to -2
        Destination.Feature.TIME -> -2 to 1
    }

/** Where the [illustration] of the feature stands, all the time: something turning after the camera would look as if the ground did. */
internal fun Destination.Feature.place(illustration: Illustration): Matrix44 {
    // its foot is as square as the one it stands on
    if (this == Destination.Feature.FILAMENT) return move(y = GROUND + 2.1 * BULB_SCALE) * Matrix44.scale(BULB_SCALE, BULB_SCALE, BULB_SCALE)
    // what is seen of it by the camera of its own is its front
    val eye = illustration.camera(0.0).eye
    val front = -atan2(eye.x, eye.z) * 180.0 / PI
    val x = square.first * SQUARE
    val z = square.second * SQUARE
    val around = atan2(x, z) * 180.0 / PI
    // how far below its middle each one ends
    val foot = when (this) {
        Destination.Feature.BEERCSS -> 1.46
        Destination.Feature.NAVIGATION -> 0.8
        Destination.Feature.THEME -> 1.65
        Destination.Feature.TIME -> 1.77 * WATCH_SCALE
        // hanging, not standing
        else -> 1.9
    }
    val scale = if (this == Destination.Feature.TIME) WATCH_SCALE else 1.0
    // the front is on the outside, where the camera comes by
    return move(x, GROUND + foot, z) * Matrix44.scale(scale, scale, scale) * Matrix44.rotateY(around + front)
}
