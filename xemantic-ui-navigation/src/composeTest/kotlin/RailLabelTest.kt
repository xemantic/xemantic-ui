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

package com.xemantic.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.xemantic.kotlin.test.assert
import kotlin.test.Test

/**
 * Where the label is, and how much of the width it takes, at a progress given:
 * the rule of Material 3, which the tests of what the label is in see only at its end.
 * A label of 40 dp, 8 dp after what ends 60 dp from the edge of the rail.
 */
class RailLabelTest {

    @Test
    fun `should stand after the space and take the whole width once the rail is expanded`() = runComposeUiTest {
        // when
        setContent {
            RailLabel(progress = { 1f }, expanded = true, start = 60.dp, space = 8.dp, modifier = Modifier.testTag("label")) {
                Box(Modifier.size(width = 40.dp, height = 20.dp).testTag("content"))
            }
        }

        // then
        val label = onNodeWithTag("label").getUnclippedBoundsInRoot()
        val content = onNodeWithTag("content").getUnclippedBoundsInRoot()
        assert(content.left - label.left == 8.dp)
        assert(label.width == 48.dp)
    }

    @Test
    fun `should be half of its way from the edge of the rail and held back by the padding of an item while the rail expands`() = runComposeUiTest {
        // when
        setContent {
            RailLabel(progress = { 0.5f }, expanded = true, start = 60.dp, space = 8.dp, modifier = Modifier.testTag("label")) {
                Box(Modifier.size(width = 40.dp, height = 20.dp).testTag("content"))
            }
        }

        // then
        val label = onNodeWithTag("label").getUnclippedBoundsInRoot()
        val content = onNodeWithTag("content").getUnclippedBoundsInRoot()
        // 68 dp from the edge in the end, less half of the 20 dp of the padding, 29 dp from it at the half: 31 dp before the label starts
        assert(content.left - label.left == (-31).dp)
        assert(label.width == 24.dp)
    }

    @Test
    fun `should be half of its way from the edge of the rail and not held back while the rail collapses`() = runComposeUiTest {
        // when
        setContent {
            RailLabel(progress = { 0.5f }, expanded = false, start = 60.dp, space = 8.dp, modifier = Modifier.testTag("label")) {
                Box(Modifier.size(width = 40.dp, height = 20.dp).testTag("content"))
            }
        }

        // then
        val label = onNodeWithTag("label").getUnclippedBoundsInRoot()
        val content = onNodeWithTag("content").getUnclippedBoundsInRoot()
        // 68 dp from the edge in the end, 34 dp from it at the half: 26 dp before the label starts
        assert(content.left - label.left == (-26).dp)
        assert(label.width == 24.dp)
    }

    @Test
    fun `should stay at the edge of the rail and take no width when the spring of a collapsing rail goes below zero`() = runComposeUiTest {
        // when
        setContent {
            RailLabel(progress = { -0.1f }, expanded = false, start = 60.dp, space = 8.dp, modifier = Modifier.testTag("label")) {
                Box(Modifier.size(width = 40.dp, height = 20.dp).testTag("content"))
            }
        }

        // then
        val label = onNodeWithTag("label").getUnclippedBoundsInRoot()
        val content = onNodeWithTag("content").getUnclippedBoundsInRoot()
        // as at the progress of zero: at the edge of the rail, 60 dp before the label starts, not beyond it
        assert(content.left - label.left == (-60).dp)
        assert(label.width == 0.dp)
    }

}
