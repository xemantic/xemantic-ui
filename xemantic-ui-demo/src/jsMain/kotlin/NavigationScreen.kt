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

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.kotlin.js.dom.html.article
import com.xemantic.kotlin.js.dom.html.code
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.p
import org.w3c.dom.HTMLElement

internal val navigationScreen: NodeBuilder<HTMLElement>.() -> Unit = {
    p {
        +"The navigation of this demo is added by a single call of "
        code { +"navigation(destinations)" }
        +". Change the width of the window to see both of its forms:"
    }
    article("border") {
        h6 { +"Medium and large windows" }
        p { +"A navigation rail on the left, the active destination marked on it." }
    }
    article("border") {
        h6 { +"Small windows, up to 600 pixels wide" }
        p {
            +"A top app bar with a menu button, opening a navigation drawer. "
            +"The drawer closes when a destination is chosen, with the button taking the place of the menu button, "
            +"with a click next to it, or with the Escape key."
        }
    }
    p {
        +"The screens of this demo share a single document. A "
        code { +"Router" }
        +" follows the links of the navigation, and the back and forward buttons of the browser, "
        +"without reloading it, and tells the new location, which is where the active destination is moved to, by setting "
        code { +"navigation.current" }
        +". Each location can still be loaded directly: try reloading this page."
    }
}
