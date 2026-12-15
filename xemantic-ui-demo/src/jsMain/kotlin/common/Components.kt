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
import com.xemantic.kotlin.js.dom.aria.aria
import com.xemantic.kotlin.js.dom.aria.label
import com.xemantic.kotlin.js.dom.html.a
import com.xemantic.kotlin.js.dom.html.article
import com.xemantic.kotlin.js.dom.html.h6
import com.xemantic.kotlin.js.dom.html.p
import com.xemantic.kotlin.js.dom.html.span

/**
 * Adds a chip of BeerCSS telling a fact: its [name] and its [value], or the name alone.
 */
fun NodeBuilder<*>.chip(
    name: String,
    value: String? = null
) {
    span("chip") {
        aria.label = name
        +(if (value == null) name else "$name: $value")
    }
}

/**
 * A card leading to a screen of the demo: its title is the link, which the router follows.
 */
fun NodeBuilder<*>.linkCard(
    title: String,
    path: String,
    description: String
) {
    article("border") {
        h6 { a(href = path) { +title } }
        p { +description }
    }
}
