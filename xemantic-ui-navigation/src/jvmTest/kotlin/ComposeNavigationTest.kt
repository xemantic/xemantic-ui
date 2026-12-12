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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xemantic.kotlin.test.assert
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ComposeNavigationTest {

    private val destinations = listOf(
        Destination("Home", "/", "home"),
        Destination("Settings", "/settings/", "settings")
    )

    private var chosen: Destination? = null

    private var current: String? by mutableStateOf("/settings/profile")

    @Composable
    private fun NavigationOf(width: Dp) {
        Box(Modifier.requiredSize(width = width, height = 600.dp)) {
            Navigation(
                destinations = destinations,
                current = current,
                onDestination = { chosen = it },
                icon = { Text("icon of ${it.icon}") },
                brand = { Text("xemantic-ui") }
            ) {
                Text("The content")
            }
        }
    }

    @Test
    fun `should show the destinations on a rail next to the content of a wide window`() = runComposeUiTest {
        // when
        setContent { NavigationOf(width = 900.dp) }

        // then
        onNodeWithText("Home").assertIsDisplayed()
        onNodeWithText("Settings").assertIsDisplayed()
        onNodeWithText("icon of settings", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("The content").assertIsDisplayed()
        onNodeWithContentDescription("Menu").assertDoesNotExist()
    }

    @Test
    fun `should mark the destination the user is at or below as the active one`() = runComposeUiTest {
        // when
        setContent { NavigationOf(width = 900.dp) }

        // then
        onNodeWithText("Settings").assertIsSelected()
        onNodeWithText("Home").assertIsNotSelected()
    }

    @Test
    fun `should move the active mark when the user moves`() = runComposeUiTest {
        // given
        setContent { NavigationOf(width = 900.dp) }

        // when
        current = "/"

        // then
        onNodeWithText("Home").assertIsSelected()
        onNodeWithText("Settings").assertIsNotSelected()
    }

    @Test
    fun `should tell the destination chosen on the rail`() = runComposeUiTest {
        // given
        setContent { NavigationOf(width = 900.dp) }

        // when
        onNodeWithText("Home").performClick()

        // then
        assert(chosen === destinations[0])
    }

    @Test
    fun `should show a menu button and the brand instead of the rail in a narrow window`() = runComposeUiTest {
        // when
        setContent { NavigationOf(width = 400.dp) }

        // then
        onNodeWithContentDescription("Menu").assertIsDisplayed()
        // the brand is next to the menu button, and on top of the drawer still closed
        onAllNodesWithText("xemantic-ui").assertCountEquals(2).onFirst().assertIsDisplayed()
        onNodeWithText("The content").assertIsDisplayed()
        onNodeWithText("Home").assertIsNotDisplayed()
    }

    @Test
    fun `should open the drawer of destinations with the menu button`() = runComposeUiTest {
        // given
        setContent { NavigationOf(width = 400.dp) }

        // when
        onNodeWithContentDescription("Menu").performClick()

        // then
        onNodeWithText("Home").assertIsDisplayed()
        onNodeWithText("Settings").assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun `should close the drawer and tell the destination chosen in it`() = runComposeUiTest {
        // given
        setContent { NavigationOf(width = 400.dp) }
        onNodeWithContentDescription("Menu").performClick()

        // when
        onNodeWithText("Home").performClick()

        // then
        assert(chosen === destinations[0])
        onNodeWithText("Home").assertIsNotDisplayed()
    }

}
