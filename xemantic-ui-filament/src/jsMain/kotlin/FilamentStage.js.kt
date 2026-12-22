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

import io.github.erkko68.filament.AntiAliasing
import io.github.erkko68.filament.BlendMode
import io.github.erkko68.filament.Camera
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.NativeSurface
import io.github.erkko68.filament.Renderer
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.Viewport
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/**
 * Where all the views of the page are rendered: a single engine, with a single WebGL canvas, which is not in the page.
 *
 * A browser lets a page have only some 16 WebGL contexts, and takes the oldest one away when there are more,
 * so a view has none: each frame it is given a region of the canvas of the stage, rendered there together with all the others,
 * and its region is copied to its own canvas, a two-dimensional one, before the browser shows the frame.
 *
 * The canvas is not laid over the page instead, which would save the copying: it would be late when the page is scrolled,
 * and cover what is to cover the views, like a dialog, or the top app bar.
 */
internal class FilamentStage private constructor() {

    private val canvas = document.createElement("canvas") as HTMLCanvasElement

    // the engine renders into the canvas it shares the context of
    private val engine = checkNotNull(Engine.create(sharedContext = canvas)) { "No engine: is there WebGL 2 in this browser?" }

    private val swapChain = engine.createSwapChain(NativeSurface(canvas))

    private val renderer = engine.createRenderer().apply {
        // what is not drawn over has to be cleared, or it stays as the last frame left it
        clearOptions = Renderer.ClearOptions().apply { clear = true }
    }

    /** The views there are, also the ones still being made: the stage is there for as long as any of them is. */
    private var users = 0

    private val actors = mutableListOf<Actor>()

    private var request = 0

    /** A view being rendered: what it shows, and the canvas it is copied to. */
    private inner class Actor(
        val target: HTMLCanvasElement,
        transparent: Boolean,
        content: (engine: Engine, scene: Scene) -> FilamentContent
    ) {

        // what is made is destroyed in the reverse order, also when only some of it could be made
        private val made = ArrayDeque<() -> Unit>()

        private val context = target.getContext("2d", contextOptions(transparent)) as CanvasRenderingContext2D

        private var start: Double? = null

        /** Told when the view cannot be rendered anymore. */
        lateinit var continuation: CancellableContinuation<Nothing>

        private val scene = engine.createScene().also { made.addFirst { engine.destroy(it) } }

        private val cameraEntity = engine.entityManager.create()

        private val camera = engine.createCamera(cameraEntity).also {
            made.addFirst {
                engine.destroyCameraComponent(cameraEntity)
                engine.entityManager.destroy(cameraEntity)
            }
        }

        private val view = engine.createView().also { made.addFirst { engine.destroy(it) } }

        private val shown: FilamentContent

        init {
            view.scene = scene
            view.camera = camera
            if (transparent) {
                view.blendMode = BlendMode.TRANSLUCENT
                // the default one goes by the colors alone, and leaves dots along the edges of what stands in front of nothing
                view.antiAliasing = AntiAliasing.NONE
                view.multiSampleAntiAliasingOptions = view.multiSampleAntiAliasingOptions.apply { enabled = true }
            }
            try {
                shown = content(engine, scene)
            } catch (e: Throwable) {
                destroy()
                throw e
            }
            made.addFirst { shown.destroy() }
        }

        fun update(now: Double, size: Size) {
            val first = start ?: now.also { start = it }
            shown.update((now - first).milliseconds)
            with(shown.camera) {
                camera.lookAt(
                    eye.x.toDouble(), eye.y.toDouble(), eye.z.toDouble(),
                    target.x.toDouble(), target.y.toDouble(), target.z.toDouble()
                )
                val aspect = size.width.toDouble() / size.height
                val height = parallelHeight
                if (height == null) {
                    camera.setProjection(fieldOfView, aspect, near, far)
                } else {
                    val up = height / 2
                    val right = up * aspect
                    camera.setProjection(Camera.Projection.ORTHO, -right, right, -up, up, near, far)
                }
            }
        }

        fun render(region: Region) {
            // from the bottom, as WebGL counts
            view.viewport = Viewport(
                region.left, canvas.height - region.top - region.size.height, region.size.width, region.size.height
            )
            renderer.render(view)
        }

        fun copy(region: Region) {
            // setting them clears the canvas, so only when there is something to be put there
            if (target.width != region.size.width) target.width = region.size.width
            if (target.height != region.size.height) target.height = region.size.height
            val width = region.size.width.toDouble()
            val height = region.size.height.toDouble()
            // of a transparent view the last frame would be seen through this one
            context.clearRect(0.0, 0.0, width, height)
            context.drawImage(
                canvas,
                region.left.toDouble(), region.top.toDouble(), width, height,
                0.0, 0.0, width, height
            )
        }

        fun destroy() {
            made.forEach { it() }
            made.clear()
        }

    }

    private suspend fun show(
        target: HTMLCanvasElement,
        transparent: Boolean,
        content: (engine: Engine, scene: Scene) -> FilamentContent
    ): Nothing {
        val actor = Actor(target, transparent, content)
        try {
            suspendCancellableCoroutine<Nothing> { continuation ->
                actor.continuation = continuation
                actors += actor
                if (request == 0) request = window.requestAnimationFrame(::frame)
                continuation.invokeOnCancellation { actors -= actor }
            }
        } finally {
            actors -= actor
            actor.destroy()
        }
    }

