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
 * What a destination is below, according to the [NavigationViewModel], and going up there.
 */
class ParentTest {

    private val home = NavigationItem<Place>(Place.Home, "Home", "home")
    private val settings = NavigationItem<Place>(Place.Settings, "Settings", "settings")

    @Test
    fun `should have a destination below its category`() {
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
        val parent = viewModel.parent(Place.Profile("alice"))

        // then
        assert(parent == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have no parent of a destination which is a category of its own`() {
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
        val parent = viewModel.parent(Place.Settings)

        // then
        assert(parent == null)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have no parent of any destination unless told its category`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        val parent = viewModel.parent(Place.Profile("alice"))

        // then
        assert(parent == null)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should tell the parent of where the user is when asked of no destination`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )
        viewModel.navigate(Place.Profile("alice"))

        // when
        val parent = viewModel.parent()

        // then
        assert(parent == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move the user up to the parent of where they are`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )
        viewModel.navigate(Place.Profile("alice"))

        // when
        viewModel.navigateUp()

        // then
        assert(viewModel.destination.value == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should leave the user where they are when moved up from the top level`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings),
            storage,
            category = { if (it is Place.Profile) Place.Settings else it }
        )
        viewModel.navigate(Place.About)

        // when
        viewModel.navigateUp()

        // then
        assert(viewModel.destination.value == Place.About)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}
