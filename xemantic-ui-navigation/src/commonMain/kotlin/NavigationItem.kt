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
 * An item of the navigation, leading to a place of the application.
 * It is what the user chooses from, whatever shows it: a rail, a drawer, or a navigation of the application's own,
 * which is given the items next to the [NavigationViewModel], knowing nothing of them.
 *
 * @param D what a place of the application is to the application itself, like a sealed interface of its own:
 *   two instances of it are the same place when they are equal.
 * @param destination where the item leads to.
 * @param label what the item is called (displayed in the menu, typically taken from translated strings).
 * @param icon the name of its [Material Symbols](https://fonts.google.com/icons) icon, like `settings`.
 */
public class NavigationItem<D : Any>(
    public val destination: D,
    public val label: String,
    public val icon: String
)
