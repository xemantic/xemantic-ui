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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.xemantic.kotlin.test.assert
import com.xemantic.ui.demo.features.ComposeFeatures
import com.xemantic.ui.storage.LocalStorage
import com.xemantic.ui.test.onNodeWithTagPath
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

class AppTest {

    /**
     * Going back the way of the platform, like the back of Android, or the swipe of iOS, which a test sends itself.
     */
    private val back = DirectNavigationEventInput()

    /** The demo in a wide window, going back when the [back] says so. */
    @Composable
    private fun AppGoingBack(storage: LocalStorage) {
        val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
        DisposableEffect(dispatcher) {
            dispatcher.addInput(back)
            onDispose { dispatcher.removeInput(back) }
        }
        Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
    }

    @Test
    fun `should go back through the screens the user came from`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        onNodeWithTagPath("screen:Features", "link:TIME").performClick()
        onNodeWithTagPath("screen:TIME", "example:3 hours ago").assertIsDisplayed()

        // when
        runOnIdle { back.backCompleted() }

        // then
        onNodeWithTagPath("screen:Features", "link:TIME").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").assertIsSelected()

        // when
        runOnIdle { back.backCompleted() }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        onNodeWithTagPath("screen:Home", "open-repository").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should go back also through a screen the user was at twice`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").performClick()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // when
        runOnIdle { back.backCompleted() }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        onNodeWithTagPath("screen:Home", "open-repository").assertIsDisplayed()

        // when
        runOnIdle { back.backCompleted() }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").assertIsSelected()
        onNodeWithTagPath("screen:Features", "link:TIME").assertIsDisplayed()

        // when
        runOnIdle { back.backCompleted() }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        onNodeWithTagPath("screen:Home", "open-repository").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should stay at the first screen when there is nowhere to go back to`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }

        // when
        runOnIdle { back.backCompleted() }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        onNodeWithTagPath("screen:Home", "open-repository").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should lead back from a feature to the features with the back arrow of the top app bar`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        // no arrow at the top level
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertDoesNotExist()
        onNodeWithTagPath("screen:Features", "link:TIME").performClick()

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertContentDescriptionEquals("Back").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Features")
        onNodeWithTagPath("screen:Features", "link:TIME").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").assertDoesNotExist()

        // when
        runOnIdle { back.backCompleted() }

        // then
        // home, where the user came to the features from: the feature left with the arrow is not gone back through
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        onNodeWithTagPath("screen:Home", "open-repository").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should show the back arrow instead of the menu button of a narrow window at a feature`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Features").performClick()

        // when
        // the third card of a single column, below what a window this high shows
        onNodeWithTagPath("screen:Features", "link:THEME").performScrollTo().performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Theme")
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertDoesNotExist()

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").performClick()

        // then
        onNodeWithTagPath("screen:Features", "link:THEME").assertIsDisplayed()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move the screen of a feature in from the end while the features give way to the start`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        val settled = onNodeWithTagPath("screen:Features").getUnclippedBoundsInRoot().left
        // the time of the animations is the one of the test
        mainClock.autoAdvance = false

        // when
        onNodeWithTagPath("screen:Features", "link:TIME").performClick()
        mainClock.advanceTimeBy(96)

        // then
        // not replaced at once, as Navigation 3 does on the desktop when left to itself
        val features = onNodeWithTagPath("screen:Features").getUnclippedBoundsInRoot().left
        val time = onNodeWithTagPath("screen:TIME").getUnclippedBoundsInRoot().left
        assert(features < settled)
        assert(time > settled)

        // when
        mainClock.autoAdvance = true

        // then
        onNodeWithTagPath("screen:Features").assertDoesNotExist()
        assert(onNodeWithTagPath("screen:TIME").getUnclippedBoundsInRoot().left == settled)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should have the icon of the menu button and of the back arrow in line with the screen below`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        // the icon of 24 dp is in the middle of its button of 40 dp
        val menu = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").getUnclippedBoundsInRoot()
        assert(menu.left + 8.dp == onNodeWithTagPath("screen:Home", "introduction").getUnclippedBoundsInRoot().left)

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Features").performClick()
        onNodeWithTagPath("screen:Features", "link:TIME").performClick()

        // then
        val back = onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-back").getUnclippedBoundsInRoot()
        assert(back.left + 8.dp == onNodeWithTagPath("screen:TIME", "example:3 hours ago").getUnclippedBoundsInRoot().left)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should show the logo as the brand of the expanded rail`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns "true"
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        val logo = onNodeWithTagPath("x-ui-navigation-rail", "logo")
            .assertContentDescriptionEquals("xemantic-ui demo")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        // drawn from the SVG, a line of letters: as wide as the drawing is to its height
        assert(logo.height == 20.dp)
        assert(logo.width > 80.dp)
        assert(logo.width < 90.dp)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should start at the home screen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected()
        // the logo is the title of the home screen
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertContentDescriptionEquals("xemantic-ui demo").assert(isHeading())
        onNodeWithTagPath("screen:Home", "open-repository").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move to the screen of the destination chosen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Features")
        onNodeWithTagPath("screen:Features", "link:TIME").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should show the feature chosen among the features`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // when
        onNodeWithTagPath("screen:Features", "link:TIME").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Time")
        onNodeWithTagPath("screen:TIME", "example:3 hours ago").assertIsDisplayed()
        // the screen of a feature is below the features
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").assertIsSelected()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should show the features as cards in two columns in a wide window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // then
        val screen = onNodeWithTagPath("screen:Features").getUnclippedBoundsInRoot()
        val time = onNodeWithTagPath("screen:Features", "link:TIME").getUnclippedBoundsInRoot()
        val navigation = onNodeWithTagPath("screen:Features", "link:NAVIGATION").getUnclippedBoundsInRoot()
        val theme = onNodeWithTagPath("screen:Features", "link:THEME").getUnclippedBoundsInRoot()
        val tree = onNodeWithTagPath("screen:Features", "link:TREE").getUnclippedBoundsInRoot()
        // two cards next to each other, as high as the higher of them, and the next two below
        assert(navigation.top == time.top)
        assert(navigation.left > time.right)
        assert(navigation.width == time.width)
        assert(navigation.height == time.height)
        assert(theme.left == time.left)
        assert(theme.top > time.bottom)
        assert(tree.left == navigation.left)
        assert(tree.top == theme.top)
        // BeerCSS is what the web demo alone is made of: no card leads to it here
        onNodeWithTagPath("screen:Features", "link:BEERCSS").assertDoesNotExist()
        // from the start of the screen to its end, but for the margins
        assert(time.left - screen.left == 28.dp)
        assert(screen.right - navigation.right == 28.dp)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should show the features as cards in a single column in a narrow window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Features").performClick()

        // then
        val time = onNodeWithTagPath("screen:Features", "link:TIME").getUnclippedBoundsInRoot()
        val navigation = onNodeWithTagPath("screen:Features", "link:NAVIGATION").getUnclippedBoundsInRoot()
        // each as wide as the screen, but for the margins, one below the other
        assert(time.left == 28.dp)
        assert(time.right == 400.dp - 28.dp)
        assert(navigation.left == time.left)
        assert(navigation.width == time.width)
        assert(navigation.top > time.bottom)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should draw the feature at the top of its card and tell it below`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // then
        ComposeFeatures.forEach { feature ->
            // the screen scrolls: the cards of the last row are below what a window of this height shows
            val card = onNodeWithTagPath("screen:Features", "link:$feature").performScrollTo().getUnclippedBoundsInRoot()
            // within the card, a single node to a screen reader, so in the unmerged tree
            val illustration = onNodeWithTagPath("screen:Features", "link:$feature", "illustration", useUnmergedTree = true)
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            val title = onNodeWithTagPath("screen:Features", "link:$feature", "title", useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            // from edge to edge of the card, at its top, as wide to its height as the drawing is
            assert(illustration.top == card.top)
            assert(illustration.left == card.left)
            assert(illustration.width == card.width)
            assert(kotlin.math.abs(illustration.width.value / illustration.height.value - 16f / 9f) < 0.01f)
            assert(title.top > illustration.bottom)
        }
        onNodeWithTagPath("screen:Features", "link:TIME", "title", useUnmergedTree = true).assertTextEquals("Time")
        onNodeWithTagPath("screen:Features", "link:TIME", "description", useUnmergedTree = true)
            .assertTextEquals("An instant told in the time zone, and in the language, of the user.")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move to the screen chosen in the drawer of a narrow window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-navigation-item:Features").performClick()

        // then
        onNodeWithTagPath("screen:Features", "link:NAVIGATION").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should be shown in the language given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "pl") }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextEquals("Strona główna").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").assertTextEquals("Funkcje")
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").assertContentDescriptionContains("Przełącz na tryb", substring = true)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move to the settings and offer the languages of the demo there`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertTextEquals("Settings").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Settings")
        onNodeWithTagPath("screen:Settings", "language").assertTextEquals("Language")
        // each language calls itself, and the one the demo is shown in is the one chosen
        onNodeWithTagPath("screen:Settings", "language:en").assertTextEquals("English").assertIsSelected()
        onNodeWithTagPath("screen:Settings", "language:de").assertTextEquals("Deutsch").assertIsNotSelected()
        onNodeWithTagPath("screen:Settings", "language:pl").assertTextEquals("Polski").assertIsNotSelected()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should start again in the language chosen in the settings and store it as chosen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent { AppGoingBack(storage) }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").performClick()

        // when
        onNodeWithTagPath("screen:Settings", "language:pl").performClick()

        // then
        // the user is still at the settings, with all there is in the language chosen
        onNodeWithTagPath("screen:Settings", "language:pl").assertIsSelected()
        onNodeWithTagPath("screen:Settings", "language:en").assertIsNotSelected()
        onNodeWithTagPath("screen:Settings", "language").assertTextEquals("Język")
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-title").assertTextEquals("Ustawienia")
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertTextEquals("Ustawienia").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextEquals("Strona główna")
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").assertContentDescriptionContains("Przełącz na tryb", substring = true)

        // when
        runOnIdle { back.backCompleted() }

        // then
        // the screens the user came from are still there to go back through
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").assertTextEquals("Funkcje").assertIsSelected()
        onNodeWithTagPath("screen:Features", "link:TIME").assertIsDisplayed()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the navigation is made, which stays the same in another language
            // not storage["language"] = …, the inline set() extension Mokkery would call for real
            storage.put("language", "pl")
        }
    }

    @Test
    fun `should start in the language chosen before, whatever the one given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns "de"
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertTextEquals("Start").assertIsSelected()
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").assertTextEquals("Einstellungen")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should introduce xemantic-ui at home in the language given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "pl") }
        }

        // then
        onNodeWithTagPath("screen:Home", "introduction").assertTextContains("xemantic-ui to zestaw", substring = true).assertIsDisplayed()
        onNodeWithTagPath("screen:Home", "open-repository").assertTextEquals("Otwórz na GitHubie")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should introduce xemantic-ui at home as a single paragraph`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        // the text is written a clause per line, which only the web collapses on its own
        onNodeWithTagPath("screen:Home", "introduction").assertTextEquals(
            "xemantic-ui is a set of Kotlin multiplatform components, " +
                    "made of Compose components on the desktop and on iOS, as they are here, " +
                    "and of BeerCSS elements on the web. " +
                    "This demo shows how they are used together."
        ).assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should open the repository of xemantic-ui when called to at home`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        val uriHandler = mock<UriHandler> {
            every { openUri(any()) } returns Unit
        }
        setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
            }
        }

        // when
        onNodeWithTagPath("screen:Home", "open-repository").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Home").assertIsSelected() // the demo stays where it is
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the navigation is made
            uriHandler.openUri("https://github.com/xemantic/xemantic-ui")
        }
    }

    @Test
    fun `should call the menu button of a narrow window in the language given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "de") }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").assertContentDescriptionEquals("Menü")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should switch to the other theme and store it as chosen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").assertContentDescriptionEquals("Switch to light mode")
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the navigation is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should name the theme next to the icon of the switcher once the rail is expanded`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").assertTextEquals("Dark mode").assertIsDisplayed()
        // the menu button as far from the top of the rail as the switcher is from its bottom, the icon of each in its middle
        val rail = onNodeWithTagPath("x-ui-navigation-rail").getUnclippedBoundsInRoot()
        val menu = onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-menu").getUnclippedBoundsInRoot()
        val switcher = onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").getUnclippedBoundsInRoot()
        assert((menu.top + menu.bottom) / 2 - rail.top == rail.bottom - (switcher.top + switcher.bottom) / 2)
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the navigation is made
            // not storage["navigation-expanded"] = …, the inline set() extension Mokkery would call for real
            storage.put("navigation-expanded", "true")
        }
    }

    @Test
    fun `should switch to the other theme in the drawer of a narrow window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }
        onNodeWithTagPath("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()

        // when
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-theme-switcher-item").performClick()

        // then
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-theme-switcher-item").assertTextEquals("Light mode").assertIsDisplayed()
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the navigation is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should offer the theme only in the drawer of a narrow window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        onNodeWithTagPath("x-ui-theme-switcher-rail-item").assertDoesNotExist()
        // the drawer is still closed
        onNodeWithTagPath("x-ui-navigation-drawer", "x-ui-theme-switcher-item").assertTextEquals("Dark mode")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should start with the theme chosen before`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "DARK"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").assertContentDescriptionEquals("Switch to light mode")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["language"] // read once, when the language is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should draw the dark sun on the light half and the light moon on the dark half in the light theme`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // then
        val drawing = onNodeWithTagPath("screen:Features", "link:THEME", "illustration", useUnmergedTree = true)
            .captureToImage()
            .toPixelMap()
        // where the point of the 320 x 180 drawing is, however large it is drawn
        fun lightness(x: Int, y: Int) = drawing[x * drawing.width / 320, y * drawing.height / 180].luminance()
        assert(lightness(98, 90) < lightness(50, 50)) // the sun, and the day around it
        assert(lightness(207, 98) > lightness(265, 50)) // the moon, and the night around it
        assert(lightness(50, 50) > lightness(265, 50)) // the day, and the night
    }

    @Test
    fun `should draw the dark sun on the light half and the light moon on the dark half in the dark theme`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "DARK"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()

        // then
        val drawing = onNodeWithTagPath("screen:Features", "link:THEME", "illustration", useUnmergedTree = true)
            .captureToImage()
            .toPixelMap()
        // where the point of the 320 x 180 drawing is, however large it is drawn
        fun lightness(x: Int, y: Int) = drawing[x * drawing.width / 320, y * drawing.height / 180].luminance()
        assert(lightness(98, 90) < lightness(50, 50)) // the sun, and the day around it
        assert(lightness(207, 98) > lightness(265, 50)) // the moon, and the night around it
        assert(lightness(50, 50) > lightness(265, 50)) // the day, and the night
    }

    @Test
    fun `should show the theme drawing on its way to its negative while the theme changes`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        waitForIdle() // the screen has moved in
        mainClock.autoAdvance = false

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").performClick()
        mainClock.advanceTimeBy(64) // some frames of the colors changing

        // then
        // one drawing over the other, each as much there as the colors are of its theme
        val illustration = arrayOf("screen:Features", "link:THEME", "illustration")
        onNodeWithTagPath(*illustration, "drawing:feature_theme", useUnmergedTree = true).assertExists()
        onNodeWithTagPath(*illustration, "drawing:feature_theme_dark", useUnmergedTree = true).assertExists()

        // when
        mainClock.autoAdvance = true
        waitForIdle()

        // then
        onNodeWithTagPath(*illustration, "drawing:feature_theme", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTagPath(*illustration, "drawing:feature_theme_dark", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `should keep the sun dark and the moon light all the way from one theme to the other`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("language") } returns null
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Features").performClick()
        waitForIdle() // the screen has moved in
        mainClock.autoAdvance = false

        // when
        onNodeWithTagPath("x-ui-navigation-rail", "x-ui-theme-switcher-rail-item").performClick()

        // then
        // each point goes straight from its color of one theme to its color of the other, as all around the drawing does:
        // the drawing does not fade away on the way, to come back later
        repeat(20) {
            val drawing = onNodeWithTagPath("screen:Features", "link:THEME", "illustration", useUnmergedTree = true)
                .captureToImage()
                .toPixelMap()
            fun lightness(x: Int, y: Int) = drawing[x * drawing.width / 320, y * drawing.height / 180].luminance()
            assert(lightness(50, 50) - lightness(98, 90) > 0.4f) // the day, and the sun
            assert(lightness(207, 98) - lightness(265, 50) > 0.4f) // the moon, and the night
            mainClock.advanceTimeBy(32)
        }
    }

}
