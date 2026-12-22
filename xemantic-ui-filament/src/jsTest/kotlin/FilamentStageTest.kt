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

package com.xemantic.ui.filament

import com.xemantic.kotlin.test.assert
import kotlin.test.Test

class FilamentStageTest {

    @Test
    fun `should arrange the views next to each other and on in the next row below the highest one`() {
        // when
        val sheets = arrange(
            sizes = listOf(Size(40, 10), Size(50, 30), Size(20, 10), Size(100, 5)),
            width = 100,
            height = 100
        )

        // then
        assert(
            sheets == listOf(
                listOf(
                    Region(0, left = 0, top = 0, Size(40, 10)),
                    Region(1, left = 40, top = 0, Size(50, 30)),
                    Region(2, left = 0, top = 30, Size(20, 10)),
                    Region(3, left = 0, top = 40, Size(100, 5))
                )
            )
        )
    }

    @Test
    fun `should go on to another sheet once one is full`() {
        // when
        val sheets = arrange(
            sizes = listOf(Size(100, 60), Size(60, 40), Size(60, 40), Size(40, 40)),
            width = 100,
            height = 100
        )

        // then
        assert(
            sheets == listOf(
                listOf(Region(0, left = 0, top = 0, Size(100, 60)), Region(1, left = 0, top = 60, Size(60, 40))),
                listOf(Region(2, left = 0, top = 0, Size(60, 40)), Region(3, left = 60, top = 0, Size(40, 40)))
            )
        )
    }

    @Test
    fun `should give what is larger than a sheet one of its own`() {
        // when
        val sheets = arrange(
            sizes = listOf(Size(200, 300), Size(10, 10)),
            width = 100,
            height = 100
        )

        // then
        assert(
            sheets == listOf(
                listOf(Region(0, left = 0, top = 0, Size(200, 300))),
                listOf(Region(1, left = 0, top = 0, Size(10, 10)))
            )
        )
    }

}
