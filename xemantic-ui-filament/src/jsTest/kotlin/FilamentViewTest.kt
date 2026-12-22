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

import com.xemantic.kotlin.js.dom.invoke
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.Skybox
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.test.runTest
import org.khronos.webgl.get
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLDivElement
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Renders in the browser of the test, with WebGL 2 drawn by the processor, see `karma.config.d`.
 */
class FilamentViewTest {

    private val scope = MainScope()

    /** What the view is in, as wide as a test tells. */
    private val place = document.createElement("div") as HTMLDivElement

    @BeforeTest
    fun addPlace() {
        place.style.width = "160px"
        document.body!!.appendChild(place)
    }

    @AfterTest
    fun cleanUp() {
        scope.cancel()
        place.remove()
    }

    /** A sky of a single color, telling what it was called with. */
    private class Sky(
        private val engine: Engine,
        private val scene: Scene,
        color: FloatArray = floatArrayOf(1f, 0f, 0f, 1f)
    ) : FilamentContent {

        private val sky = Skybox.Builder().color(color[0], color[1], color[2], color[3]).build(engine)

        val times = mutableListOf<Duration>()

        var destroyed = 0

        init {
            scene.skybox = sky
        }

        override fun update(time: Duration) {
            times += time
        }

        fun hide() {
            scene.skybox = null
        }

        override fun destroy() {
            hide()
            engine.destroy(sky)
            destroyed++
        }

    }

    /** What has nothing to show. */
    private object Nothingness : FilamentContent {
        override fun destroy() {}
    }

    /** Waits for frames of the browser until the [condition] is met, or for so many that it never will be. */
    private suspend fun framesUntil(condition: () -> Boolean) {
        repeat(600) {
            if (condition()) return
            frames(1)
        }
        error("Not met within 600 frames")
    }

    private suspend fun frames(count: Int) = repeat(count) {
        suspendCancellableCoroutine { continuation ->
            window.requestAnimationFrame { continuation.resume(Unit) }
        }
    }

    private val List<Int>.isRed get() = this[0] > 150 && this[1] < 80 && this[2] < 80 && this[3] == 255

    @Test
    fun `should render the content into a canvas as wide as what it is in`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        lateinit var canvas: HTMLCanvasElement
        val skies = mutableListOf<Sky>()

        // when
        place {
            canvas = filamentView(scope, klass = "sky") { engine, scene ->
                Sky(engine, scene).also { skies += it }
            }
        }
        framesUntil { canvas.width == (160 * window.devicePixelRatio).roundToInt() }
        framesUntil { skies.any { it.times.size > 5 } }

