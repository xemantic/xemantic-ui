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

package com.xemantic.ui.time

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.time.Instant

class ComposeTimeTest {

    private val instant = Instant.parse("2026-11-30T10:00:00.123Z")

    @Test
    fun `should tell the instant as the text given`() = runComposeUiTest {
        // when
        setContent {
            Time(instant, text = "Today 11:00")
        }

        // then
        onNodeWithTag("x-ui-time").assertTextEquals("Today 11:00").assertIsDisplayed()
    }

    @Test
    fun `should tell the instant by its day and time when no text is given`() = runComposeUiTest {
        // when
        setContent {
            Time(instant)
        }

        // then
        onNodeWithTag("x-ui-time").assertTextEquals(instant.toLocalDay()).assertIsDisplayed()
    }

}
