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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xemantic.kotlin.test.assert
import com.xemantic.ui.navigation.i18n.deNavigationStrings
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.test.hasTagPath
import com.xemantic.ui.test.onNodeWithTagPath
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

/**
 * What the Compose variant adds to the [NavigationViewModel], whose logic is the matter of `NavigationViewModelTest`:
 * a destination, what it is below, and the rail being expanded, becoming the composition, and a click becoming a call.
 */
class ComposeNavigationTest {

    private val items = listOf(
        NavigationItem<Place>(Place.Home, "Home", "home"),
        NavigationItem<Place>(Place.Settings, "Settings", "settings")
    )

    @Composable
    private fun NavigationOf(viewModel: NavigationViewModel<Place>, width: Dp) {
        Box(Modifier.requiredSize(width = width, height = 600.dp)) {
            Navigation(
                viewModel = viewModel,
                items = items,
                icon = { icon, selected -> Text(if (selected) "selected icon of $icon" else "icon of $icon") },
                railActions = { Text("A rail action", Modifier.testTag("rail-action")) },
                drawerActions = { Text("A drawer action", Modifier.testTag("drawer-action").clickable {}) },
                brand = { Text("xemantic-ui", Modifier.testTag("brand")) },
                title = { "Title of $it" }
            ) {
                Text("The content", Modifier.testTag("content"))
            }
        }
    }

