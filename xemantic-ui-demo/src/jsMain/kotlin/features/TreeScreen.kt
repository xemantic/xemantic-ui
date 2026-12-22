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

package com.xemantic.ui.demo.features

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.html.button
import com.xemantic.kotlin.js.dom.html.code
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.labelled
import com.xemantic.kotlin.js.dom.html.pre
import com.xemantic.ui.demo.common.markdown
import com.xemantic.ui.demo.features.tree.Module
import com.xemantic.ui.demo.features.tree.ModuleTree
import com.xemantic.ui.icon.icon
import com.xemantic.ui.tree.allExpanded
import com.xemantic.ui.tree.toggleAll
import com.xemantic.ui.tree.treeNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * xemantic-ui-tree: a single tree of the modules of xemantic-ui, small, but with all a tree is used for in it:
 * the nodes nested three levels deep, each told with the count of what is under it, a leaf, with what stands at the end of its label,
 * an action expanding, or collapsing, the nodes under it,
 * Markdown under a node, and an action changing how it is shown.
 *
 * @param scope what the tree collects in, cancelled when the screen is replaced.
 */
fun NodeBuilder<*>.treeScreen(scope: CoroutineScope) {
    div {
        markdown(
            scope,
            """
            A node is added by `treeNode(scope, expandable, label = { … }) { … }`.
            A click on its label asks its `Expandable` to toggle, and what is nested under it is rendered only once it is shown.
            A node without an `Expandable` is a leaf, with nothing to open.
            
            The count of what is under a node follows its name, whether the node is open or not.
            What stands at the end of a label is the `aside` of a node, and a button there one of its `actions`,
            offered only while the node is expanded: the one of the root expands all the nodes under it, or collapses them once they all are expanded,
            and the chip of a module, once chosen, shows its description as it was written, not rendered as Markdown.
            """.trimIndent()
        )
    }
    // xemantic-ui-tree: what the tree shows, and what its actions do, is its view model, common code,
    // each node a TreeNodeViewModel, so that the action of the root is the toggleAll() of the module:
    // the tree here only renders it, as the one made of Compose components is going to
    val tree = ModuleTree()
    treeNode(
        scope = scope,
        expandable = tree.expandable,
        // the groups, and the leaf after them
        label = { +"xemantic-ui (${tree.children.size + 1})" },
        actions = { scope ->
            // a utility of the row, not what the screen is for: a button of only an icon, the least of the buttons,
            // told by its label to a screen reader, and by its title to the pointer staying on it.
            // A single button, so the focus stays on it: it expands all there is until nothing is left to expand,
            // and only then collapses it. The root stays open: its actions are offered only while it is
            button("small circle transparent ripple") {
                onClick { tree.toggleAll() }
                val action = icon("expand_all", klass = "small")
                tree.allExpanded.onEach {
                    // xemantic-ui-icon: another icon is shown by changing the text of the element
                    if (it) {
                        labelled("Collapse all")
                        action.textContent = "collapse_all"
                    } else {
                        labelled("Expand all")
                        action.textContent = "expand_all"
                    }
                }.launchIn(scope)
            }
        }
    ) { scope ->
        tree.children.forEach { group ->
            treeNode(
                scope = scope,
                expandable = group.expandable,
                label = { +"${group.name} (${group.children.size})" }
            ) { scope ->
                group.children.forEach { moduleNode(it, scope) }
            }
        }
        // a leaf, with nothing to open, and with what stands at the end of its label
        treeNode(scope, label = { +"License" }, aside = { +"Apache-2.0" })
    }
}

/** A module: its description under its name, in Markdown, or as it was written, which the action of the node switches between. */
private fun NodeBuilder<*>.moduleNode(
    module: Module,
    scope: CoroutineScope
) {
    treeNode(
        scope = scope,
        expandable = module.expandable,
        name = module.name,
        label = { code { +module.name } },
        actions = { scope ->
            // a chip to choose, not a button named after what it switches to: it is called the same whether chosen or not,
            // and tells which of the two it is, filled to the eye, and pressed to a screen reader
            button("chip ripple") {
                +"Raw"
                onClick { module.toggleRaw() }
                // the scope of the actions: collected only while the node is expanded
                module.raw.onEach { raw ->
                    node.classList.toggle("fill", raw)
                    aria["pressed"] = "$raw"
                }.launchIn(scope)
            }
        }
    ) { scope ->
        div {
            val description = this
            module.raw.onEach { raw ->
                // in place of what was shown, not after it
                description {
                    if (raw) pre { +module.description }
                    else markdown(scope, module.description)
                }
            }.launchIn(scope)
        }
    }
}
