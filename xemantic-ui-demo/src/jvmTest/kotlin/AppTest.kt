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

package com.xemantic.ui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppTest {

    /** The title of a screen reads the same as its destination, which is the one to click. */
    private fun ComposeUiTest.destination(label: String) = onNode(hasText(label) and hasClickAction())

    @Test
    fun `should start at the time screen`() = runComposeUiTest {
        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App() }
        }

        // then
        destination("Time").assertIsSelected()
        onNodeWithText("3 hours ago").assertIsDisplayed()
    }

    @Test
    fun `should move to the screen of the destination chosen`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App() }
        }

        // when
        destination("Build").performClick()

        // then
        destination("Build").assertIsSelected()
        onNodeWithText("3 hours ago").assertDoesNotExist()
    }

    @Test
    fun `should move to the screen chosen in the drawer of a narrow window`() = runComposeUiTest {
        // given
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App() }
        }

        // when
        onNodeWithContentDescription("Menu").performClick()
        destination("Navigation").performClick()

        // then
        onNodeWithText("Medium and large windows").assertIsDisplayed()
    }

}
