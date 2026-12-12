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

package com.xemantic.ui.navigation

import com.xemantic.kotlin.test.assert
import kotlin.test.Test

class AriaCurrentTest {

    @Test
    fun `should tell the page when the user is at the destination`() {
        // when
        val state = ariaCurrent(href = "/settings/", current = "/settings/")

        // then
        assert(state == "page")
    }

    @Test
    fun `should tell true when the user is below the destination`() {
        // then
        assert(ariaCurrent(href = "/settings/", current = "/settings/profile") == "true")
        assert(ariaCurrent(href = "/settings", current = "/settings/profile") == "true")
        assert(ariaCurrent(href = "#settings", current = "#settings/profile") == "true")
    }

    @Test
    fun `should tell nothing when the user is somewhere else`() {
        // then
        assert(ariaCurrent(href = "/settings/", current = "/about/") == null)
        assert(ariaCurrent(href = "/settings/", current = "/") == null)
        assert(ariaCurrent(href = "/settings/", current = null) == null)
    }

    @Test
    fun `should not take a destination for the one its name starts with`() {
        // when
        val state = ariaCurrent(href = "/settings", current = "/settings-old")

        // then
        assert(state == null)
    }

    @Test
    fun `should not take the root for a destination everything is below`() {
        // then
        assert(ariaCurrent(href = "/", current = "/settings/") == null)
        assert(ariaCurrent(href = "/", current = "/") == "page")
    }

    @Test
    fun `should tell the page whatever the query and the fragment the user is there with`() {
        // then
        assert(ariaCurrent(href = "/settings/", current = "/settings/?tab=keys#ssh") == "page")
        assert(ariaCurrent(href = "/", current = "/#top") == "page")
        assert(ariaCurrent(href = "/settings/", current = "/settings/profile?tab=keys") == "true")
    }

    @Test
    fun `should tell apart the destinations differing only by the query or the fragment`() {
        // then
        assert(ariaCurrent(href = "#settings", current = "#about") == null)
        assert(ariaCurrent(href = "/?tab=keys", current = "/?tab=tokens") == null)
        assert(ariaCurrent(href = "/?tab=keys", current = "/?tab=keys") == "page")
    }

}
