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

package com.xemantic.ui.test

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.v2.runComposeUiTest
import com.xemantic.kotlin.test.assert
import kotlin.test.Test
import kotlin.test.assertFailsWith

class TagPathTest {

    @Test
    fun `should find the node tagged with the only tag of a path`() = runComposeUiTest {
        // given
        setContent {
            BasicText("The title", Modifier.testTag("title"))
        }

        // when
        val node = onNodeWithTagPath("title")

        // then
        node.assertTextEquals("The title")
    }

    @Test
    fun `should tell apart the nodes of the same tag by what they are within`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.testTag("rail")) {
                BasicText("Home of the rail", Modifier.testTag("item"))
            }
            Box(Modifier.testTag("drawer")) {
                BasicText("Home of the drawer", Modifier.testTag("item"))
            }
        }

        // when
        val node = onNodeWithTagPath("drawer", "item")

        // then
        node.assertTextEquals("Home of the drawer")
    }

    @Test
    fun `should find a node any number of nodes below the one it is within`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.testTag("screen")) {
                Box {
                    Box(Modifier.testTag("card")) {
                        Box {
                            BasicText("The title", Modifier.testTag("title"))
                        }
                    }
                }
            }
        }

        // when
        val node = onNodeWithTagPath("screen", "title")

        // then
        node.assertTextEquals("The title")
    }

    @Test
    fun `should not find a node which is not within the one of the tag before`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.testTag("screen")) {
                Box(Modifier.testTag("card"))
                BasicText("The title", Modifier.testTag("title"))
            }
        }

        // when
        val node = onNodeWithTagPath("screen", "card", "title")

        // then
        node.assertDoesNotExist()
    }

    @Test
    fun `should not find a node whose path is given in another order`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.testTag("screen")) {
                Box(Modifier.testTag("card")) {
                    BasicText("The title", Modifier.testTag("title"))
                }
            }
        }

        // when
        val node = onNodeWithTagPath("card", "screen", "title")

        // then
        node.assertDoesNotExist()
    }

    @Test
    fun `should find a node merged into the one it is within only in the unmerged tree`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.testTag("button").semantics(mergeDescendants = true) {}) {
                BasicText("The label", Modifier.testTag("label"))
            }
        }

        // when
        val merged = onNodeWithTagPath("button", "label")
        val unmerged = onNodeWithTagPath("button", "label", useUnmergedTree = true)

        // then
        merged.assertDoesNotExist()
        unmerged.assertTextEquals("The label")
    }

    @Test
    fun `should match every node of a path as a matcher`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.testTag("list")) {
                BasicText("First", Modifier.testTag("item"))
                BasicText("Second", Modifier.testTag("item"))
            }
            BasicText("Third", Modifier.testTag("item"))
        }

        // when
        val nodes = onAllNodes(hasTagPath("list", "item"))

        // then
        nodes.assertCountEquals(2)
    }

    @Test
    fun `should refuse a path of no tags`() {
        // when
        val failure = assertFailsWith<IllegalArgumentException> {
            hasTagPath()
        }

        // then
        assert(failure.message == "The path must have a tag at least")
    }

}
