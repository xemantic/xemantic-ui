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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.dataset
import com.xemantic.kotlin.js.dom.event.onClick
import com.xemantic.kotlin.js.dom.html.details
import com.xemantic.kotlin.js.dom.html.div
import com.xemantic.kotlin.js.dom.html.span
import com.xemantic.kotlin.js.dom.html.summary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLElement

/**
 * Adds a node of a tree: its [label], and under it the [body], where the nodes nested in it are.
 *
 * ```kotlin
 * val request = Expandable()
 * treeNode(scope, request, label = { +"Request" }, aside = { +"2" }) { scope ->
 *     treeNode(scope, label = { +"model: fable" }) // a leaf
 *     treeNode(scope, Expandable(), label = { +"messages" }) { scope ->
 *         // rendered once the node is expanded
 *     }
 * }
 * ```
 *
 * With an [expandable] it is a `details` element, the [label] its `summary`, a click on which asks to toggle the node:
 * BeerCSS fades the [body] in, and the style sheet draws the line the nested nodes hang on.
 * The [body] is rendered only once it is shown, and stays a part of the page when collapsed.
 *
 * The label is a row of BeerCSS (`div.row`, not the `nav` formatted the same, which would be a landmark of each node):
 * the [label] is its `max` element, pushing the [aside] and the [actions] to the end, so none of them needs a class of the tree.
 * BeerCSS takes the pointer away from what is in a `summary`: a link within the [label] of a node which can be opened is not to be clicked,
 * only the [actions] are given the pointer back.
 *
 * Without an [expandable] it is a leaf, with nothing to open: the [body], if there is one, is what is told of the leaf, and always shown.
 *
 * The tree is made of nested `details`, and not of the `tree` role, which would promise a navigation with the arrow keys.
 *
 * Its style sheet is the `xemantic-ui/xemantic-ui-tree.css` resource of this module, which the `collectComponentStyles` task
 * of the `com.xemantic.ui` gradle plugin hands to the bundler of the application. The modules of BeerCSS it is made of
 * are imported from the `beercss` npm package, see [treeStyles].
 * The classes the tree adds of its own all start with `x-ui-tree-`: `x-ui-tree-node`, `x-ui-tree-leaf` and `x-ui-tree-body`,
 * so that a `node` or a `body` class of the application, or of another library, does not reach into the tree.
 *
 * @param scope the scope the node being expanded is collected in, also given to the [body].
 * @param expandable whether the body is shown, `null` of a leaf.
 * @param klass what the node is of, a class next to the `x-ui-tree-node` one, the only one without the prefix.
 * @param name what the node is called among the ones next to it, the `data-name` of the element.
 * @param type what kind of a thing the node shows, the `data-type` of the element.
 * @param label what the node is called, always shown.
 * @param aside what stands at the end of the label, e.g. a count of what is under the node, whether the node is open or not.
 * @param actions what can be done to the body, rendered at the end of the label only while the body is shown,
 *   in a scope lasting as long as they do. A click on one of them is not a click on the label. A leaf has none.
 * @param body what is under the node.
 * @return the element added.
 */
public fun NodeBuilder<*>.treeNode(
    scope: CoroutineScope,
    expandable: Expandable? = null,
    klass: String? = null,
    name: String? = null,
    type: String? = null,
    label: NodeBuilder<*>.() -> Unit,
    aside: (NodeBuilder<*>.() -> Unit)? = null,
    actions: (NodeBuilder<*>.(scope: CoroutineScope) -> Unit)? = null,
    body: (NodeBuilder<*>.(scope: CoroutineScope) -> Unit)? = null
): HTMLElement {
    treeStyles()
    if (expandable == null) {
        return div(classes("x-ui-tree-node x-ui-tree-leaf", klass)) {
            name?.let { dataset["name"] = it }
            type?.let { dataset["type"] = it }
            div("row tiny-space") {
                div("max") { label() }
                if (aside != null) {
                    span { aside() }
                }
            }
            if (body != null) {
                div("x-ui-tree-body") { body(scope) }
            }
        }
    }
    return details(classes("x-ui-tree-node", klass)) {
        val element = node
        name?.let { dataset["name"] = it }
        type?.let { dataset["type"] = it }
        summary {
            onClick {
                // the view model decides, the element only shows what it decided
                it.preventDefault()
                expandable.toggle()
            }
            div("row tiny-space") {
                div("max") { label() }
                if (aside != null) {
                    span { aside() }
                }
                if (actions != null) {
                    // a row of their own, which the style sheet gives the pointer back to
                    div("row tiny-space") {
                        onClick { it.stopPropagation() }
                        val place = this
                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            expandable.expanded.collectLatest { expanded ->
                                // whatever the actions collect is abandoned together with them, when the node collapses
                                coroutineScope {
                                    val actionsScope = this
                                    place {
                                        if (expanded) {
                                            actions(actionsScope)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        div("x-ui-tree-body") {
            val content = this
            var rendered = false
            // a node expanded from the start is shown open before returning, whatever the dispatcher of the scope
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                expandable.expanded.collect { expanded ->
                    if (expanded && !rendered) {
                        rendered = true
                        if (body != null) {
                            content { body(scope) }
                        }
                    }
                    element.open = expanded
                }
            }
        }
    }
}

/**
 * The classes of the tree, followed by the ones the application gives, if any.
 */
private fun classes(
    own: String,
    klass: String?
): String = if (klass.isNullOrBlank()) own else "$own $klass"
