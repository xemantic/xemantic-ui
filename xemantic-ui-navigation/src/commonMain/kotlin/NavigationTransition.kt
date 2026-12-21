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

/**
 * How the screen of a destination takes the place of the one before, as Material 3 has it:
 * told by what the two destinations are to each other, see [NavigationViewModel.transition],
 * and displayed by the application, with what it shows its screens with.
 */
public enum class NavigationTransition {

    /**
     * Between destinations which are not below one another, like the ones of two items:
     * the screen left fades out, and the next one fades in, neither of them moving.
     */
    TOP_LEVEL,

    /**
     * To a destination below the one left, like from the settings to a profile:
     * the next screen comes in from the end, where the one left gives way to the start.
     */
    FORWARD,

    /**
     * Back to the destination the one left is below: the other way round than [FORWARD].
     */
    BACKWARD

}
