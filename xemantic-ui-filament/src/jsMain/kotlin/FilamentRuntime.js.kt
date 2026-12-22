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

package com.xemantic.ui.filament

import io.github.erkko68.filament.Filament
import kotlinx.browser.document
import kotlinx.coroutines.await
import org.w3c.dom.HTMLScriptElement
import kotlin.js.Promise

/**
 * Loads the WebAssembly of Filament, some 3 MB, once for the whole page: the first [filamentView] added does it itself.
 *
 * An application calls it to have it loaded before the first view is added, or from another place:
 * once it is called, the views wait for what it loads.
 *
 * @param script where the `filament-kmp.js` is, with the `filament-kmp.wasm` next to it.
 *   By default where the `com.xemantic.ui` gradle plugin puts both, next to the script of the application.
 */
public suspend fun loadFilamentRuntime(
    script: String = "${publicPath()}xemantic-ui-filament/filament-kmp.js"
) {
    val current = loading ?: load(script).also { loading = it }
    try {
        current.await()
    } catch (e: Throwable) {
        // the next view tries again: the network may be back by then
        if (loading === current) loading = null
        throw e
    }
}

/** What is being loaded, or was. */
private var loading: Promise<Unit>? = null

private fun load(script: String): Promise<Unit> = Promise { resolve, reject ->
    val instantiate = {
        // a page without WebAssembly rejects the promise the module is instantiated with, which initJs does not tell
        try {
            Filament.initJs { resolve(Unit) }
        } catch (e: Throwable) {
            reject(e)
        }
    }
    // a page may bring the script itself, as the tests do
    if (isScriptLoaded()) {
        instantiate()
    } else {
        val element = document.createElement("script") as HTMLScriptElement
        element.src = script
        element.onload = { instantiate() }
        element.onerror = { _, _, _, _, _ ->
            element.remove()
            reject(
                IllegalStateException(
                    "No WebAssembly of Filament at $script: is the com.xemantic.ui gradle plugin applied to the application?"
                )
            )
        }
        document.head!!.appendChild(element)
    }
}

private fun isScriptLoaded(): Boolean = js("typeof globalThis.createFilamentModule === 'function'")

/** Where webpack has what it bundled, whatever the address of the page is, or next to the page with no webpack. */
private fun publicPath(): String = js("typeof __webpack_public_path__ === 'string' ? __webpack_public_path__ : ''")
