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

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.xemantic.kotlin.test.assert
import kotlin.test.Test

/**
 * What an action of the rail is made of in the collapsed rail, and in the expanded one, and how it gets from one to the other.
 */
class ComposeNavigationRailActionTest {

    @Test
    fun `should show only the icon in a collapsed rail`() = runComposeUiTest {
        // when
        setContent {
            NavigationRailAction(expanded = false, onClick = {}, icon = { Text("icon") }) { Text("Sign out") }
        }

        // then
        onNodeWithTag("x-ui-navigation-rail-action")
            .assertTextEquals("icon")
            .assertIsDisplayed()
    }

    @Test
    fun `should be as wide as high in a collapsed rail for what marks it as hovered to be round`() = runComposeUiTest {
        // when
        setContent {
            NavigationRailAction(expanded = false, onClick = {}, icon = { Text("icon", Modifier.size(24.dp)) }) {
                Text("Sign out")
            }
        }

        // then
        val bounds = onNodeWithTag("x-ui-navigation-rail-action").getUnclippedBoundsInRoot()
        assert(bounds.width == bounds.height)
    }

    @Test
    fun `should show the label next to the icon in an expanded rail`() = runComposeUiTest {
        // when
        setContent {
            NavigationRailAction(expanded = true, onClick = {}, icon = { Text("icon") }) { Text("Sign out") }
        }

        // then
        onNodeWithTag("x-ui-navigation-rail-action")
            .assertTextEquals("icon", "Sign out")
            .assertIsDisplayed()
    }

    @Test
    fun `should keep its icon where it is when the rail expands`() = runComposeUiTest {
        // given
        var expanded by mutableStateOf(false)
        setContent {
            NavigationRailAction(
                expanded = expanded,
                onClick = {},
                icon = { Text("icon", Modifier.size(24.dp).testTag("icon")) }
            ) {
                Text("Sign out")
            }
        }
        @Suppress("DestructuringDeclaration")
        val collapsed = onNodeWithTag("icon", useUnmergedTree = true).getUnclippedBoundsInRoot()

        // when
        expanded = true
        waitForIdle()

        // then
        @Suppress("DestructuringDeclaration")
        val icon = onNodeWithTag("icon", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assert(icon.left == collapsed.left)
        assert(icon.top == collapsed.top)
        // above the icons of the items of a Material 3 rail, 36 dp from its edge
        assert(icon.left == 36.dp)
    }

    @Test
    fun `should slide the label out from under its icon while the rail expands`() = runComposeUiTest {
        // given
        var expanded by mutableStateOf(false)
        setContent {
            NavigationRailAction(
                expanded = expanded,
                onClick = {},
                icon = { Text("icon", Modifier.size(24.dp)) }
            ) {
                Text("Sign out", Modifier.testTag("label"))
            }
        }
        fun label() = onNodeWithTag("label", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        fun action() = onNodeWithTag("x-ui-navigation-rail-action").getUnclippedBoundsInRoot().width
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        expanded = true
        mainClock.advanceTimeBy(64)

        // then
        val coming = label()
        val growing = action()
        assert(coming > 0.dp)
        // on its way to where the label of a destination of a Material 3 rail is, 8 dp after the icon
        assert(coming < 68.dp)
        // no longer the circle around the icon
        assert(growing > 40.dp)

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        assert(label() == 68.dp)
        // the action grows with the label coming
        assert(action() > growing)
    }

    @Test
    fun `should take the label away once the rail is collapsed`() = runComposeUiTest {
        // given
        var expanded by mutableStateOf(true)
        setContent {
            NavigationRailAction(expanded = expanded, onClick = {}, icon = { Text("icon") }) { Text("Sign out") }
        }

        // when
        expanded = false
        waitForIdle()

        // then
        onNodeWithTag("x-ui-navigation-rail-action").assertTextEquals("icon")
    }

    @Test
    fun `should call what the action does when it is clicked`() = runComposeUiTest {
        // given
        var clicks = 0
        setContent {
            NavigationRailAction(expanded = true, onClick = { clicks++ }, icon = { Text("icon") }) { Text("Sign out") }
        }

        // when
        onNodeWithTag("x-ui-navigation-rail-action").performClick()

        // then
        assert(clicks == 1)
    }

    @Test
    fun `should be found by the tag its modifier gives it`() = runComposeUiTest {
        // when
        setContent {
            NavigationRailAction(
                expanded = false,
                onClick = {},
                modifier = Modifier.testTag("sign-out"),
                icon = { Text("icon") }
            ) {
                Text("Sign out")
            }
        }

        // then
        onNodeWithTag("sign-out").assertTextEquals("icon").assertIsDisplayed()
        onNodeWithTag("x-ui-navigation-rail-action").assertDoesNotExist()
    }

}
