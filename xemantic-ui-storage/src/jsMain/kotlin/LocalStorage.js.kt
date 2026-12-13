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
package com.xemantic.ui.storage

import kotlinx.browser.localStorage
import org.w3c.dom.Storage

/**
 * The [local storage](https://developer.mozilla.org/en-US/docs/Web/API/Window/localStorage) of the browser,
 * kept for the origin of the page, and shared by all the tabs showing it: a key is an item of it, as it is.
 *
 * A browser keeps about 5 MB for an origin, and putting more fails with a `QuotaExceededError`.
 *
 * @param storage the storage of the browser to keep the values in, `sessionStorage` being the other one.
 */
public fun browserLocalStorage(
    storage: Storage = localStorage
): LocalStorage = BrowserLocalStorage(storage)

private class BrowserLocalStorage(
    private val storage: Storage
) : PlatformLocalStorage() {

    override fun names(): List<String> = (0 until storage.length).mapNotNull { storage.key(it) }

    override fun read(key: String): String? = storage.getItem(key)

    override fun write(key: String, value: String) {
        storage.setItem(key, value)
    }

    override fun delete(key: String) {
        storage.removeItem(key)
    }

}
