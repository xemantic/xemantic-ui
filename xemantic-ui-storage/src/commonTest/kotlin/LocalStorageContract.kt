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
import com.xemantic.kotlin.test.have
import com.xemantic.kotlin.test.should
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * What a [LocalStorage] does, whatever the platform keeping it: tested for each of them.
 */
abstract class LocalStorageContract {

    /** The storage of the platform: each call gives another instance of the same storage. */
    abstract fun storage(): LocalStorage

    @BeforeTest
    @AfterTest
    fun forget() {
        storage().clear()
    }

    @Test
    fun `should be empty when nothing was put`() {
        // when
        val storage = storage()

        // then
        assert(storage.isEmpty())
        assert(storage["theme"] == null)
        assert("theme" !in storage)
        assert(storage.keys.isEmpty())
    }

    @Test
    fun `should keep what was put`() {
        // given
        val storage = storage()

        // when
        val previous = storage.put("theme", "DARK")

        // then
        assert(previous == null)
        assert(storage["theme"] == "DARK")
        assert("theme" in storage)
        assert(storage.size == 1)
    }

    @Test
    fun `should keep it for another instance of the same storage`() {
        // when
        storage()["theme"] = "DARK"

        // then
        assert(storage()["theme"] == "DARK")
    }

    @Test
    fun `should replace a value and tell the previous one`() {
        // given
        val storage = storage()
        storage["theme"] = "DARK"

        // when
        val previous = storage.put("theme", "LIGHT")

        // then
        assert(previous == "DARK")
        assert(storage["theme"] == "LIGHT")
        assert(storage.size == 1)
    }

    @Test
    fun `should remove a value and tell it`() {
        // given
        val storage = storage()
        storage["theme"] = "DARK"

        // when
        val removed = storage.remove("theme")

        // then
        assert(removed == "DARK")
        assert(storage["theme"] == null)
        assert(storage.isEmpty())
        assert(storage.remove("theme") == null)
    }

    @Test
    fun `should keep an empty text and a text of any characters`() {
        // given
        val storage = storage()
        val text = "zażółć gęślą jaźń\n{\"emoji\": \"🌗\"}"

        // when
        storage["empty"] = ""
        storage["text"] = text

        // then
        assert(storage["empty"] == "")
        assert("empty" in storage)
        assert(storage["text"] == text)
    }

    @Test
    fun `should be a map of all that is kept`() {
        // given
        val storage = storage()

        // when
        storage += mapOf("theme" to "DARK", "language" to "pl")

        // then
        storage should {
            have(keys == setOf("theme", "language"))
            have(values.sorted() == listOf("DARK", "pl"))
            have(toMap() == mapOf("theme" to "DARK", "language" to "pl"))
            have(this == mapOf("theme" to "DARK", "language" to "pl"))
        }
    }

    @Test
    fun `should write the value set on an entry`() {
        // given
        val storage = storage()
        storage["theme"] = "DARK"

        // when
        storage.entries.single().setValue("LIGHT")

        // then
        assert(storage()["theme"] == "LIGHT")
    }

    @Test
    fun `should remove what is removed while iterating`() {
        // given
        val storage = storage()
        storage += mapOf("theme" to "DARK", "language" to "pl", "zoom" to "2")

        // when
        storage.keys.removeAll { it != "language" }

        // then
        assert(storage().toMap() == mapOf("language" to "pl"))
    }

    @Test
    fun `should forget everything when cleared`() {
        // given
        val storage = storage()
        storage += mapOf("theme" to "DARK", "language" to "pl")

        // when
        storage.clear()

        // then
        assert(storage().isEmpty())
    }

}
