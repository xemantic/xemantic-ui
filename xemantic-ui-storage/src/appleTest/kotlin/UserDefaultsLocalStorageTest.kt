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
import platform.Foundation.NSUserDefaults
import kotlin.test.Test

class UserDefaultsLocalStorageTest : LocalStorageContract() {

    private val name = "com.xemantic.ui.storage.test"

    override fun storage() = localStorage(name)

    @Test
    fun `should keep a value as a user default of the domain of the name given`() {
        // when
        localStorage(name)["theme"] = "DARK"

        // then
        assert(NSUserDefaults.standardUserDefaults.persistentDomainForName(name)?.get("theme") == "DARK")
    }

    @Test
    fun `should leave the user defaults which are no text as they are`() {
        // given
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.setPersistentDomain(mapOf("launches" to 7), forName = name)
        val storage = localStorage(name)

        // when
        storage["theme"] = "DARK"
        storage.clear()

        // then
        assert(storage.isEmpty())
        assert(defaults.persistentDomainForName(name)?.get("launches") == 7L)
        defaults.removePersistentDomainForName(name)
    }

    @Test
    fun `should keep the storages of different names apart`() {
        // given
        val other = localStorage("$name.other")

        // when
        localStorage(name)["theme"] = "DARK"

        // then
        assert(other.isEmpty())
    }

}
