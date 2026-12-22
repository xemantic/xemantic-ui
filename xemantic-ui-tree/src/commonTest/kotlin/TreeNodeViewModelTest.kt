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

import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class TreeNodeViewModelTest {

    /** A node of the tree of each test: what can be opened, unless told to be a leaf. */
    private class Node(
        override val expandable: Expandable? = Expandable(),
        override val children: List<Node> = emptyList()
    ) : TreeNodeViewModel

    // root
    // ├── branch
    // │   ├── twig
    // │   └── leaf, with nothing to open
    // └── bud
    private val twig = Node()
    private val leaf = Node(expandable = null)
    private val branch = Node(children = listOf(twig, leaf))
    private val bud = Node()
    private val root = Node(expandable = Expandable(expanded = true), children = listOf(branch, bud))

    @Test
    fun `should be a leaf with nothing under it unless told otherwise`() {
        // when
        val node = object : TreeNodeViewModel {}

        // then
        node should {
            have(expandable == null)
            have(children.isEmpty())
            have(descendants.none())
        }
    }

    @Test
    fun `should tell all the nodes under a node with each before the ones under it`() {
        // when
        val descendants = root.descendants.toList()

        // then
        assert(descendants == listOf(branch, twig, leaf, bud))
    }

    @Test
    fun `should tell the nodes under a node as they are when asked`() {
        // given
        val children = mutableListOf<TreeNodeViewModel>(twig)
        val growing = object : TreeNodeViewModel {
            override val children get() = children
        }
        assert(growing.descendants.toList() == listOf(twig))

        // when
        children += bud

        // then
        assert(growing.descendants.toList() == listOf(twig, bud))
    }

    @Test
    fun `should expand all the nodes under a node but not the node itself`() = runTest {
        // when
        branch.expandAll()

        // then
        assert(twig.expandable!!.expanded.value)
        assert(!branch.expandable!!.expanded.value)
        assert(!bud.expandable!!.expanded.value)
        assert(branch.allExpanded.first())
        assert(!root.allExpanded.first())
    }

    @Test
    fun `should collapse all the nodes under a node but not the node itself`() = runTest {
        // given
        root.expandAll()

        // when
        root.collapseAll()

        // then
        assert(root.expandable!!.expanded.value)
        assert(root.descendants.mapNotNull { it.expandable }.none { it.expanded.value })
        assert(!root.allExpanded.first())
    }

    @Test
    fun `should expand all the nodes when toggled with only some of them expanded`() = runTest {
        // given
        branch.expandable!!.expand()

        // when
        root.toggleAll()

        // then
        assert(root.descendants.mapNotNull { it.expandable }.all { it.expanded.value })
        assert(root.allExpanded.first())
    }

    @Test
    fun `should collapse all the nodes when toggled with all of them expanded`() = runTest {
        // given
        root.expandAll()

        // when
        root.toggleAll()

        // then
        assert(root.descendants.mapNotNull { it.expandable }.none { it.expanded.value })
    }

    @Test
    fun `should have nothing left to expand under a node with only leaves under it`() = runTest {
        // given
        val node = Node(children = listOf(leaf))

        // when
        node.toggleAll() // nothing to expand, and nothing to collapse

        // then
        assert(node.allExpanded.first())
    }

    @Test
    fun `should have nothing left to expand under a node with nothing under it`() = runTest {
        // then
        assert(twig.allExpanded.first())
    }

    @Test
    fun `should tell whether all the nodes are expanded as they expand and collapse`() = runTest {
        // given
        val told = mutableListOf<Boolean>()
        val dispatcher = @OptIn(ExperimentalCoroutinesApi::class) UnconfinedTestDispatcher(testScheduler)
        val collecting = launch(dispatcher) {
            root.allExpanded.toList(told)
        }

        // when
        branch.expandable!!.expand() // not all of them yet
        root.expandAll()
        twig.expandable!!.collapse()
        collecting.cancel()

        // then
        assert(told == listOf(false, true, false))
    }

}
