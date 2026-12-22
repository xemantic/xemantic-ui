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

package com.xemantic.ui.tree

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Whether a part of the user interface, too long to be always shown, like what is under a node of a tree, is shown in full.
 *
 * It is the view model of a node which can be opened: the view shows what [expanded] tells,
 * and asks to [toggle] it, so an application can also open a node itself, or all of them at once.
 *
 * @param expanded whether it is shown in full from the start.
 */
public class Expandable(expanded: Boolean = false) {

    /** Whether it is shown in full, a flow to collect. */
    public val expanded: StateFlow<Boolean>
        field = MutableStateFlow(expanded)

    /** Shows it in full, if it is not. */
    public fun expand() {
        expanded.value = true
    }

    /** Shows it no more, if it is shown. */
    public fun collapse() {
        expanded.value = false
    }

    /** Does what a click on the label of a node does: shows it in full, or no more. */
    public fun toggle() {
        expanded.update { !it }
    }

}
