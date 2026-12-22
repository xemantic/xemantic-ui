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

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.xemantic.kotlin.test.assert
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.Skybox
import io.github.erkko68.filament.compose.rememberFilamentEngine
import kotlin.test.Test
import kotlin.time.Duration

/**
 * With the engine rendering nothing, as the machines the workflows run on have no graphics card:
 * what is tested is the content being made, updated and destroyed.
 */
class ComposeFilamentViewTest {

    private class Sky(
        private val engine: Engine,
        private val scene: Scene
    ) : FilamentContent {

        private val sky = Skybox.Builder().color(1f, 0f, 0f, 1f).build(engine)

        val times = mutableListOf<Duration>()

        var destroyed = 0

        init {
            scene.skybox = sky
        }

        override fun update(time: Duration) {
            times += time
        }

        override fun destroy() {
            scene.skybox = null
            engine.destroy(sky)
            destroyed++
        }

    }

    @Test
    fun `should make the content once and update it each frame and destroy it with the view`() = runComposeUiTest {
        // given
        val made = mutableListOf<Sky>()
        var shown by mutableStateOf(true)
        // a view asks for a frame after each frame, so it is never idle
        mainClock.autoAdvance = false

        // when
        setContent {
            if (shown) {
                FilamentView(
                    modifier = Modifier.size(64.dp).testTag("view"),
                    label = "A red sky",
                    engine = rememberFilamentEngine(Engine.Backend.NOOP)
                ) { engine, scene ->
                    Sky(engine, scene).also { made += it }
                }
            }
        }
        repeat(5) { mainClock.advanceTimeByFrame() }

        // then
        onNodeWithTag("view").assertContentDescriptionEquals("A red sky")
        val sky = made.single()
        assert(sky.times.first() == Duration.ZERO)
        assert(sky.times.size > 1)
        assert(sky.times == sky.times.sorted())
        assert(sky.destroyed == 0)

        // when
        shown = false
        repeat(2) { mainClock.advanceTimeByFrame() }

        // then
        assert(made.size == 1)
        assert(sky.destroyed == 1)
    }

}
