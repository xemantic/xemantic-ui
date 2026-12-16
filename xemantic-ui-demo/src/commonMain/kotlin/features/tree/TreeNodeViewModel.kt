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

package com.xemantic.ui.demo.features.tree

import com.xemantic.ui.tree.Expandable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/**
 * The view model of a node of a tree: what a view of the node shows, and what it asks for, whatever the node is displayed with,
 * BeerCSS elements or Compose components. A kind of nodes extends it with the state of its own, like [Module.raw].
 *
 * @param children the nodes under this one, none of a node with nothing to nest.
 * @param expanded whether the node is expanded from the start.
 */
abstract class TreeNodeViewModel(
    val children: List<TreeNodeViewModel> = emptyList(),
    expanded: Boolean = false
) {

    /** Whether what is under the node is shown. */
    val expandable = Expandable(expanded)

    /** All the nodes under this one, however deep, each before the ones under it. */
    val descendants: List<TreeNodeViewModel> = children.flatMap { listOf(it) + it.descendants }

    /** Whether all the nodes under this one are expanded, so that there is nothing left to expand. */
    val allExpanded: Flow<Boolean> = if (descendants.isEmpty()) {
        flowOf(true)
    } else {
        combine(descendants.map { it.expandable.expanded }) { expanded -> expanded.all { it } }
    }

    /** Expands all the nodes under this one, but not the node itself. */
    fun expandAll() {
        descendants.forEach { it.expandable.expand() }
    }

    /** Collapses all the nodes under this one, but not the node itself. */
    fun collapseAll() {
        descendants.forEach { it.expandable.collapse() }
    }

    /**
     * Does what a single action of the node does: expands all the nodes under it,
     * until there is nothing left to expand, and only then collapses them.
     */
    fun toggleAll() {
        if (descendants.all { it.expandable.expanded.value }) collapseAll() else expandAll()
    }

}
