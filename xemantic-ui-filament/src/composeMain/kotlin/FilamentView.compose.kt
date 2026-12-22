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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.compose.FilamentEffect
import io.github.erkko68.filament.compose.rememberFilamentEngine
import io.github.erkko68.filament.compose.rememberFilamentScene
import io.github.erkko68.filament.compose.scene.AntiAliasing
import io.github.erkko68.filament.compose.scene.CameraState
import io.github.erkko68.filament.compose.scene.Position
import io.github.erkko68.filament.compose.scene.PostProcessing
import io.github.erkko68.filament.compose.scene.Projection
import io.github.erkko68.filament.compose.scene.rememberCameraState
import kotlin.time.Duration.Companion.seconds
import io.github.erkko68.filament.compose.FilamentView as FilamentSurfaceView

/**
 * Shows a 3D scene rendered by [Filament](https://github.com/google/filament), a frame each time the display is refreshed.
 *
 * ```kotlin
 * FilamentView(Modifier.fillMaxWidth().aspectRatio(16f / 9f), label = "A planet", content = ::Planet)
 * ```
 *
 * A view has no size of its own, it is given one by the [modifier].
 * It is rendered with Metal on macOS and iOS, and with Vulkan on Linux and Windows.
 *
 * A scene declared with composables, like the ones of `filament-compose`, needs no [FilamentContent]:
 * this view is for the scene which is the same code on the web.
 *
 * @param label what a screen reader tells the view is, `null` where it is told by what is around it, or is a mere decoration.
 * @param transparent whether what is behind the view is seen where the scene has nothing, not even a skybox.
 * @param engine what renders the scene, one of its own by default, to be shared by views showing the same models.
 * @param content makes what is shown, once for as long as the view stays with the [engine]:
 *   another content is another view, put in a `key` of its own.
 */
@Composable
public fun FilamentView(
    modifier: Modifier = Modifier,
    label: String? = null,
    transparent: Boolean = false,
    engine: Engine = rememberFilamentEngine(),
    content: (engine: Engine, scene: Scene) -> FilamentContent
) {
    val cameraState = rememberCameraState()
    // read each frame, so it is no state: nothing is to be composed again
    val proportions = remember { Proportions() }
    val filamentScene = rememberFilamentScene(engine) {
        FilamentEffect {
            val shown = content(engine, scene)
            cameraState.follow(shown.camera, proportions.aspect)
            onFrame { frame ->
                shown.update(frame.elapsedSeconds.toDouble().seconds)
                cameraState.follow(shown.camera, proportions.aspect)
            }
            onDispose { shown.destroy() }
        }
    }
    val sized = modifier.onSizeChanged {
        if (it.width > 0 && it.height > 0) proportions.aspect = it.width.toDouble() / it.height
    }
    FilamentSurfaceView(
        scene = filamentScene,
        modifier = if (label == null) sized else sized.semantics {
            contentDescription = label
            role = Role.Image
        },
        cameraState = cameraState,
        // the default one goes by the colors alone, and leaves dots along the edges of what stands in front of nothing
        postProcessing = if (transparent) Multisampled else PostProcessing(),
        transparent = transparent
    )
}

/** How many times wider than high the view is. */
private class Proportions(var aspect: Double = 1.0)

private val Multisampled = PostProcessing(antiAliasing = AntiAliasing(msaaEnabled = true, fxaaEnabled = false))

/** Moves the camera of the view to where the [camera] of the content is: a state, so nothing happens when it stays. */
private fun CameraState.follow(camera: FilamentCamera, aspect: Double) {
    eye = camera.eye.toPosition()
    target = camera.target.toPosition()
    val height = camera.parallelHeight
    projection = if (height == null) {
        Projection.Perspective(
            fovDegrees = camera.fieldOfView,
            near = camera.near,
            far = camera.far
        )
    } else {
        Projection.Orthographic(
            left = -height / 2 * aspect,
            right = height / 2 * aspect,
            bottom = -height / 2,
            top = height / 2,
            near = camera.near,
            far = camera.far
        )
    }
}

private fun Point.toPosition() = Position(x, y, z)
