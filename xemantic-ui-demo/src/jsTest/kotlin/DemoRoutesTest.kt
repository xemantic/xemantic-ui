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

package com.xemantic.ui.demo

import com.xemantic.kotlin.test.assert
import kotlin.test.Test

class DemoRoutesTest {

    @Test
    fun `should find home at the root`() {
        // when
        val destination = DemoRoutes.destination("/")

        // then
        assert(destination == Destination.Home)
    }

    @Test
    fun `should find a section whatever the query and the fragment`() {
        // when
        val destination = DemoRoutes.destination("/features?from=test#top")

        // then
        assert(destination == Destination.Features)
    }

    @Test
    fun `should find a feature below the features`() {
        // when
        val destination = DemoRoutes.destination("/features/time")

        // then
        assert(destination == Destination.Feature.TIME)
    }

    @Test
    fun `should find nothing where there is no such feature`() {
        // when
        val destination = DemoRoutes.destination("/features/nothing?from=test")

        // then
        assert(destination == Destination.NotFound("/features/nothing"))
    }

    @Test
    fun `should find nothing where there is no screen`() {
        // when
        val destination = DemoRoutes.destination("/nowhere")

        // then
        assert(destination == Destination.NotFound("/nowhere"))
    }

    @Test
    fun `should have each place where it is found again`() {
        // given
        val places = buildList {
            addAll(listOf(Destination.Home, Destination.Features))
            addAll(Destination.Feature.entries)
            add(Destination.NotFound("/nowhere"))
        }

        // when
        val locations = places.map { DemoRoutes.location(it) }

        // then
        assert(locations == listOf(
            "/", "/features", "/features/time", "/features/navigation", "/features/theme", "/features/tree", "/nowhere"
        ))
        assert(locations.map { DemoRoutes.destination(it) } == places)
    }

}
