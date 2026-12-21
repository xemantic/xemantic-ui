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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.xemantic.ui.navigation.NavigationViewModel

/**
 * The destinations the user went through, the last of them being where they are:
 * what the history of the browser is to the web demo, kept here for Navigation 3 to display, and to go back through.
 * It is kept for as long as the demo is shown, also while its navigation is made anew, see [BackStackEffect].
 *
 * @param start where the user is at first.
 */
@Composable
fun <D : Any> rememberBackStack(
    start: D
): SnapshotStateList<D> = remember { mutableStateListOf(start) }

/**
 * Has the [backStack] follow the [navigation]: each destination the user moves to is added on top,
 * unless the user moves up to the one they came down from, which is taken off instead, as when going back.
 * A navigation taking the place of another one, where that one was, adds nothing.
 */
@Composable
fun <D : Any> BackStackEffect(
    backStack: SnapshotStateList<D>,
    navigation: NavigationViewModel<D>
) {
    LaunchedEffect(navigation, backStack) {
        navigation.destination.collect { destination ->
            when {
                // the destination gone back to is on top already
                backStack.last() == destination -> {}
                // going up to where the user came down from, as the back arrow does, is going back there:
                // not one more destination to go back through
                backStack.size > 1
                        && backStack[backStack.lastIndex - 1] == destination
                        && navigation.parent(backStack.last()) == destination -> backStack.removeAt(backStack.lastIndex)
                else -> backStack += destination
            }
        }
    }
}

/**
 * Goes back to the destination before the current one, and moves the [navigation] there,
 * unless the user is at the first one, where there is nowhere to go back to.
 */
fun <D : Any> SnapshotStateList<D>.back(
    navigation: NavigationViewModel<D>
) {
    if (size > 1) {
        removeAt(lastIndex)
        navigation.navigate(last())
    }
}