    @Test
    fun `should show the destinations on a rail next to the content of a wide window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextContains("Home").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings")
            .assertTextContains("Settings")
            .assertTextContains("selected icon of settings")
            .assertIsDisplayed()
        onNodeWithTagPath("content").assertTextEquals("The content").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should fill the rail with the surface container color of the theme`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Home, storage)
        val colors = lightColorScheme(surface = Color.Blue, surfaceContainer = Color.Red)

        // when
        setContent {
            MaterialTheme(colors) { NavigationOf(viewModel, width = 900.dp) }
        }

        // then
        val rail = onNodeWithTagPath("x-ui-navigation-rail").captureToImage()
        // the corner at the bottom, where neither an item nor an action is
        assert(rail.toPixelMap()[1, rail.height - 2] == Color.Red)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show a menu button on top of the collapsed rail without the brand`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").assertContentDescriptionEquals("Menu").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-rail", "brand").assertDoesNotExist()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should expand the rail with its menu button and collapse it with the same button`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").performClick()

        // then
        assert(viewModel.expanded.value)

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").performClick()

        // then
        assert(!viewModel.expanded.value)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    @Test
    fun `should show another icon on the menu button of the expanded rail`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }
        // an icon is nothing but its pixels to a test: the ones of the same button, drawn on the same machine, are compared
        val collapsed = onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").captureToImage().pixels()

        // when
        viewModel.expand()

        // then
        val expanded = onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").captureToImage().pixels()
        assert(!expanded.contentEquals(collapsed))

        // when
        viewModel.collapse()

        // then
        val collapsedAgain = onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").captureToImage().pixels()
        assert(collapsedAgain.contentEquals(collapsed))
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    private fun ImageBitmap.pixels() = IntArray(width * height).also { readPixels(it) }

    @Test
    fun `should show the brand next to the menu button of the rail only when expanded`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // when
        viewModel.expand()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "brand").assertTextEquals("xemantic-ui").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextContains("Home").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertTextContains("Settings").assertIsDisplayed().assertIsSelected()

        // when
        viewModel.collapse()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "brand").assertDoesNotExist()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
            storage.put("navigation-expanded", "false")
        }
    }

    @Test
    fun `should slide the brand out from under the menu button while the rail expands`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Home, storage)
        setContent { NavigationOf(viewModel, width = 900.dp) }
        fun brand() = onNodeWithTagPath("x-ui-navigation-rail", "brand").getUnclippedBoundsInRoot().left
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        viewModel.expand()
        mainClock.advanceTimeBy(64)

        // then
        val coming = brand()
        assert(coming > 0.dp)
        // on its way to where it stands, 4 dp after the menu button
        assert(coming < 76.dp)

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        assert(brand() == 76.dp)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the view model is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
        }
    }

    @Test
    fun `should mark the destination the user is at or below as the active one`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsNotSelected()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move the active mark when the user moves`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // when
        viewModel.navigate(Place.Home)

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertIsNotSelected()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move to the destination chosen on the rail`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").performClick()

        // then
        assert(viewModel.destination.value == Place.Home)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should tell the icon of an item whether it is the selected one for the application to fill it`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Home, storage)

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextEquals("selected icon of home", "Home")
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertTextEquals("icon of settings", "Settings")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should tell the icon of an item of the drawer whether it is the selected one`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Home, storage)

        // when
        setContent { NavigationOf(viewModel, width = 400.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").assertTextEquals("selected icon of home", "Home")
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Settings").assertTextEquals("icon of settings", "Settings")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the rail actions at the bottom of the rail only`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "rail-action").assertTextEquals("A rail action").assertIsDisplayed()
        @Suppress("DestructuringDeclaration")
        val action = onNodeWithTagPath("x-ui-navigation-rail", "rail-action").getUnclippedBoundsInRoot()
        val lastItem = onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").getUnclippedBoundsInRoot()
        val rail = onNodeWithTagPath("x-ui-navigation-rail").getUnclippedBoundsInRoot()
        assert(action.top > lastItem.bottom)
        // nothing but a padding is below the actions
        assert(rail.bottom - action.bottom < 48.dp)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show a menu button and the title instead of the rail in a narrow window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 400.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertContentDescriptionEquals("Menu").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Title of Settings").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-bar", "brand").assertDoesNotExist()
        onNodeWithTagPath("content").assertTextEquals("The content").assertIsDisplayed()
        // the brand is on top of the drawer, still closed
        onNodeWithTagPath("x-ui-navigation-drawer", "brand").assertTextEquals("xemantic-ui").assertIsNotDisplayed()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").assertIsNotDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should call the menu buttons by the strings given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent {
            Box(Modifier.requiredSize(width = 400.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, selected -> Text(if (selected) "selected icon of $icon" else "icon of $icon") },
                    strings = deNavigationStrings
                ) {
                    Text("The content")
                }
            }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertContentDescriptionEquals("Menü").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should open the drawer of destinations with the menu button`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").assertTextContains("Home").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Settings").assertTextContains("Settings").assertIsDisplayed().assertIsSelected()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the brand on top of the drawer in line with the icons of its items and no button closing it`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent {
            Box(Modifier.requiredSize(width = 400.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, _ -> Text("icon of $icon", Modifier.testTag("icon:$icon")) },
                    brand = { Text("xemantic-ui", Modifier.testTag("brand")) },
                    // not the one of the drawer, whose headline starts where Material 3 has it
                    contentMargin = 16.dp
                ) {
                    Text("The content")
                }
            }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-close").assertDoesNotExist()
        onNodeWithTagPath("x-ui-navigation-drawer", "brand").assertTextEquals("xemantic-ui").assertIsDisplayed()
        val brand = onNodeWithTagPath("x-ui-navigation-drawer", "brand").getUnclippedBoundsInRoot()
        // an item is a single node to a screen reader, its icon included: the icon is found among the nodes not merged
        val icon = onNode(
            hasTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home", "icon:home"),
            useUnmergedTree = true
        ).getUnclippedBoundsInRoot()
        assert(brand.left == icon.left)
        assert(brand.bottom <= icon.top)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should close the drawer with a click next to it`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()
        val drawer = onNodeWithTagPath("x-ui-navigation-drawer").getUnclippedBoundsInRoot()

        // when
        // what is left of the window next to the sheet of the drawer
        onRoot().performMouseInput { click(Offset((drawer.right + 10.dp).toPx(), centerY)) }

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").assertIsNotDisplayed()
        assert(viewModel.destination.value == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should close the drawer and move to the destination chosen in it`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // when
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").performClick()

        // then
        assert(viewModel.destination.value == Place.Home)
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").assertIsNotDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the drawer actions below the destinations of the drawer only`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "drawer-action").assertTextEquals("A drawer action").assertIsDisplayed()
        val action = onNodeWithTagPath("x-ui-navigation-drawer", "drawer-action").getUnclippedBoundsInRoot()
        val lastItem = onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Settings").getUnclippedBoundsInRoot()
        assert(action.top >= lastItem.bottom)
        onNodeWithTagPath("x-ui-navigation-bar", "drawer-action").assertDoesNotExist()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should not show the drawer actions on the rail`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("drawer-action").assertDoesNotExist()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should keep the drawer open when a drawer action is chosen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // when
        onNodeWithTagPath("x-ui-navigation-drawer", "drawer-action").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "drawer-action").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home").assertIsDisplayed()
        assert(viewModel.destination.value == Place.Settings)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should title the top app bar of a wide window with the destination and show no button there at the top level`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title")
            .assertTextEquals("Title of Settings")
            .assert(isHeading())
            .assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertDoesNotExist()
        // the menu button, and the brand, are the ones of the rail
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertDoesNotExist()
        onNodeWithTagPath("x-ui-navigation-bar", "brand").assertDoesNotExist()
        // above the content, next to the rail
        @Suppress("DestructuringDeclaration")
        val bar = onNodeWithTagPath("x-ui-navigation-bar").getUnclippedBoundsInRoot()
        val rail = onNodeWithTagPath("x-ui-navigation-rail").getUnclippedBoundsInRoot()
        val content = onNodeWithTagPath("content").getUnclippedBoundsInRoot()
        assert(bar.left >= rail.right)
        assert(content.top == bar.bottom)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should title the top app bar with the label of the item leading to the destination unless given a title`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)

        // when
        setContent {
            Box(Modifier.requiredSize(width = 900.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, _ -> Text("icon of $icon") }
                ) {
                    Text("The content")
                }
            }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Settings")

        // when
        viewModel.navigate(Place.About) // where no item leads to

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should title the top app bar with the destination the user moves to`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // when
        viewModel.navigate(Place.Home)

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Title of Home")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show a back arrow before the title where the destination is below another`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertContentDescriptionEquals("Back").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Title of Profile(user=alice)").assertIsDisplayed()
        val back = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").getUnclippedBoundsInRoot()
        val title = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").getUnclippedBoundsInRoot()
        assert(title.left > back.right)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move up to the destination the user is below with the back arrow`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").performClick()

        // then
        assert(viewModel.destination.value == Place.Settings)
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertDoesNotExist()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show the back arrow instead of the menu button of a narrow window below a destination`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }
        val menu = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").getUnclippedBoundsInRoot()

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Title of Settings")
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertDoesNotExist()

        // when
        viewModel.navigate(Place.Profile("alice"))

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertDoesNotExist()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Title of Profile(user=alice)").assertIsDisplayed()
        // where the menu button was
        val back = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").getUnclippedBoundsInRoot()
        assert(back == menu)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should call the back arrow by the strings given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Profile("alice"), storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent {
            Box(Modifier.requiredSize(width = 900.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, _ -> Text("icon of $icon") },
                    strings = deNavigationStrings
                ) {
                    Text("The content")
                }
            }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertContentDescriptionEquals("Zurück")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start the icons of the top app bar and its title at the margin of the content`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent { NavigationOf(viewModel, width = 900.dp) }

        // then
        // the content of the test keeps no margin itself: it starts where the bar is given its room
        val edge = onNodeWithTagPath("content").getUnclippedBoundsInRoot().left
        val title = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").getUnclippedBoundsInRoot()
        assert(title.left == edge + 28.dp)

        // when
        viewModel.navigate(Place.Profile("alice"))

        // then
        // the icon of 24 dp is in the middle of its button of 40 dp
        val back = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").getUnclippedBoundsInRoot()
        assert(back.left + 8.dp == edge + 28.dp)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should start the icon of the menu button of a narrow window at the margin given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })

        // when
        setContent {
            Box(Modifier.requiredSize(width = 400.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, _ -> Text("icon of $icon") },
                    contentMargin = 16.dp
                ) {
                    Text("The content", Modifier.testTag("content"))
                }
            }
        }

        // then
        val content = onNodeWithTagPath("content").getUnclippedBoundsInRoot()
        val menu = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").getUnclippedBoundsInRoot()
        // the icon of 24 dp is in the middle of its button of 40 dp
        assert(menu.left + 8.dp == content.left + 16.dp)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should have the icon of the menu button of a narrow window in line with the icons of the items of the drawer`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent {
            Box(Modifier.requiredSize(width = 400.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, _ -> Text("icon of $icon", Modifier.testTag("icon:$icon")) }
                ) {
                    Text("The content")
                }
            }
        }
        val menu = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").getUnclippedBoundsInRoot()

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // then
        // an item is a single node to a screen reader, its icon included: the icon is found among the nodes not merged
        val icon = onNode(
            hasTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Home", "icon:home"),
            useUnmergedTree = true
        ).getUnclippedBoundsInRoot()
        // the icon of 24 dp is in the middle of its button of 40 dp
        assert(menu.left + 8.dp == icon.left)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should fill the top app bar with the surface color and with the surface container color once the content is scrolled`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        val colors = lightColorScheme(surface = Color.Blue, surfaceContainer = Color.Red)
        setContent {
            MaterialTheme(colors) {
                Box(Modifier.requiredSize(width = 900.dp, height = 600.dp)) {
                    Navigation(
                        viewModel = viewModel,
                        items = items,
                        icon = { icon, _ -> Text("icon of $icon") }
                    ) {
                        // longer than the window
                        Column(Modifier.verticalScroll(rememberScrollState()).testTag("content")) {
                            Box(Modifier.requiredSize(width = 100.dp, height = 2000.dp))
                        }
                    }
                }
            }
        }
        // the corner of the bar, where neither a button nor the title is
        fun color() = onNodeWithTagPath("x-ui-navigation-bar").captureToImage().toPixelMap()[1, 1]

        // then
        assert(color() == Color.Blue)

        // when
        onNodeWithTagPath("content").performTouchInput { swipeUp() }

        // then
        assert(color() == Color.Red)

        // when
        onNodeWithTagPath("content").performTouchInput { swipeDown() }

        // then
        assert(color() == Color.Blue)

        // when
        onNodeWithTagPath("content").performTouchInput { swipeUp() }
        waitForIdle() // scrolled, and not flung anymore
        viewModel.navigate(Place.Home) // the screen of another destination starts at the top

        // then
        assert(color() == Color.Blue)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should fill the top app bar with the surface color of another theme at once`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        var colors by mutableStateOf(lightColorScheme(surface = Color.Blue, surfaceContainer = Color.Red))
        setContent {
            MaterialTheme(colors) { NavigationOf(viewModel, width = 900.dp) }
        }
        // the corner of the bar, where neither a button nor the title is
        fun color() = onNodeWithTagPath("x-ui-navigation-bar").captureToImage().toPixelMap()[1, 1]
        waitForIdle()
        mainClock.autoAdvance = false

        // when
        colors = lightColorScheme(surface = Color.Green, surfaceContainer = Color.Red)
        mainClock.advanceTimeByFrame()

        // then
        // not on its way from the blue: the bar would be the only one behind a theme the application changes, or animates
        assert(color() == Color.Green)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should fill the top app bar with the surface color again each time the content is scrolled back to the top`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        val colors = lightColorScheme(surface = Color.Blue, surfaceContainer = Color.Red)
        setContent {
            MaterialTheme(colors) {
                Box(Modifier.requiredSize(width = 900.dp, height = 600.dp)) {
                    Navigation(
                        viewModel = viewModel,
                        items = items,
                        icon = { icon, _ -> Text("icon of $icon") }
                    ) {
                        // longer than the window
                        Column(Modifier.verticalScroll(rememberScrollState()).testTag("content")) {
                            Box(Modifier.requiredSize(width = 100.dp, height = 2000.dp))
                        }
                    }
                }
            }
        }
        // the corner of the bar, where neither a button nor the title is
        fun color() = onNodeWithTagPath("x-ui-navigation-bar").captureToImage().toPixelMap()[1, 1]

        repeat(4) {
            // when
            // with the wheel of a mouse, by parts of a pixel
            onNodeWithTagPath("content").performMouseInput {
                moveTo(center)
                repeat(3) { scroll(1.37f) }
            }

            // then
            assert(color() == Color.Red)

            // when
            // back against the top, where less is scrolled than was asked for
            onNodeWithTagPath("content").performMouseInput {
                moveTo(center)
                repeat(5) { scroll(-1.37f) }
            }

            // then
            assert(color() == Color.Blue)
        }
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should take the title left away at once when the user moves`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        viewModel.navigate(Place.Profile("alice"))
        mainClock.advanceTimeBy(32)

        // then
        // one title, of where the user is now, long before it is all there
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Title of Profile(user=alice)")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move the back arrow and the title in from the end together when the user goes forward`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }
        fun back() = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").getUnclippedBoundsInRoot().left
        fun title() = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").getUnclippedBoundsInRoot().left
        viewModel.navigate(Place.Profile("alice"))
        val settledBack = back()
        val settledTitle = title()
        viewModel.navigate(Place.Settings)
        waitForIdle()
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        viewModel.navigate(Place.Profile("alice")) // forward: the screen comes in from the end
        mainClock.advanceTimeBy(64)

        // then
        val coming = back() - settledBack
        assert(coming > 0.dp)
        assert(coming < 30.dp) // on its way, from as far as a screen comes
        assert(title() - settledTitle == coming)

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        assert(back() == settledBack)
        assert(title() == settledTitle)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should move the menu button and the title in from the start together when the user goes back`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 400.dp) }
        fun menu() = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").getUnclippedBoundsInRoot().left
        fun title() = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").getUnclippedBoundsInRoot().left
        val settledMenu = menu()
        val settledTitle = title()
        viewModel.navigate(Place.Profile("alice"))
        waitForIdle()
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        viewModel.navigate(Place.Settings) // backward: the screen comes in from the start
        mainClock.advanceTimeBy(64)

        // then
        val coming = menu() - settledMenu
        assert(coming < 0.dp)
        assert(coming > (-30).dp)
        assert(title() - settledTitle == coming)
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertDoesNotExist() // gone at once

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        assert(menu() == settledMenu)
        assert(title() == settledTitle)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should keep the title in its place when the user moves at the top level`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage, category = { if (it is Place.Profile) Place.Settings else it })
        setContent { NavigationOf(viewModel, width = 900.dp) }
        fun title() = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title")
        val settled = title().getUnclippedBoundsInRoot().left
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        viewModel.navigate(Place.Home)
        mainClock.advanceTimeBy(64)

        // then
        title().assertTextEquals("Title of Home")
        assert(title().getUnclippedBoundsInRoot().left == settled) // fading in, as the screen does
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should show what the application draws as the title of a destination and the text of the others`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Home, storage)

        // when
        setContent {
            Box(Modifier.requiredSize(width = 900.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = items,
                    icon = { icon, _ -> Text("icon of $icon") },
                    title = { "Title of $it" },
                    titleContent = { destination, text ->
                        if (destination == Place.Home) {
                            Box(Modifier.requiredSize(40.dp, 20.dp).semantics { contentDescription = "A logo" })
                        } else {
                            text()
                        }
                    }
                ) {
                    Text("The content")
                }
            }
        }

        // then
        // still the heading, with what is drawn within it
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title")
            .assertContentDescriptionEquals("A logo")
            .assert(isHeading())

        // when
        viewModel.navigate(Place.Settings)

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title")
            .assertTextEquals("Title of Settings")
            .assert(isHeading())
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

    @Test
    fun `should label the items anew when given other ones while the view model stays the same`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("navigation-expanded") } returns null
        }
        val viewModel = NavigationViewModel<Place>(Place.Settings, storage)
        var shown by mutableStateOf(items)
        setContent {
            Box(Modifier.requiredSize(width = 900.dp, height = 600.dp)) {
                Navigation(
                    viewModel = viewModel,
                    items = shown,
                    icon = { icon, _ -> Text("icon of $icon") }
                ) {
                    Text("The content")
                }
            }
        }

        // when
        shown = listOf(
            NavigationItem(Place.Home, "Start", "home"),
            NavigationItem(Place.Settings, "Einstellungen", "settings")
        )

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextContains("Start").assertIsNotSelected()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertTextContains("Einstellungen").assertIsSelected()
        // the label of the item is also the title, unless given one
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Einstellungen")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the view model is made
        }
    }

}
