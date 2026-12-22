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

import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.plus
import com.xemantic.kotlin.test.assert
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.test.AfterTest
import kotlin.test.Test

/**
 * What [screens] adds to the [NavigationViewModel], whose logic is the matter of `NavigationViewModelTest`:
 * a destination becoming the screen in the document, and the scope of that screen.
 */
class ScreensTest {

    // what a coroutine of a screen failed with, instead of failing the page of the tests
    private val failures = mutableListOf<Throwable>()

    // what collects is told a destination in the middle of the call changing it, so a test sees the document change at once
    private val scope = CoroutineScope(
        Dispatchers.Unconfined + CoroutineExceptionHandler { _, failure -> failures += failure }
    )

    // of a page, where a destination is told only after the code running now returns
    private val dispatchingScope = MainScope()

    private val root = document.createElement("main").also {
        document.body!!.appendChild(it)
    }

    @AfterTest
    fun cleanUp() {
        scope.cancel()
        dispatchingScope.cancel()
        root.remove()
    }

    @Test
    fun `should show the screen of the destination the view model is at`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)

        // when
        root + {
            screens(viewModel, scope) { destination, _ ->
                p { +"at $destination" }
            }
        }

        // then
        assert(root.innerHTML == "<p>at Settings</p>")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the screen at once also in a scope dispatching later`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)

        // when
        root + {
            screens(viewModel, dispatchingScope) { destination, _ ->
                p { +"at $destination" }
            }
        }

        // then
        assert(root.innerHTML == "<p>at Settings</p>")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should replace the screen when the user moves`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        root + {
            screens(viewModel, scope) { destination, _ ->
                p { +"at $destination" }
            }
        }

        // when
        viewModel.navigate(Place.Home)

        // then
        assert(root.innerHTML == "<p>at Home</p>")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should leave alone what is next to the element the screens are added to`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        val parent = document.createElement("div").also { document.body!!.appendChild(it) }
        parent.appendChild(document.createElement("nav"))
        parent.appendChild(root)
        root + {
            screens(viewModel, scope) { destination, _ ->
                p { +"at $destination" }
            }
        }

        // when
        viewModel.navigate(Place.Home)

        // then
        assert(parent.innerHTML == "<nav></nav><main><p>at Home</p></main>")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
        parent.remove()
    }

    @Test
    fun `should cancel the scope of the screen replaced and give the next screen an active one`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        val screenScopes = mutableMapOf<Place, CoroutineScope>()
        root + {
            screens(viewModel, scope) { destination, screenScope ->
                screenScopes[destination] = screenScope
            }
        }

        // when
        viewModel.navigate(Place.Home)

        // then
        assert(!screenScopes[Place.Settings]!!.isActive)
        assert(screenScopes[Place.Home]!!.isActive)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should keep the scope of a screen for what the user starts there later`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        lateinit var screenScope: CoroutineScope
        root + {
            // a screen launching nothing while it is added
            screens(viewModel, scope) { _, scope -> screenScope = scope }
        }
        var launched = false

        // when
        screenScope.launch { launched = true } // like a click would

        // then
        assert(launched)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should go on showing the screens when a coroutine of a screen fails`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        root + {
            screens(viewModel, scope) { destination, screenScope ->
                p { +"at $destination" }
                if (destination == Place.Settings) {
                    screenScope.launch { error("settings failed") }
                }
            }
        }

        // when
        viewModel.navigate(Place.Home)

        // then
        assert(failures.map { it.message } == listOf("settings failed"))
        assert(root.innerHTML == "<p>at Home</p>")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should cancel the scope of the screen and show no other once the scope is cancelled`() {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        lateinit var screenScope: CoroutineScope
        root + {
            screens(viewModel, scope) { destination, scope ->
                screenScope = scope
                p { +"at $destination" }
            }
        }

        // when
        scope.cancel()
        viewModel.navigate(Place.Home)

        // then
        assert(!screenScope.isActive)
        assert(root.innerHTML == "<p>at Settings</p>")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}