    /**
     * Called by the browser itself about to show a frame, not by a coroutine resumed for each of them:
     * that one would be dispatched, and draw once the browser has shown the frame.
     */
    private fun frame(now: Double) {
        request = 0
        try {
            draw(now)
        } catch (e: Throwable) {
            // nothing can be rendered anymore
            actors.toList().forEach { it.fail(e) }
        }
        if (actors.isNotEmpty()) request = window.requestAnimationFrame(::frame)
    }

    private fun Actor.fail(cause: Throwable) {
        actors -= this
        if (continuation.isActive) continuation.resumeWithException(cause)
    }

    private fun draw(now: Double) {
        val sized = actors.mapNotNull { actor -> actor.target.visibleSize()?.let { actor to it } }
        sized.forEach { [actor, size] ->
            try {
                actor.update(now, size)
            } catch (e: Throwable) {
                // the other views have nothing to do with it
                actor.fail(e)
            }
        }
        // a content may have cancelled its own scope, or another one, while it was updated
        val pending = sized.filter { it.first in actors }
        if (pending.isEmpty()) return
        val sheets = arrange(
            sizes = pending.map { it.second },
            width = (window.innerWidth * window.devicePixelRatio).roundToInt().coerceAtMost(LARGEST_SHEET),
            height = LARGEST_SHEET
        )
        // only ever larger: another size takes other buffers, while the views in the window change as it is scrolled
        val width = sheets.maxOf { sheet -> sheet.maxOf { it.left + it.size.width } }
        val height = sheets.maxOf { sheet -> sheet.maxOf { it.top + it.size.height } }
        if (canvas.width < width) canvas.width = width
        if (canvas.height < height) canvas.height = height
        // a single sheet, unless there is more to be seen than fits
        sheets.forEach { sheet ->
            // the views stay as they are when Filament wants this frame to be skipped
            if (renderer.beginFrame(swapChain, (now * 1_000_000).toLong())) {
                sheet.forEach { pending[it.index].first.render(it) }
                renderer.endFrame()
                // right away: the browser takes the drawing away once it has shown the frame
                sheet.forEach { pending[it.index].first.copy(it) }
            }
        }
    }

    private fun destroy() {
        window.cancelAnimationFrame(request)
        engine.destroy(renderer)
        engine.destroy(swapChain)
        Engine.destroy(engine)
    }

    companion object {

        /** The one of the page, while there is any view. */
        private var current: FilamentStage? = null

        /** Renders the content into the [target] until cancelled, and destroys whatever it was rendered with. */
        suspend fun show(
            target: HTMLCanvasElement,
            transparent: Boolean,
            content: (engine: Engine, scene: Scene) -> FilamentContent
        ): Nothing {
            val stage = current ?: FilamentStage().also { current = it }
            stage.users++
            try {
                stage.show(target, transparent, content)
            } finally {
                if (--stage.users == 0) {
                    current = null
                    stage.destroy()
                }
            }
        }

    }

}

/** How many pixels wide and high the canvas of the stage gets, at most: each browser with WebGL 2 has these. */
private const val LARGEST_SHEET = 4096

/** What the context is to forget: how opaque a view is where nothing is drawn, if it is not [transparent]. */
private fun contextOptions(transparent: Boolean): dynamic {
    val options = js("({})")
    options.alpha = transparent
    return options
}

/** How many pixels the canvas takes on this display, or `null` when none of it is to be seen. */
private fun HTMLCanvasElement.visibleSize(): Size? {
    // out of the document, or hidden, it is of no size
    val size = Size(
        width = (clientWidth * window.devicePixelRatio).roundToInt(),
        height = (clientHeight * window.devicePixelRatio).roundToInt()
    )
    if (size.width == 0 || size.height == 0) return null
    val isWithinWindow = with(getBoundingClientRect()) {
        bottom > 0 && top < window.innerHeight && right > 0 && left < window.innerWidth
    }
    return if (isWithinWindow) size else null
}

/** How many pixels there are. */
internal data class Size(val width: Int, val height: Int)

/**
 * A region of a sheet.
 *
 * @property index which one of the sizes arranged it is for.
 */
internal data class Region(val index: Int, val left: Int, val top: Int, val size: Size)

/**
 * Finds a region for each of the [sizes], none of them over another, going from the left to the right, row by row,
 * and on to another sheet once one is full.
 *
 * What is larger than a sheet gets one of its own, larger as well.
 */
internal fun arrange(
    sizes: List<Size>,
    width: Int,
    height: Int
): List<List<Region>> {
    val sheets = mutableListOf(mutableListOf<Region>())
    var left = 0
    var top = 0
    var rowHeight = 0
    sizes.forEachIndexed { index, size ->
        if (left > 0 && left + size.width > width) {
            left = 0
            top += rowHeight
            rowHeight = 0
        }
        if (sheets.last().isNotEmpty() && top + size.height > height) {
            sheets += mutableListOf<Region>()
            left = 0
            top = 0
            rowHeight = 0
        }
        sheets.last() += Region(index, left, top, size)
        left += size.width
        rowHeight = maxOf(rowHeight, size.height)
    }
    return sheets
}
