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
 * The locations the user went through, the last of them being where they are:
 * what the history of the browser is to the web demo, kept here for Navigation 3 to display, and to go back through.
 * It follows the [navigation]: each location the user moves to is added on top.
 */
@Composable
fun rememberBackStack(
    navigation: NavigationViewModel
): SnapshotStateList<String> {
    val backStack = remember(navigation) { mutableStateListOf(navigation.location.value) }
    LaunchedEffect(navigation, backStack) {
        navigation.location.collect { location ->
            // the location gone back to is on top already
            if (backStack.last() != location) backStack += location
        }
    }
    return backStack
}

/**
 * Goes back to the location before the current one, and moves the [navigation] there,
 * unless the user is at the first location, where there is nowhere to go back to.
 */
fun SnapshotStateList<String>.back(
    navigation: NavigationViewModel
) {
    if (size > 1) {
        removeAt(lastIndex)
        navigation.navigate(last())
    }
}