        // then
        canvas should {
            have(className == "x-ui-filament sky")
            have(clientWidth == 160)
            have(clientHeight == 90)
            have(height == (90 * window.devicePixelRatio).roundToInt())
        }
        // the first frames are empty, until the shaders are compiled
        framesUntil { canvas.middle.isRed }
        val sky = skies.single()
        assert(sky.times.first() == Duration.ZERO)
        assert(sky.times == sky.times.sorted())
    }

    @Test
    fun `should let what is behind it be seen where there is nothing when transparent`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        lateinit var canvas: HTMLCanvasElement
        val skies = mutableListOf<Sky>()
        place {
            canvas = filamentView(scope, transparent = true) { engine, scene ->
                Sky(engine, scene).also { skies += it }
            }
        }
        framesUntil { canvas.middle.isRed }

        val sky = skies.single()

        // when
        sky.hide()

        // then
        framesUntil { canvas.middle == listOf(0, 0, 0, 0) }
    }

    @Test
    fun `should follow the size of what it is in`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        lateinit var canvas: HTMLCanvasElement
        place {
            canvas = filamentView(scope) { _, _ -> Nothingness }
        }
        framesUntil { canvas.width == (160 * window.devicePixelRatio).roundToInt() }

        // when
        place.style.width = "320px"

        // then
        framesUntil { canvas.width == (320 * window.devicePixelRatio).roundToInt() }
        assert(canvas.height == (180 * window.devicePixelRatio).roundToInt())
    }

    @Test
    fun `should not render while it is scrolled out of the window`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        lateinit var canvas: HTMLCanvasElement
        val skies = mutableListOf<Sky>()
        place {
            canvas = filamentView(scope) { engine, scene ->
                Sky(engine, scene).also { skies += it }
            }
        }
        framesUntil { skies.any { it.times.isNotEmpty() } }
        val sky = skies.single()

        // when
        place.style.position = "absolute"
        place.style.top = "${window.innerHeight + 100}px"
        frames(1) // the one under way
        val updates = sky.times.size
        frames(5)

        // then
        assert(sky.times.size == updates)

        // when
        place.style.top = "0"

        // then
        framesUntil { sky.times.size > updates }
    }

    @Test
    fun `should render more views than a browser has WebGL contexts for and each into its own canvas`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        place.style.width = "32px"
        lateinit var canvases: List<HTMLCanvasElement>

        // when
        place {
            canvases = List(20) { index ->
                filamentView(scope) { engine, scene ->
                    if (index % 2 == 0) Sky(engine, scene) else Sky(engine, scene, floatArrayOf(0f, 0f, 1f, 1f))
                }
            }
        }

        // then
        framesUntil {
            canvases.withIndex().all { [index, canvas] ->
                val [red, _, blue, alpha] = canvas.middle
                alpha == 255 && if (index % 2 == 0) red > 150 && blue < 80 else blue > 150 && red < 80
            }
        }
    }

    @Test
    fun `should go on rendering the other views when one is gone and when one fails`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        val screenScope = MainScope()
        val skies = mutableListOf<Sky>()
        var failing = false
        var failed = 0
        place {
            filamentView(screenScope) { engine, scene -> Sky(engine, scene) }
            filamentView(scope) { _, _ ->
                object : FilamentContent {
                    override fun update(time: Duration) {
                        if (failing) error("No update")
                    }

                    override fun destroy() {
                        failed++
                    }
                }
            }
            filamentView(scope) { engine, scene -> Sky(engine, scene).also { skies += it } }
        }
        framesUntil { skies.any { it.times.isNotEmpty() } }
        val sky = skies.single()

        // when
        screenScope.cancel()
        failing = true
        framesUntil { failed == 1 }
        val updates = sky.times.size

        // then
        framesUntil { sky.times.size > updates + 3 }
        assert(failed == 1)
        assert(sky.destroyed == 0)
    }

    @Test
    fun `should render again after the last view was gone`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        val screenScope = MainScope()
        val skies = mutableListOf<Sky>()
        place {
            filamentView(screenScope) { engine, scene -> Sky(engine, scene).also { skies += it } }
        }
        framesUntil { skies.any { it.times.isNotEmpty() } }
        screenScope.cancel()
        framesUntil { skies.single().destroyed == 1 }

        // when
        lateinit var canvas: HTMLCanvasElement
        place {
            canvas = filamentView(scope) { engine, scene -> Sky(engine, scene) }
        }

        // then
        framesUntil { canvas.middle.isRed }
    }

    @Test
    fun `should destroy the content once when the scope is cancelled`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        val screenScope = MainScope()
        lateinit var canvas: HTMLCanvasElement
        val skies = mutableListOf<Sky>()
        place {
            canvas = filamentView(screenScope) { engine, scene ->
                Sky(engine, scene).also { skies += it }
            }
        }
        framesUntil { skies.any { it.times.isNotEmpty() } }

        val sky = skies.single()

        // when
        screenScope.cancel()

        // then
        framesUntil { sky.destroyed > 0 }
        val updates = sky.times.size
        frames(3)
        assert(sky.destroyed == 1)
        assert(sky.times.size == updates)
    }

    @Test
    fun `should leave the scope alone when the content cannot be made`() = runTest(timeout = 60.seconds) {
        // given
        loadFilamentRuntime(RUNTIME)
        val pageScope = CoroutineScope(Dispatchers.Main + Job())
        var asked = false

        // when
        place {
            filamentView(pageScope) { _, _ ->
                asked = true
                error("No content")
            }
        }
        framesUntil { asked }
        frames(3)

        // then
        assert(pageScope.isActive)
        pageScope.cancel()
    }

    @Test
    fun `should tell a screen reader what it is by its label and be hidden from it without one`() {
        // given
        lateinit var labelled: HTMLCanvasElement
        lateinit var decoration: HTMLCanvasElement
        scope.cancel() // nothing is to be rendered

        // when
        place {
            labelled = filamentView(scope, label = "A red sky") { _, _ -> Nothingness }
            decoration = filamentView(scope) { _, _ -> Nothingness }
        }

        // then
        labelled should {
            have(getAttribute("role") == "img")
            have(getAttribute("aria-label") == "A red sky")
            have(!hasAttribute("aria-hidden"))
        }
        decoration should {
            have(getAttribute("aria-hidden") == "true")
            have(!hasAttribute("role"))
        }
    }

}

/** Where Karma serves the runtime the build downloaded for the tests. */
private const val RUNTIME = "/base/kotlin/xemantic-ui-filament/filament-kmp.js"

/** The color in the middle of the canvas: red, green, blue and alpha. */
private val HTMLCanvasElement.middle: List<Int>
    get() {
        val data = (getContext("2d") as CanvasRenderingContext2D).getImageData(width / 2.0, height / 2.0, 1.0, 1.0).data
        return List(4) { data[it].toInt() and 0xff }
    }
