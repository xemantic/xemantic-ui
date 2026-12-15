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

class ScreenTest {

    @Test
    fun `should find the home screen at the root`() {
        // given
        val strings = DemoStrings.translations["en"]
        val location = "/"

        // when
        val screen = Screen.at(location)
        val feature = Screen.Feature.at(location)
        val title = strings.titleAt(location)

        // then
        assert(screen == Screen.HOME)
        assert(feature == null)
        assert(title == "Home")
    }

    @Test
    fun `should find a section whatever the query and the fragment`() {
        // given
        val strings = DemoStrings.translations["en"]
        val location = "/features?from=test#top"

        // when
        val screen = Screen.at(location)
        val feature = Screen.Feature.at(location)
        val title = strings.titleAt(location)

        // then
        assert(screen == Screen.FEATURES)
        assert(feature == null)
        assert(title == "Features")
    }

    @Test
    fun `should find a feature below the features`() {
        // given
        val strings = DemoStrings.translations["en"]
        val location = "/features/time"

        // when
        val screen = Screen.at(location)
        val feature = Screen.Feature.at(location)
        val title = strings.titleAt(location)

        // then
        assert(screen == Screen.FEATURES)
        assert(feature == Screen.Feature.TIME)
        assert(title == "Time")
    }

    @Test
    fun `should find no screen where there is no such feature`() {
        // given
        val strings = DemoStrings.translations["en"]
        val location = "/features/nothing"

        // when
        val screen = Screen.at(location)
        val feature = Screen.Feature.at(location)
        val title = strings.titleAt(location)

        // then
        assert(screen == null)
        assert(feature == null)
        assert(title == "Not found")
    }

    @Test
    fun `should find no screen where there is none`() {
        // given
        val strings = DemoStrings.translations["en"]
        val location = "/nowhere"

        // when
        val screen = Screen.at(location)
        val title = strings.titleAt(location)

        // then
        assert(screen == null)
        assert(title == "Not found")
    }

    @Test
    fun `should call its screens by the strings given`() {
        // given
        val strings = DemoStrings.translations["en"]

        // when
        val title = strings.titleAt("/")
        val labels = Screen.destinations(strings).map { it.label }

        // then
        assert(title == "Home")
        assert(labels == listOf("Home", "Features"))
    }

    @Test
    fun `should describe its screens by the strings given`() {
        // given
        val strings = DemoStrings.translations["en"]

        // when
        val section = Screen.FEATURES.description(strings)
        val feature = Screen.Feature.TIME.description(strings)

        // then
        assert(section == "The features of xemantic-ui, each of them shown at work.")
        assert(feature == "An instant told in the time zone, and in the language, of the user.")
    }

}
