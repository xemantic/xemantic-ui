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
 * Where the destinations of an application are on the web: only there a place has an address,
 * to link to, to load the application at, and to keep in the history of the browser.
 *
 * ```kotlin
 * object AppRoutes : Routes<Destination> {
 *
 *     override fun location(destination: Destination) = when (destination) {
 *         Home -> "/"
 *         Settings -> "/settings/"
 *         is Profile -> "/settings/${destination.user}"
 *         is NotFound -> destination.path
 *     }
 *
 *     override fun destination(location: String): Destination {
 *         val path = location.substringBefore('#').substringBefore('?')
 *         return when {
 *             path == "/" -> Home
 *             path == "/settings/" -> Settings
 *             path.startsWith("/settings/") -> Profile(path.removePrefix("/settings/"))
 *             else -> NotFound(path)
 *         }
 *     }
 *
 * }
 * ```
 *
 * @param D what a place of the application is to the application itself.
 */
public interface Routes<D : Any> {

    /**
     * Where the [destination] is: the path, and the query and the fragment if any, like `/settings/alice`.
     */
    public fun location(destination: D): String

    /**
     * What is at the [location], the path, the query and the fragment of a URL, like `/settings/alice?tab=keys#ssh`.
     * There is something at each location, also at the one of no place of the application:
     * what the application shows there, like a destination of its own telling that nothing was found.
     */
    public fun destination(location: String): D

}
