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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.intellij.lang.annotations.Language
import org.w3c.dom.Element
import kotlin.time.Duration.Companion.milliseconds

/**
 * Renders the [markdown] into the element being built.
 */
fun NodeBuilder<out Element>.markdown(
    @Language("markdown") markdown: String
) {
    // the parser is a flow, made for a text still coming: with the whole of it at hand it never suspends,
    // so the Markdown is rendered before returning, and there is nothing left for a scope to cancel
    @OptIn(DelicateCoroutinesApi::class)
    GlobalScope.launch(start = CoroutineStart.UNDISPATCHED) {
        node.appendSemanticEvents(flowOf(markdown).parse())
    }
}

/**
 * Renders the [markdown] into the element being built piece by piece, for a text long enough to keep the browser busy:
 * what a piece stands for is on the page before the next one is parsed, and the browser renders, and handles input, in between.
 *
 * @param scope what the pieces are parsed in: once it is cancelled, as when the screen is replaced, the rest is not rendered anymore.
 * @param markdown the text in Markdown.
 * @param chunkSize how many characters a piece is of, the last one being whatever is left.
 */
fun NodeBuilder<out Element>.markdown(
    scope: CoroutineScope,
    @Language("markdown") markdown: String,
    chunkSize: Int = 4096
) {
    // the parser is made for a text still coming, so a piece may be cut anywhere, even within a word
    val chunks = flow {
        markdown.chunked(chunkSize).forEachIndexed { index, chunk ->
            // not yield(): on the immediate dispatcher of a page scope it does not let the browser in, only a real suspension does
            if (index > 0) delay(1.milliseconds)
            emit(chunk)
        }
    }
    scope.launch {
        node.appendSemanticEvents(chunks.parse())
    }
}
