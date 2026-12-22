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
import com.xemantic.ui.tree.TreeNodeViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.intellij.lang.annotations.Language

/**
 * The tree of the tree screen: the modules of xemantic-ui in their groups, the root of it expanded from the start.
 *
 * @param children the groups of the modules.
 */
class ModuleTree(
    override val children: List<Group> = moduleGroups()
) : TreeNodeViewModel {

    override val expandable = Expandable(expanded = true)

}

/**
 * Some modules of xemantic-ui, a node of the second level of the tree.
 *
 * @param name what the modules have in common.
 * @param children the modules.
 */
class Group(
    val name: String,
    override val children: List<Module>
) : TreeNodeViewModel {

    override val expandable = Expandable()

}

/**
 * A module of xemantic-ui, a node of the third level of the tree, with its description under it.
 *
 * @param name what the module is called.
 * @param description what the module does, in Markdown.
 */
class Module(
    val name: String,
    @Language("markdown") val description: String
) : TreeNodeViewModel {

    override val expandable = Expandable()

    /** Whether the description is shown as it was written, and not as what the Markdown stands for. */
    val raw: StateFlow<Boolean>
        field = MutableStateFlow(false)

    /** Shows the description as it was written, or rendered again. */
    fun toggleRaw() {
        raw.update { !it }
    }

}

/** The modules of xemantic-ui: the ones displaying something, and the ones displaying nothing. */
private fun moduleGroups() = listOf(
    Group(
        name = "Components",
        children = listOf(
            Module(
                name = "xemantic-ui-time",
                description = "An instant, in the **time zone of the user**, formatted by a function like `toLocalDateTime()`."
            ),
            Module(
                name = "xemantic-ui-navigation",
                description = """
                    The destinations of an application, in a window of *any* size:
                    
                    - a **rail** next to the screen, where there is room for it,
                    - a **menu button** opening a drawer, where there is none.
                """.trimIndent()
            ),
            Module(
                name = "xemantic-ui-tree",
                description = """
                    This very tree, a node added by `treeNode`:
                    
                    1. a click on the label asks the `Expandable` of the node to toggle,
                    2. the body of the node is rendered *once it is shown*.
                """.trimIndent()
            ),
            Module(
                name = "xemantic-ui-filament",
                description = "A **3D scene**, rendered by Google Filament: a `FilamentContent` of common code."
            )
        )
    ),
    Group(
        name = "Tools",
        children = listOf(
            Module(
                name = "xemantic-ui-router",
                description = "Follows the links, and the history, **without** reloading the page."
            ),
            Module(
                name = "xemantic-ui-storage",
                description = "Keeps a map of texts *on the device*, behind the `LocalStorage` interface."
            )
        )
    )
)
