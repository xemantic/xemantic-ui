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
import com.xemantic.ui.demo.i18n.translations
import kotlin.test.Test

class DestinationTest {

    @Test
    fun `should call its places by the strings given`() {
        // given
        val strings = DemoStrings.translations["en"]

        // when
        val titles = listOf(
            Destination.Home,
            Destination.Features,
            Destination.Feature.TIME,
            Destination.Settings,
            Destination.NotFound("/nowhere")
        ).map { it.title(strings) }

        // then
        assert(titles == listOf("Home", "Features", "Time", "Settings", "Not found"))
    }

    @Test
    fun `should describe its places by the strings given`() {
        // given
        val strings = DemoStrings.translations["en"]

        // when
        val section = Destination.Features.description(strings)
        val feature = Destination.Feature.TIME.description(strings)

        // then
        assert(section == "The features of xemantic-ui, each of them shown at work.")
        assert(feature == "An instant told in the time zone, and in the language, of the user.")
    }

    @Test
    fun `should lead to its sections with items labeled by the strings given`() {
        // given
        val strings = DemoStrings.translations["en"]

        // when
        val items = Destination.items(strings)

        // then
        assert(items.map { it.destination } == listOf(Destination.Home, Destination.Features, Destination.Settings))
        assert(items.map { it.label } == listOf("Home", "Features", "Settings"))
        assert(items.map { it.icon } == listOf("home", "widgets", "settings"))
    }

    @Test
    fun `should have a feature in the section of the features and any other place in its own`() {
        // when
        val categories = Destination.Feature.entries.map { Destination.category(it) }

        // then
        assert(categories.all { it == Destination.Features })
        assert(Destination.category(Destination.Home) == Destination.Home)
        assert(Destination.category(Destination.Settings) == Destination.Settings)
        assert(Destination.category(Destination.NotFound("/features/nothing")) == Destination.NotFound("/features/nothing"))
    }

}
