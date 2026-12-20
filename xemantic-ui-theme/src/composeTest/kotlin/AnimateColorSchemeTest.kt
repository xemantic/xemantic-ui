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

package com.xemantic.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.v2.runComposeUiTest
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlin.test.Test

class AnimateColorSchemeTest {

    @Test
    fun `should show the color scheme given at first`() = runComposeUiTest {
        // given
        val light = lightColorScheme()
        lateinit var shown: ColorScheme

        // when
        setContent {
            shown = animateColorScheme(light)
        }
        waitForIdle()

        // then
        assert(shown === light)
    }

    @Test
    fun `should show the colors on their way to another color scheme and that one in the end`() = runComposeUiTest {
        // given
        val light = lightColorScheme(surface = Color.White, onSurface = Color.Black, primary = Color.Red)
        val dark = darkColorScheme(surface = Color.Black, onSurface = Color.White, primary = Color.Red)
        var target by mutableStateOf(light)
        lateinit var shown: ColorScheme
        setContent {
            shown = animateColorScheme(target, animationSpec = tween(durationMillis = 1000, easing = LinearEasing))
        }
        waitForIdle()
        mainClock.autoAdvance = false

        // when
        target = dark
        mainClock.advanceTimeBy(500)

        // then
        shown should {
            // each color is on its way, none there before another
            have(surface.red > 0.25f && surface.red < 0.75f)
            have(onSurface.red > 0.25f && onSurface.red < 0.75f)
            // and a color the schemes share stays what it is
            have(primary == Color.Red)
        }

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        assert(shown === dark)
    }

    @Test
    fun `should go on from the colors shown when the color scheme changes on the way`() = runComposeUiTest {
        // given
        val light = lightColorScheme(surface = Color.White)
        val dark = darkColorScheme(surface = Color.Black)
        var target by mutableStateOf(light)
        lateinit var shown: ColorScheme
        setContent {
            shown = animateColorScheme(target, animationSpec = tween(durationMillis = 1000, easing = LinearEasing))
        }
        waitForIdle()
        mainClock.autoAdvance = false
        target = dark
        mainClock.advanceTimeBy(500)
        val halfway = shown.surface.red

        // when
        target = light
        mainClock.advanceTimeBy(100)

        // then
        // back from the gray it was at, neither from the black it was going to, nor from the white it started at
        shown should {
            have(surface.red > halfway)
            have(surface.red < halfway + 0.2f)
        }

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        assert(shown === light)
    }

}
