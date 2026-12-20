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

import com.xemantic.kotlin.test.assert
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import com.xemantic.ui.tree.descendants
import kotlin.test.Test

/**
 * What the tree of the tree screen adds to the `TreeNodeViewModel` of xemantic-ui-tree,
 * whose logic is the matter of `TreeNodeViewModelTest` there.
 */
class ModuleTreeTest {

    @Test
    fun `should start with only the root expanded`() {
        // when
        val tree = ModuleTree()

        // then
        tree should {
            have(expandable.expanded.value)
            have(children.map { it.name } == listOf("Components", "Tools"))
            have(descendants.count() == 7) // the two groups, and the five modules in them
            have(descendants.none { it.expandable!!.expanded.value })
        }
    }

    @Test
    fun `should show the description of a module as it was written once toggled`() {
        // given
        val module = ModuleTree().children.first().children.first()
        assert(!module.raw.value) // rendered from the start

        // when
        module.toggleRaw()

        // then
        assert(module.raw.value)

        // when
        module.toggleRaw()

        // then
        assert(!module.raw.value)
    }

}
