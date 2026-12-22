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

import com.xemantic.kotlin.js.dom.NodeBuilder
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import kotlinx.browser.document
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLCanvasElement

/**
 * Adds a canvas showing a 3D scene rendered by [Filament](https://github.com/google/filament), with WebGL 2,
 * a frame each time the display is refreshed.
 *
 * ```kotlin
 * filamentView(scope, label = "A planet", content = ::Planet)
 * ```
 *
 * The canvas is as wide as what it is in, and 16 to 9, unless a style of the application gives it another size.
 * It stays empty until the WebAssembly of Filament is there, see [loadFilamentRuntime],
 * and also when the browser cannot render the scene, which is told by the console.
 *
 * All the views of a page are rendered together by a single engine, in a single WebGL context, so there may be any number of them:
 * the canvas added is a two-dimensional one, to which the view is copied.
 * The engine is made with the first view, and destroyed with the last one.
 *
 * @param scope what the scene is rendered in: once it is cancelled, the content and the scene are destroyed.
 *   A view added to a screen is given the scope of the screen.
 * @param klass a class next to the `x-ui-filament` one.
 * @param label what a screen reader tells the view is, `null` where it is told by what is around it, or is a mere decoration.
 * @param transparent whether what is behind the view is seen where the scene has nothing, not even a skybox.
 * @param content makes what is shown, once the engine is there, which is the one of all the views of the page.
 * @return the element added.
 */
public fun NodeBuilder<*>.filamentView(
    scope: CoroutineScope,
    klass: String? = null,
    label: String? = null,
    transparent: Boolean = false,
    content: (engine: Engine, scene: Scene) -> FilamentContent
): HTMLCanvasElement {
    filamentStyles()
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    canvas.className = if (klass.isNullOrBlank()) "x-ui-filament" else "x-ui-filament $klass"
    if (label == null) {
        canvas.setAttribute("aria-hidden", "true")
    } else {
        canvas.setAttribute("role", "img")
        canvas.setAttribute("aria-label", label)
    }
    node.appendChild(canvas)
    scope.launch {
        try {
            loadFilamentRuntime()
            FilamentStage.show(canvas, transparent, content)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // the scope is the one of the screen, or of the page: a picture missing is no reason to cancel all the rest there
            console.error("xemantic-ui-filament: the scene cannot be rendered", e)
        }
    }
    return canvas
}
