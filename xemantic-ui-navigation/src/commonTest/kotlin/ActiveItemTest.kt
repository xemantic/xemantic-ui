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
 * Which item is the active one where the user is, according to the [NavigationViewModel].
 */
class ActiveItemTest {

    private val home = NavigationItem<Place>(Place.Home, "Home", "home")
    private val settings = NavigationItem<Place>(Place.Settings, "Settings", "settings")

    @Test
    fun `should have the item active at its destination`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        val active = viewModel.active(settings, Place.Settings)

        // then
        assert(active)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have the item active where its destination is the category`() {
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
        val active = viewModel.active(settings, Place.Profile("alice"))

        // then
        assert(active)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have the item active at its destination also when that has another category`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { Place.Home }
        )

        // when
        val active = viewModel.active(settings, Place.Settings)

        // then
        assert(active)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should not have the item active somewhere else`() {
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
        val active = viewModel.active(settings, Place.About)

        // then
        assert(!active)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should not have the item of another category active`() {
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
        val active = viewModel.active(home, Place.Profile("alice"))

        // then
        assert(!active)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have each destination as a category of its own unless told`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        val active = viewModel.active(settings, Place.Profile("alice"))

        // then
        assert(!active)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}
