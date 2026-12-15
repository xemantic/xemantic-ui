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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.xemantic.ui.storage.LocalStorage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test

class AppTest {

    /**
     * The node tagged with the last of the tags, within the one tagged with the tag before it, and so on:
     * a path through the tree of components, each tag being the one given to a component in its source.
     */
    private fun ComposeUiTest.node(vararg path: String) = onNode(
        path.drop(1).fold(hasTestTag(path.first())) { within, tag -> hasTestTag(tag) and hasAnyAncestor(within) }
    )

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
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").performClick()
        node("screen:/features", "link:/features/time").performClick()
        onNodeWithText("3 hours ago").assertIsDisplayed()

        // when
        runOnIdle { back.backCompleted() }

        // then
        node("screen:/features", "link:/features/time").assertIsDisplayed()
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").assertIsSelected()

        // when
        runOnIdle { back.backCompleted() }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertIsSelected()
        node("screen:/", "link:/features").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should go back also through a screen the user was at twice`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").performClick()
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").performClick()
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").performClick()

        // when
        runOnIdle { back.backCompleted() }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertIsSelected()
        node("screen:/", "link:/features").assertIsDisplayed()

        // when
        runOnIdle { back.backCompleted() }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").assertIsSelected()
        node("screen:/features", "link:/features/time").assertIsDisplayed()

        // when
        runOnIdle { back.backCompleted() }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertIsSelected()
        node("screen:/", "link:/features").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should stay at the first screen when there is nowhere to go back to`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent { AppGoingBack(storage) }

        // when
        runOnIdle { back.backCompleted() }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertIsSelected()
        node("screen:/", "link:/features").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should start at the home screen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertIsSelected()
        node("screen:/", "title").assertTextEquals("Home").assert(isHeading())
        node("screen:/", "link:/features").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move to the screen of the destination chosen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").performClick()

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").assertIsSelected()
        node("screen:/features", "title").assertTextEquals("Features")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move to the section of the card chosen at home`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        node("screen:/", "link:/features").performClick()

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").assertIsSelected()
        node("screen:/features", "link:/features/time").assertIsDisplayed()
        node("screen:/features", "link:/features/navigation").assertIsDisplayed()
        node("screen:/features", "link:/features/theme").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should show the feature chosen among the features`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").performClick()

        // when
        node("screen:/features", "link:/features/time").performClick()

        // then
        node("screen:/features/time", "title").assertTextEquals("Time")
        onNodeWithText("3 hours ago").assertIsDisplayed()
        // the screen of a feature is below the features
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").assertIsSelected()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should move to the screen chosen in the drawer of a narrow window`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        node("x-ui-navigation-bar", "x-ui-navigation-menu").performClick()
        node("x-ui-navigation-drawer", "x-ui-navigation-destination:/features").performClick()

        // then
        node("screen:/features", "link:/features/navigation").assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should be shown in the language given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "pl") }
        }

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertTextEquals("Strona główna").assertIsSelected()
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/features").assertTextEquals("Funkcje")
        node("screen:/", "theme-switcher").assertContentDescriptionContains("Przełącz na tryb", substring = true)
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should introduce xemantic-ui at home in the language given`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "pl") }
        }

        // then
        onNodeWithText("xemantic-ui to zestaw", substring = true).assertIsDisplayed()
        node("screen:/", "open-repository").assertTextEquals("Otwórz na GitHubie")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should introduce xemantic-ui at home as a single paragraph`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        // the text is written a clause per line, which only the web collapses on its own
        onNodeWithText(
            "xemantic-ui is a set of Kotlin multiplatform components, " +
                    "made of Compose components on the desktop and on iOS, as they are here, " +
                    "and of BeerCSS elements on the web. " +
                    "This demo shows how they are used together."
        ).assertIsDisplayed()
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should open the repository of xemantic-ui when called to at home`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns null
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
        node("screen:/", "open-repository").performClick()

        // then
        node("x-ui-navigation-rail", "x-ui-navigation-destination:/").assertIsSelected() // the demo stays where it is
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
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
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(400.dp, 700.dp)) { App(storage, language = "de") }
        }

        // then
        node("x-ui-navigation-bar", "x-ui-navigation-menu").assertContentDescriptionEquals("Menü")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

    @Test
    fun `should switch to the other theme and store it as chosen`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "LIGHT"
            every { get("navigation-expanded") } returns null
            every { put(any(), any()) } returns null
        }
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // when
        node("screen:/", "theme-switcher").performClick()

        // then
        node("screen:/", "theme-switcher").assertContentDescriptionEquals("Switch to light mode")
        @Suppress("ReplacePutWithAssignment")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["navigation-expanded"] // read once, when the navigation is made
            // not storage["theme"] = …, the inline set() extension Mokkery would call for real
            storage.put("theme", "DARK")
        }
    }

    @Test
    fun `should start with the theme chosen before`() = runComposeUiTest {
        // given
        val storage = mock<LocalStorage> {
            every { get("theme") } returns "DARK"
            every { get("navigation-expanded") } returns null
        }

        // when
        setContent {
            Box(Modifier.requiredSize(900.dp, 700.dp)) { App(storage, language = "en") }
        }

        // then
        node("screen:/", "theme-switcher").assertContentDescriptionEquals("Switch to light mode")
        verify(exhaustiveOrder) {
            @Suppress("RETURN_VALUE_NOT_USED")
            storage["theme"] // read once, when the theme is made
            @Suppress("RETURN_VALUE_NOT_USED_COERCION")
            storage["navigation-expanded"] // read once, when the navigation is made
        }
    }

}
