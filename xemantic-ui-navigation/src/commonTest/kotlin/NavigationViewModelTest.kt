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
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class NavigationViewModelTest {

    private val home = NavigationItem<Place>(Place.Home, "Home", "home")
    private val settings = NavigationItem<Place>(Place.Settings, "Settings", "settings")

    @Test
    fun `should start at the destination given`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }

        // when
        val viewModel = NavigationViewModel(listOf(home, settings), storage, destination = Place.Settings)

        // then
        viewModel should {
            have(items == listOf(home, settings))
            have(destination.value == Place.Settings)
            have(!active(home))
            have(active(settings))
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start at the destination of the first item when none is given`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }

        // when
        val viewModel = NavigationViewModel(listOf(settings, home), storage)

        // then
        assert(viewModel.destination.value == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move to a destination`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage, destination = Place.Home)

        // when
        viewModel.navigate(Place.Settings)

        // then
        viewModel should {
            have(destination.value == Place.Settings)
            have(!active(home))
            have(active(settings))
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move below the destination of an item`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(
            listOf(home, settings), storage, destination = Place.Home,
            category = { if (it is Place.Profile) Place.Settings else it }
        )

        // when
        viewModel.navigate(Place.Profile("alice"))

        // then
        viewModel should {
            have(destination.value == Place.Profile("alice"))
            have(!active(home))
            have(active(settings))
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move where no item leads to`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage, destination = Place.Home)

        // when
        viewModel.navigate(Place.About)

        // then
        viewModel should {
            have(destination.value == Place.About)
            have(items.none { active(it) })
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start collapsed unless told to start expanded`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }

        // when
        val untold = NavigationViewModel(listOf(home, settings), storage)
        val toldExpanded = NavigationViewModel(listOf(home, settings), storage, expanded = true)

        // then
        assert(!untold.expanded.value)
        assert(toldExpanded.expanded.value)
        verify(exhaustiveOrder) {
            // read by each view model, when it is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"]
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"]
        }
    }

    @Test
    fun `should expand and collapse`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        viewModel.expand()

        // then
        assert(viewModel.expanded.value)

        // when
        viewModel.collapse()

        // then
        assert(!viewModel.expanded.value)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    @Test
    fun `should toggle between collapsed and expanded`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        viewModel.toggleExpanded()

        // then
        assert(viewModel.expanded.value)

        // when
        viewModel.toggleExpanded()

        // then
        assert(!viewModel.expanded.value)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    @Test
    fun `should start as expanded as told without storing it when nothing was chosen`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }

        // when
        val viewModel = NavigationViewModel(listOf(home, settings), storage, expanded = true)

        // then
        assert(viewModel.expanded.value)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start expanded when it was chosen before`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns "true"
        }

        // when
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // then
        assert(viewModel.expanded.value)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start collapsed when it was chosen before`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns "false"
        }

        // when
        val viewModel = NavigationViewModel(listOf(home, settings), storage, expanded = true)

        // then
        assert(!viewModel.expanded.value)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start as expanded as told when what is stored is no choice`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns "maybe"
        }

        // when
        val viewModel = NavigationViewModel(listOf(home, settings), storage, expanded = true)

        // then
        assert(viewModel.expanded.value)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should store the choice whenever it changes`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        viewModel.toggleExpanded()
        viewModel.collapse()
        viewModel.expand()

        // then
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
            storage.put("navigation-expanded", "true")
        }
    }

    @Test
    fun `should not store a choice changing nothing`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        viewModel.collapse()

        // then
        assert(!viewModel.expanded.value)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should keep the choice under the key given`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("rail") } returns "true"
            every { put(any(), any()) } returns null
        }

        // when
        val viewModel = NavigationViewModel(listOf(home, settings), storage, key = "rail")

        // then
        assert(viewModel.expanded.value)

        // when
        viewModel.collapse()

        // then
        assert(!viewModel.expanded.value)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["rail"] // read once, when the view model is made
            // not storage["rail"] = …, the inline set() extension Mokkery would call for real
            storage.put("rail", "false")
        }
    }

    @Test
    fun `should not store where the user is`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)

        // when
        viewModel.navigate(Place.Settings)

        // then
        assert(viewModel.destination.value == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should stay as expanded as it is when the user moves`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage, expanded = true)

        // when
        viewModel.navigate(Place.Settings)

        // then
        assert(viewModel.expanded.value)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should emit whether it is expanded at once and whenever it changes`() = runTest(
        // what collects is told at once, in the middle of the call changing it
        @OptIn(ExperimentalCoroutinesApi::class)
        UnconfinedTestDispatcher()
    ) {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage)
        val told = mutableListOf<Boolean>()

        // when
        viewModel.expanded.onEach { told += it }.launchIn(backgroundScope)

        // then
        assert(told == listOf(false))

        // when
        viewModel.toggleExpanded()
        viewModel.expand() // no change

        // then
        assert(told == listOf(false, true))
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            storage.put("navigation-expanded", "true") // stored once, not again when nothing changes
        }
    }

    @Test
    fun `should emit the destination at once and whenever the user moves`() = runTest(
        // what collects is told a destination at once, in the middle of the call changing it
        @OptIn(ExperimentalCoroutinesApi::class)
        UnconfinedTestDispatcher()
    ) {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel(listOf(home, settings), storage, destination = Place.Home)
        val told = mutableListOf<Place>()

        // when
        viewModel.destination.onEach { told += it }.launchIn(backgroundScope)

        // then
        assert(told == listOf<Place>(Place.Home))

        // when
        viewModel.navigate(Place.Settings)
        viewModel.navigate(Place.Settings) // no move

        // then
        assert(told == listOf(Place.Home, Place.Settings))
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}
