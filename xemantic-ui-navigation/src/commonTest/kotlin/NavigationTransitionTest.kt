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

package com.xemantic.ui.navigation

import com.xemantic.kotlin.test.assert
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

/**
 * How a screen takes the place of another, according to the [NavigationViewModel].
 */
class NavigationTransitionTest {

    private val home = NavigationItem<Place>(Place.Home, "Home", "home")
    private val settings = NavigationItem<Place>(Place.Settings, "Settings", "settings")

    @Test
    fun `should go forward to a destination below the one left`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        val transition = viewModel.transition(from = Place.Settings, to = Place.Profile("alice"))

        // then
        assert(transition == NavigationTransition.FORWARD)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should go backward to the destination the one left is below`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        val transition = viewModel.transition(from = Place.Profile("alice"), to = Place.Settings)

        // then
        assert(transition == NavigationTransition.BACKWARD)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should switch at the top level between the destinations of two items`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        val transition = viewModel.transition(from = Place.Home, to = Place.Settings)

        // then
        assert(transition == NavigationTransition.TOP_LEVEL)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should switch at the top level to a destination below another one than the one left`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        val transition = viewModel.transition(from = Place.Home, to = Place.Profile("alice"))

        // then
        assert(transition == NavigationTransition.TOP_LEVEL)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should switch at the top level between two destinations below the same one`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        val transition = viewModel.transition(from = Place.Profile("alice"), to = Place.Profile("bob"))

        // then
        assert(transition == NavigationTransition.TOP_LEVEL)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should switch at the top level from below a destination to another one`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        val transition = viewModel.transition(from = Place.Profile("alice"), to = Place.Home)

        // then
        assert(transition == NavigationTransition.TOP_LEVEL)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}
