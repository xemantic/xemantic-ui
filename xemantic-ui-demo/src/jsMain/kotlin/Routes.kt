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

/**
 * xemantic-ui-navigation: where the places of the demo are on the web, like `/features/time`.
 * The one thing of the navigation the Compose demo has no use for.
 */
object Routes : com.xemantic.ui.navigation.Routes<Destination> {

    override fun location(destination: Destination): String = when (destination) {
        Destination.Home -> "/"
        Destination.Features -> "/features"
        is Destination.Feature -> "/features/${destination.name.lowercase()}"
        Destination.Settings -> "/settings"
        is Destination.NotFound -> destination.path
    }

    /**
     * What is at the [location], whatever its query and fragment, which no screen of the demo depends on.
     */
    override fun destination(location: String): Destination {
        return when (val path = location.substringBefore('#').substringBefore('?')) {
            "/" -> Destination.Home
            "/features" -> Destination.Features
            "/settings" -> Destination.Settings
            else -> Destination.Feature.entries.find {
                location(it) == path
            } ?: Destination.NotFound(path)
        }
    }

}
