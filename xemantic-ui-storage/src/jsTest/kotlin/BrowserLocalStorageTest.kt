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

import com.xemantic.kotlin.test.assert
import kotlinx.browser.localStorage
import kotlinx.browser.sessionStorage
import kotlin.test.Test

class BrowserLocalStorageTest : LocalStorageContract() {

    override fun storage() = browserLocalStorage()

    @Test
    fun `should keep a value as the very item of the local storage of the browser`() {
        // when
        browserLocalStorage()["theme"] = "DARK"

        // then
        assert(localStorage.getItem("theme") == "DARK")
    }

    @Test
    fun `should read an item put by anything else in the browser`() {
        // when
        localStorage.setItem("theme", "DARK")

        // then
        assert(browserLocalStorage()["theme"] == "DARK")
        assert(browserLocalStorage().keys == setOf("theme"))
    }

    @Test
    fun `should keep the values in the storage given`() {
        // given
        val storage = browserLocalStorage(sessionStorage)

        // when
        storage["theme"] = "DARK"

        // then
        assert(sessionStorage.getItem("theme") == "DARK")
        assert(localStorage.getItem("theme") == null)
        storage.clear()
    }

}
