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

package com.xemantic.ui.demo.common

import com.xemantic.kotlin.js.dom.NodeBuilder
import com.xemantic.markanywhere.js.appendSemanticEvents
import com.xemantic.markanywhere.parse.parse
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.w3c.dom.Element

/**
 * Renders the [markdown] into the element being built.
 */
fun NodeBuilder<out Element>.markdown(markdown: String) {
    // the parser is a flow, made for a text still coming: with the whole of it at hand it never suspends,
    // so the Markdown is rendered before returning, and there is nothing left for a scope to cancel
    @OptIn(DelicateCoroutinesApi::class)
    GlobalScope.launch(start = CoroutineStart.UNDISPATCHED) {
        node.appendSemanticEvents(flowOf(markdown).parse())
    }
}
