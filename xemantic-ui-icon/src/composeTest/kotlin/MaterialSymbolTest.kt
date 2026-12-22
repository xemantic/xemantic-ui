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

package com.xemantic.ui.icon

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.xemantic.kotlin.test.assert
import kotlin.test.Test
import kotlin.test.assertFails

@OptIn(ExperimentalTestApi::class)
class MaterialSymbolTest {

    // how many of its pixels an icon draws: more of them when it is filled
    private fun ImageBitmap.drawn(): Int {
        val pixels = toPixelMap()
        return (0 until height).sumOf { y -> (0 until width).count { x -> pixels[x, y] == Color.Black } }
    }

    @Test
    fun `should draw the outlined icon by default and the filled one when asked for`() = runComposeUiTest {
        // when
        setContent {
            Row {
                Image(materialSymbol("star"), null, Modifier.size(48.dp).testTag("default"))
                Image(materialSymbol("star", outlined = true), null, Modifier.size(48.dp).testTag("outlined"))
                Image(materialSymbol("star", outlined = false), null, Modifier.size(48.dp).testTag("filled"))
            }
        }

        // then
        val default = onNodeWithTag("default").captureToImage().drawn()
        val outlined = onNodeWithTag("outlined").captureToImage().drawn()
        val filled = onNodeWithTag("filled").captureToImage().drawn()
        assert(outlined > 0)
        assert(default == outlined)
        assert(filled > outlined)
    }

    @Test
    fun `should mirror an icon pointing in the direction of the text and no other one`() = runComposeUiTest {
        // given
        lateinit var arrow: ImageVector
        lateinit var home: ImageVector

        // when
        setContent {
            arrow = materialSymbol("arrow_back")
            home = materialSymbol("home")
            Row {
                Image(arrow, null, Modifier.size(48.dp).testTag("ltr"))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Image(arrow, null, Modifier.size(48.dp).testTag("rtl"))
                }
            }
        }

        // then
        assert(arrow.autoMirror)
        assert(!home.autoMirror)
        val ltr = onNodeWithTag("ltr").captureToImage().toPixelMap()
        val rtl = onNodeWithTag("rtl").captureToImage().toPixelMap()
        // within the upper stroke of the head of the arrow: the shaft is drawn at the same place either way
        val x = ltr.width * 35 / 100
        val y = ltr.height * 35 / 100
        assert(ltr[x, y] == Color.Black)
        assert(rtl[x, y] != Color.Black)
    }

    @Test
    fun `should fail telling the name when the icon is not known`() {
        // when
        val failure = assertFails {
            runComposeUiTest {
                setContent { materialSymbol("no_such_icon") }
            }
        }

        // then
        assert("no_such_icon" in failure.message.orEmpty())
    }

}
