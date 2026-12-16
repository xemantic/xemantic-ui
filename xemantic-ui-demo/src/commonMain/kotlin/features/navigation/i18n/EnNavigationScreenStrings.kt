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

package com.xemantic.ui.demo.features.navigation.i18n

import com.xemantic.ui.demo.features.navigation.NavigationScreenStrings

val enNavigationScreenStrings = NavigationScreenStrings(
    `On the web` = """
        The navigation of this demo is added by a single call of `navigation(viewModel, scope)`.
        Change the width of the window to see both of its forms:
        
        ###### Medium and large windows
        
        A navigation rail on the left, the active destination marked on it.
        Its menu button expands it, showing the label of a destination next to its icon.
        
        ###### Small windows, up to 600 pixels wide
        
        A top app bar with a menu button, opening a navigation drawer.
        The drawer closes when a destination is chosen,
        with the button taking the place of the menu button,
        with a click next to it, or with the Escape key.
        
        ###### A single document
        
        The screens of this demo share a single document.
        The router made by `viewModel.router(routes, scope)` follows the links of the navigation,
        and the back and forward buttons of the browser, without reloading it,
        and moves the `viewModel.destination` to what the routes find there, which the active item follows.
        Each location can still be loaded directly: try reloading this page.
    """.trimIndent()
)
