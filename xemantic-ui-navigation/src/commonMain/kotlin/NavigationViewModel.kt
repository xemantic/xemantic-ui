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

import com.xemantic.ui.storage.LocalStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The navigation of an application, whatever it is displayed with: what the user chooses from, where the user is,
 * and whether its rail is expanded.
 * It is shared by what shows the navigation, by what shows the place the user is at,
 * and by what moves the user, like a router. It knows nothing of any of them,
 * so an application can show it with a navigation of its own instead of the one of this module.
 *
 * @param D what a place of the application is to the application itself, like a sealed interface of its own:
 *   two instances of it are the same place when they are equal.
 * @param items what the user chooses from.
 * @param storage where the choice of the user, to have the rail expanded or not, is kept,
 *   to be how the application starts the next time. Where the user is, is not kept.
 * @param destination where the user is at first, the destination of the first of the [items] by default.
 * @param expanded whether the rail is expanded for a user who did not choose yet, see [NavigationViewModel.expanded].
 * @param key the key the choice is kept under, as `true` or `false`.
 * @param category the destination of the item a destination belongs to, like the settings for a profile nested below them,
 *   which keeps that item an active one there, and is where the user goes back to from there, see [NavigationViewModel.parent].
 *   Each destination is a category of its own by default.
 */
public class NavigationViewModel<D : Any>(
    public val items: List<NavigationItem<D>>,
    private val storage: LocalStorage,
    destination: D = items.first().destination,
    expanded: Boolean = false,
    private val key: String = "navigation-expanded",
    private val category: (destination: D) -> D = { it }
) {

    private val state = MutableStateFlow(destination)

    /**
     * Where the user is: the destination of now is its value,
     * and what collects it is given that one at once, and then each destination the user moves to.
     */
    public val destination: StateFlow<D> = state.asStateFlow()

    /**
     * Whether the [item] is an active one for a user at the [destination], now by default:
     * it leads there, or to the category of the [destination], like the settings for a profile nested below them.
     */
    public fun active(
        item: NavigationItem<D>,
        destination: D = state.value
    ): Boolean = item.destination == destination || item.destination == category(destination)

    /**
     * Moves the user to the [destination], which does not have to be the one of an item.
     */
    public fun navigate(destination: D) {
        state.value = destination
    }

    /**
     * The destination the [destination], the one of now by default, is below: its category, like the settings for a profile,
     * or `null` for a destination which is a category of its own, at the top level of the application.
     * It is where a back arrow leads to, shown only where there is one.
     */
    public fun parent(
        destination: D = state.value
    ): D? = category(destination).takeIf { it != destination }

    /**
     * Moves the user to the [parent] of where they are, which is what a back arrow does,
     * and nowhere from the top level.
     */
    public fun navigateUp() {
        parent()?.let { navigate(it) }
    }

    /**
     * How the screen of the destination the user moves [to] takes the place of the one they come [from],
     * according to what the two are to each other, whatever moved the user.
     */
    public fun transition(
        from: D,
        to: D
    ): NavigationTransition = when {
        parent(to) == from -> FORWARD
        parent(from) == to -> BACKWARD
        else -> TOP_LEVEL
    }

    // the choice according to the storage, or else what the application starts with
    private val expandedState = MutableStateFlow(storage[key]?.toBooleanStrictOrNull() ?: expanded)

    private fun choose(expanded: Boolean) {
        if (expanded == expandedState.value) return
        storage[key] = expanded.toString()
        expandedState.value = expanded
    }

    /**
     * Whether the rail of medium and large windows is expanded, showing the label of a destination next to its icon,
     * and the brand on top. It is the choice of the user, made with the menu button of the rail, so it is stored,
     * and has nothing to do with the drawer of small windows, which is open only until the user is done with it.
     */
    public val expanded: StateFlow<Boolean> = expandedState.asStateFlow()

    /**
     * Expands the rail.
     */
    public fun expand() {
        choose(true)
    }

    /**
     * Collapses the rail.
     */
    public fun collapse() {
        choose(false)
    }

    /**
     * Expands the collapsed rail, and collapses the expanded one, which is what its menu button does.
     */
    public fun toggleExpanded() {
        choose(!expandedState.value)
    }

}
