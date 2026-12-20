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

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag

/**
 * Finds the node tagged with the last tag of the [path], within the one tagged with the tag before it, and so on:
 * a path through the tree of components, each tag being the one given to a component in its source.
 *
 * ```kotlin
 * onNodeWithTagPath("screen:Home", "x-ui-theme-switcher").performClick()
 * ```
 *
 * A node is within another one at any depth, so a path names only the nodes telling where the node is,
 * and it tells apart the nodes of the same tag, like an item being both on a rail and in a drawer.
 * What the node shows is asserted on the node found, instead of finding it by a text, which may stand twice.
 *
 * @param path the tags, from the outermost node to the node to find, one at least.
 * @param useUnmergedTree whether the node is looked for in the unmerged tree,
 *   where the text of a button is a node of its own, like with `onNodeWithTag` of Compose.
 * @throws IllegalArgumentException if the path has no tags.
 * @see hasTagPath
 */
public fun SemanticsNodeInteractionsProvider.onNodeWithTagPath(
    vararg path: String,
    useUnmergedTree: Boolean = false
): SemanticsNodeInteraction = onNode(hasTagPath(*path), useUnmergedTree)

/**
 * Matches a node tagged with the last tag of the [path], within a node tagged with the tag before it, and so on,
 * for the finders and the assertions taking a matcher:
 *
 * ```kotlin
 * onAllNodes(hasTagPath("x-ui-navigation-rail", "item")).assertCountEquals(2)
 * ```
 *
 * @param path the tags, from the outermost node to the node to match, one at least.
 * @throws IllegalArgumentException if the path has no tags.
 * @see onNodeWithTagPath
 */
public fun hasTagPath(vararg path: String): SemanticsMatcher {
    require(path.isNotEmpty()) { "The path must have a tag at least" }
    return path.drop(1).fold(hasTestTag(path.first())) { within, tag ->
        hasTestTag(tag) and hasAnyAncestor(within)
    }
}
