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
 * The places of an application made up for the tests: what an application defines for itself.
 */
internal sealed interface Place {

    data object Home : Place

    data object Settings : Place

    /** Below the settings. */
    data class Profile(val user: String) : Place

    /** Where no item of the navigation leads to. */
    data object About : Place

    /** What the application shows where it has no place. */
    data class NotFound(val path: String) : Place

}
