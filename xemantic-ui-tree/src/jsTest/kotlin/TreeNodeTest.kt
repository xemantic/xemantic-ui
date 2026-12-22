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

import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.nodes
import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.w3c.dom.Element
import org.w3c.dom.HTMLDetailsElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import kotlin.test.AfterTest
import kotlin.test.Test

/**
 * What the web variant adds to the [Expandable], whose logic is the matter of `ExpandableTest`:
 * a node being expanded becoming the document, and a click becoming a call.
 */
class TreeNodeTest {

    // what collects is told a node is expanded in the middle of the call expanding it, so a test sees the document change at once
    private val scope = CoroutineScope(Dispatchers.Unconfined)

    // of a page, where it is told only after the code running now returns
    private val dispatchingScope = MainScope()

    private val outer = Expandable()

    private val inner = Expandable(expanded = true)

    private var clicks = 0

    private var innerRendered = 0

    @AfterTest
    fun cleanUp() {
        scope.cancel()
        dispatchingScope.cancel()
    }

    /** A tree of an outer node, an inner one under it, and two leaves under that one. */
    private fun tree(): HTMLElement = nodes.treeNode(
        scope = scope,
        expandable = outer,
        klass = "outer",
        label = { +"Outer" },
        aside = { +"3" },
        actions = {
            button(type = "button") {
                onClick { clicks++ }
                +"Act"
            }
        }
    ) { scope ->
        p("about") { +"About the outer." }
        treeNode(scope, inner, klass = "inner", name = "in", type = "kind", label = { +"Inner" }) { scope ->
            innerRendered++
            treeNode(scope, klass = "described", label = { +"Leaf" }) {
                p { +"About the leaf." }
            }
            treeNode(scope, klass = "bare", label = { +"Bare" })
        }
    }

    /** The text of each element the [selector] finds within this one. */
    private fun Element.texts(selector: String): List<String?> =
        querySelectorAll(selector).asList().map { it.textContent }

    /** Clicks the only element the [selector] finds within this one. */
    private fun Element.click(selector: String) {
        (querySelectorAll(selector).asList().single() as HTMLElement).click()
    }

    private fun Element.has(selector: String) = querySelector(selector) != null

    private fun Element.isOpen(selector: String) = (querySelector(selector) as HTMLDetailsElement).open

    /** Whether this node, itself the details, is open. */
    private val HTMLElement.isOpen get() = (this as HTMLDetailsElement).open

    @Test
    fun `should show a node as details with its label as the summary`() {
        // when
        val tree = tree()

        // then
        tree should {
            // a row of BeerCSS, the label taking what the others leave of it
            have(matches("details.x-ui-tree-node.outer"))
            have(texts(":scope > summary > div.row.tiny-space > div.max") == listOf("Outer"))
            // what stands at the end of the label is there, whether the node is open or not: the aside, and the place of the actions
            have(texts(".outer > summary > .row > *") == listOf("Outer", "3", ""))
            have(!isOpen)
            // what is under a node is rendered only once it is shown
            have(has(".outer > .x-ui-tree-body"))
            have(!has(".outer > .x-ui-tree-body > *"))
        }
    }

    @Test
    fun `should return the element of the node`() {
        // when
        val node = nodes.treeNode(scope, Expandable(), label = { +"Node" })
        val leaf = nodes.treeNode(scope, label = { +"Leaf" })

        // then
        assert(node.className == "x-ui-tree-node")
        assert(leaf.className == "x-ui-tree-node x-ui-tree-leaf")
    }

    @Test
    fun `should toggle the expandable when the label is clicked`() {
        // given
        val tree = tree()

        // when
        tree.click(".outer > summary")

        // then
        assert(outer.expanded.value)
        assert(tree.isOpen)

        // when
        tree.click(".outer > summary")

        // then
        assert(!outer.expanded.value)
        assert(!tree.isOpen)
    }

    @Test
    fun `should open and close a node as its expandable tells`() {
        // given
        val tree = tree()

        // when
        outer.expand()

        // then
        assert(tree.isOpen)

        // when
        outer.collapse()

        // then
        assert(!tree.isOpen)
    }

    @Test
    fun `should show a node expanded from the start at once also in a scope dispatching later`() {
        // when
        val node = nodes.treeNode(dispatchingScope, Expandable(expanded = true), klass = "open", label = { +"Open" }) {
            p { +"Shown." }
        }

        // then
        node should {
            have(isOpen)
            have(texts(".open > .x-ui-tree-body > *") == listOf("Shown."))
        }
    }

    @Test
    fun `should nest the nodes under an expanded node`() {
        // given
        val tree = tree()

        // when
        tree.click(".outer > summary")

        // then
        tree should {
            have(texts(".outer > .x-ui-tree-body > *") == listOf("About the outer.", "InnerLeafAbout the leaf.Bare"))
            have(
                texts(
                    ".outer > .x-ui-tree-body > details.x-ui-tree-node.inner[data-name=in][data-type=kind] > summary > .row > .max"
                ) == listOf("Inner")
            )
            // expanded from the start
            have(isOpen(".inner"))
            have(texts(".inner > .x-ui-tree-body > .x-ui-tree-node > .row > .max") == listOf("Leaf", "Bare"))
        }
    }

    @Test
    fun `should show a node with nothing to expand as a leaf`() {
        // given
        val tree = tree()

        // when
        tree.click(".outer > summary")

        // then
        tree should {
            have(texts(".inner > .x-ui-tree-body > div.x-ui-tree-node.x-ui-tree-leaf.described > div.row.tiny-space > *") == listOf("Leaf"))
            // what is told of a leaf is always shown
            have(texts(".described > .x-ui-tree-body > *") == listOf("About the leaf."))
            have(!has(".bare > .x-ui-tree-body"))
            have(!has(".x-ui-tree-leaf :is(details, summary)"))
        }
    }

    @Test
    fun `should keep what is under a collapsed node as it was rendered`() {
        // given
        val tree = tree()
        tree.click(".outer > summary")
        tree.click(".inner > summary")
        assert(!tree.isOpen(".inner"))

        // when
        tree.click(".outer > summary")

        // then
        assert(!tree.isOpen)
        // it stays a part of the page, for the details to animate its going
        assert(tree.has(".inner .described"))

        // when
        tree.click(".outer > summary")
        tree.click(".inner > summary")

        // then
        assert(tree.isOpen)
        assert(tree.isOpen(".inner"))
        assert(innerRendered == 1)
    }

    @Test
    fun `should offer the actions of a node only while it is expanded`() {
        // given
        val tree = tree()
        assert(!tree.has(".outer > summary > .row > .row button"))

        // when
        tree.click(".outer > summary")

        // then
        tree should {
            // a row of their own within the one of the label
            have(texts(".outer > summary > .row > .row > button") == listOf("Act"))
            have(texts(".outer > summary > .row > *") == listOf("Outer", "3", "Act"))
            // a node without an aside and actions has no place for them
            have(texts(".inner > summary > .row > *") == listOf("Inner"))
        }

        // when
        tree.click(".outer > summary")

        // then
        assert(!tree.has(".outer > summary > .row > .row button"))
    }

    @Test
    fun `should not collapse a node when one of its actions is clicked`() {
        // given
        val tree = tree()
        tree.click(".outer > summary")

        // when
        tree.click(".outer > summary > .row > .row button")

        // then
        assert(clicks == 1)
        // the action is within the summary, and still is no click on the label
        assert(outer.expanded.value)
        assert(tree.isOpen)
    }

}
