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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.invoke
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Makes the element it is called in show the screen of the destination the [viewModel] is at:
 * its content is replaced by the screen of each destination the user moves to.
 * It is what `NavDisplay` is to an application made with Compose, usually called in the `main` element, next to the [navigation]:
 *
 * ```kotlin
 * document.body!! {
 *     navigation(viewModel, routes, scope)
 *     main("responsive") {
 *         screens(viewModel, scope) { destination, scope ->
 *             when (destination) {
 *                 Home -> home()
 *                 Settings -> settings(scope)
 *                 is Profile -> profile(destination.user, scope)
 *                 is NotFound -> p { +"There is nothing at ${destination.path}" }
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * A screen is given a scope of its own, lasting as long as the screen is shown: what it collects there is abandoned
 * when the user moves on. Moving to a destination equal to the one shown, like to another fragment of its location,
 * leaves the screen as it is.
 * A coroutine failing there fails neither the other ones of the screen, nor the screens to come.
 *
 * @param viewModel where the user is, see [router] for what moves it in an application of a single page.
 * @param scope the scope the view model is collected in: once it is cancelled, so is the scope of the screen shown,
 *   which stays in the document, and is not replaced anymore.
 * @param screen adds the screen of the destination to the element, emptied before,
 *   and is given the scope of this screen to collect in.
 */
public fun <D : Any> NodeBuilder<*>.screens(
    viewModel: NavigationViewModel<D>,
    scope: CoroutineScope,
    screen: NodeBuilder<*>.(destination: D, scope: CoroutineScope) -> Unit
) {
    // what the screen shown collects in: a child of the scope, cancelled when the screen is replaced
    var shown: CoroutineScope? = null
    // the screen of now is shown before returning, whatever the dispatcher of the scope:
    // collectLatest would cancel the screen left as well, but shows the first one only once the scope dispatches

    viewModel.destination.onEach { destination ->
        shown?.cancel()
        // a supervisor, lasting also when the screen collects nothing yet, for what the user starts there later, like with a click
        val screenScope = CoroutineScope(
            scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job])
        )
        shown = screenScope
        node { screen(destination, screenScope) }
    }.launchIn(scope)
}
