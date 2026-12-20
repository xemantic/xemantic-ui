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

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation3.scene.Scene
import com.xemantic.ui.navigation.NavigationViewModel

/**
 * How Navigation 3 replaces the screen of a destination with the one of the next, the transitions of Material 3,
 * instead of its own ones: none at all on the desktop, and the push of iOS there, also between the sections of the demo.
 * Which one it is, is told by what the two destinations are to each other, see [NavigationViewModel.transition],
 * whether the user went there, or back there:
 *
 * - at the top level the screen left fades out fast, while the next one fades in slower, neither of them moving,
 * - forward the next screen comes in from the end, by a short distance, while the one left gives way to the start, both fading,
 * - backward the other way round.
 *
 * The timing is the one of the motion scheme of the theme: its effects for the opacity, its spatial one for the movement.
 */
@Composable
fun rememberScreenTransition(
    navigation: NavigationViewModel<Destination>
): AnimatedContentTransitionScope<Scene<Destination>>.() -> ContentTransform {
    // a transition is asked for outside of the composition, so the theme is read here
    val motion = MaterialTheme.motionScheme
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    return remember(navigation, motion, density, direction) {
        // toward the end, which is the left where the language is written from the right
        val distance = with(density) { SlideDistance.roundToPx() } * (if (direction == LayoutDirection.Rtl) -1 else 1)
        // the next screen comes in from the given side, and the one left gives way to the other one
        fun slide(from: Int) = (slideInHorizontally(motion.defaultSpatialSpec()) { from } + fadeIn(motion.defaultEffectsSpec()))
            .togetherWith(slideOutHorizontally(motion.defaultSpatialSpec()) { -from } + fadeOut(motion.fastEffectsSpec()))
        val transition: AnimatedContentTransitionScope<Scene<Destination>>.() -> ContentTransform = {
            when (navigation.transition(from = initialState.destination, to = targetState.destination)) {
                TOP_LEVEL -> fadeIn(motion.slowEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())
                FORWARD -> slide(from = distance)
                BACKWARD -> slide(from = -distance)
            }
        }
        transition
    }
}

/**
 * What an entry of Navigation 3 keeps its destination under, in its metadata, for a transition to ask for:
 * the key of an entry is not to be asked of it.
 */
const val DestinationKey = "destination"

// the screen of a scene is the one of its last entry
private val Scene<Destination>.destination: Destination
    get() = entries.last().metadata[DestinationKey] as Destination

/** How far a screen moves when the user goes forward, or backward, as Material 3 has it. */
private val SlideDistance = 30.dp
