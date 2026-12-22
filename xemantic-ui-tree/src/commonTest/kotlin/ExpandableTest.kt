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
import kotlin.test.Test

class ExpandableTest {

    @Test
    fun `should start collapsed`() {
        // when
        val expandable = Expandable()

        // then
        assert(!expandable.expanded.value)
    }

    @Test
    fun `should start expanded when told to`() {
        // when
        val expandable = Expandable(expanded = true)

        // then
        assert(expandable.expanded.value)
    }

    @Test
    fun `should expand and collapse again when toggled`() {
        // given
        val expandable = Expandable()

        // when
        expandable.toggle()

        // then
        assert(expandable.expanded.value)

        // when
        expandable.toggle()

        // then
        assert(!expandable.expanded.value)
    }

    @Test
    fun `should stay expanded when expanded again`() {
        // given
        val expandable = Expandable()

        // when
        expandable.expand()
        expandable.expand()

        // then
        assert(expandable.expanded.value)
    }

    @Test
    fun `should stay collapsed when collapsed again`() {
        // given
        val expandable = Expandable(expanded = true)

        // when
        expandable.collapse()
        expandable.collapse()

        // then
        assert(!expandable.expanded.value)
    }

}
