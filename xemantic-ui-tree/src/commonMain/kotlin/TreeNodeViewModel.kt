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

package com.xemantic.ui.tree

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf

/**
 * The view model of a node of a tree: what a view of the node shows, and what it asks for, whatever the node is displayed with,
 * BeerCSS elements or Compose components.
 *
 * It is an interface, so that a node of an application can be of any class, with the state of its own,
 * and tell the nodes under it as what they are:
 *
 * ```kotlin
 * class Folder(
 *     val name: String,
 *     override val children: List<File>
 * ) : TreeNodeViewModel {
 *     override val expandable = Expandable()
 * }
 * ```
 *
 * What is done to all the nodes under a node, like [expandAll], or [toggleAll], the action of a single button,
 * is an extension, reading the [children] when called.
 *
 * It is the view model of a tree which is all there from the start:
 * nothing tells a view that the [children] changed.
 */
public interface TreeNodeViewModel {

    /** Whether what is under the node is shown, `null` of a leaf, a node with nothing to open. */
    public val expandable: Expandable? get() = null

    /** The nodes under this one, none of a node with nothing to nest. */
    public val children: List<TreeNodeViewModel> get() = emptyList()

}

/** All the nodes under this one, however deep, each before the ones under it, as they are when the sequence is run through. */
public val TreeNodeViewModel.descendants: Sequence<TreeNodeViewModel>
    get() = children.asSequence().flatMap { sequenceOf(it) + it.descendants }

/**
 * Whether all the nodes under this one are expanded, so that there is nothing left to expand.
 * The leaves do not count, and with only them under the node, or with nothing, it is `true`.
 *
 * The nodes are the ones there when the flow starts to be collected: a node added later is not seen until it is collected again.
 */
public val TreeNodeViewModel.allExpanded: Flow<Boolean>
    get() {
        val expanded = descendants.mapNotNull { it.expandable?.expanded }.toList()
        return if (expanded.isEmpty()) {
            flowOf(true)
        } else {
            combine(expanded) { each -> each.all { it } }.distinctUntilChanged()
        }
    }

/** Expands all the nodes under this one, but not the node itself. */
public fun TreeNodeViewModel.expandAll() {
    descendants.forEach { it.expandable?.expand() }
}

/** Collapses all the nodes under this one, but not the node itself. */
public fun TreeNodeViewModel.collapseAll() {
    descendants.forEach { it.expandable?.collapse() }
}

/**
 * Does what a single action of the node does: expands all the nodes under it,
 * until there is nothing left to expand, and only then collapses them.
 */
public fun TreeNodeViewModel.toggleAll() {
    if (descendants.mapNotNull { it.expandable }.all { it.expanded.value }) collapseAll() else expandAll()
}
