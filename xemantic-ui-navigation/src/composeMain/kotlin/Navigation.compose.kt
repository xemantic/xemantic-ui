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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.xemantic.ui.navigation.i18n.enNavigationStrings
import kotlinx.coroutines.launch

/**
 * The navigation of an application, made of Material 3 components, around its [content]:
 *
 * - in a medium or a large window a navigation rail next to the content, with a menu button on top,
 *   expanding it, and collapsing it again, see [NavigationViewModel.expanded],
 * - in a small window, narrower than 600 dp, a menu button opening a modal navigation drawer,
 * - in either of them a top app bar above the content, which stays where it is while the content scrolls, and is replaced:
 *   it shows the [title] of the destination the user is at, and before it a back arrow where that one is below another,
 *   see [NavigationViewModel.parent], leading there. At the top level of a small window the menu button is in the place of the arrow.
 *   The bar is of the color of the surface, as the content is, and of the surface container, as the rail is,
 *   once the content is scrolled below it, as Material 3 has it.
 *
 * ```kotlin
 * val viewModel = remember {
 *     NavigationViewModel(
 *         items = listOf(
 *             NavigationItem(Home, "Home", "home"),
 *             NavigationItem(Settings, "Settings", "settings")
 *         ),
 *         storage = storage
 *     )
 * }
 * Navigation(
 *     viewModel = viewModel,
 *     icon = { icon, selected -> Icon(iconOf(icon, filled = selected), contentDescription = null) }
 * ) {
 *     val destination by viewModel.destination.collectAsState()
 *     // the screen of the destination
 * }
 * ```
 *
 * A test finds its parts by their tags, each starting with `x-ui-navigation-`, like the classes of the BeerCSS variant:
 *
 * - `x-ui-navigation-rail`, the rail with its actions below it, and `x-ui-navigation-menu` within it, the button expanding it,
 * - `x-ui-navigation-bar`, the top app bar, and within it `x-ui-navigation-title`, the title of the destination,
 *   `x-ui-navigation-back`, the back arrow, and `x-ui-navigation-menu`, the button opening the drawer,
 * - `x-ui-navigation-drawer`, the sheet of the drawer, with the drawer actions within it,
 * - `x-ui-navigation-item:` followed by the destination of an item, as its `toString()` tells it, within the rail and the drawer,
 *   so it is found by a path of tags, with `onNodeWithTagPath` of `xemantic-ui-test`:
 *
 * ```kotlin
 * onNodeWithTagPath("x-ui-navigation-rail", "x-ui-navigation-item:Settings").performClick()
 * ```
 *
 * @param viewModel what the user chooses from, and where the user is: the item leading there,
 *   or the one it is nested below, is marked as the active one, and the user is moved to the destination of the item chosen.
 *   The rail is as expanded as the view model is, which its menu button toggles.
 * @param icon draws the icon of an item, given its name, like `settings`: the application decides which of its icons that is,
 *   the filled one where the item is the selected one, as Material 3 wants it. Its color, and the indicator behind it, are of Material 3.
 * @param modifier the modifier of the whole navigation, the content included.
 * @param strings what a screen reader calls the menu buttons and the back arrow, in English by default,
 *   see [NavigationStrings.translations][com.xemantic.ui.navigation.i18n.translations] for the other languages.
 * @param brand what stands on top of the drawer, as its headline, and on top of the expanded rail,
 *   like the name of the application. In the drawer it starts where the icons of the items do, and it slides out from under the menu button of the expanding rail, fading in,
 *   as the labels of the items do, and with them.
 * @param title what a destination is called on the top app bar, a heading to a screen reader:
 *   the label of the item leading there by default, and nothing where no item leads to.
 * @param titleContent what stands on the top app bar as the title of a destination, within that heading:
 *   the text of the [title] by default, given as `text`, to be drawn for the destinations the application has nothing else for,
 *   like a logo as the title of its home screen.
 * @param contentMargin the margin the application keeps around its [content]: the icon of the menu button,
 *   and of the back arrow, starts there, as the title does where no button is before it, in line with the content below.
 *   It is 28 dp by default, where Material 3 has the icons of the items of the drawer, and its headline,
 *   so the menu button of a small window is in line with them as well.
 * @param railActions what the user can do wherever they are, like switching the theme, at the bottom of the rail, none by default.
 *   They are laid out from the edge of the rail, as its items are: a [NavigationRailAction] keeps the distance of one itself,
 *   a round button of an icon, with a label coming next to it when told that the rail is expanded, see [NavigationViewModel.expanded].
 * @param drawerActions what the user can do wherever they are, where there is room for words:
 *   in the drawer, after its items, none by default. Choosing one does not close the drawer.
 * @param content what the navigation is around.
 */
@Composable
public fun <D : Any> Navigation(
    viewModel: NavigationViewModel<D>,
    icon: @Composable (icon: String, selected: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    strings: NavigationStrings = enNavigationStrings,
    brand: @Composable () -> Unit = {},
    title: (destination: D) -> String = { destination ->
        viewModel.items.firstOrNull { it.destination == destination }?.label.orEmpty()
    },
    titleContent: @Composable (destination: D, text: @Composable () -> Unit) -> Unit = { _, text -> text() },
    contentMargin: Dp = DrawerIconInset,
    railActions: @Composable () -> Unit = {},
    drawerActions: @Composable ColumnScope.() -> Unit = {},
    content: @Composable () -> Unit
) {
    val destination by viewModel.destination.collectAsState()
    BoxWithConstraints(modifier) {
        if (maxWidth < SmallWindow) {
            Drawer(viewModel, destination, icon, strings, brand, title, titleContent, contentMargin, drawerActions, content)
        } else {
            Rail(viewModel, destination, icon, strings, brand, title, titleContent, contentMargin, railActions, content)
        }
    }
}

@Composable
private fun <D : Any> Rail(
    viewModel: NavigationViewModel<D>,
    destination: D,
    icon: @Composable (icon: String, selected: Boolean) -> Unit,
    strings: NavigationStrings,
    brand: @Composable () -> Unit,
    title: (destination: D) -> String,
    titleContent: @Composable (destination: D, text: @Composable () -> Unit) -> Unit,
    contentMargin: Dp,
    actions: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val expanded by viewModel.expanded.collectAsState()
    // the rail starts as expanded as the view model is, and is animated to what the view model changes to
    val rail = rememberWideNavigationRailState(
        if (expanded) WideNavigationRailValue.Expanded else WideNavigationRailValue.Collapsed
    )
    LaunchedEffect(expanded) {
        if (expanded) rail.expand() else rail.collapse()
    }
    // how far the rail is expanded: animated as a WideNavigationRailItem animates where its icon and its label are,
    // so the brand comes together with the labels of the items
    val expansion = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )
    // there is no room for the brand in the collapsed rail
    val branded by remember { derivedStateOf { expansion.value > 0f } }
    Row(Modifier.fillMaxSize()) {
        // the rail lays out all it is given as its items, from the top: the actions are laid over its bottom
        Box(Modifier.testTag("x-ui-navigation-rail")) {
            WideNavigationRail(
                state = rail,
                // a step above the surface of the content, as on the web
                colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                // instead of the 44 dp of Material 3: the menu button is as far from the top
                // as an action which is an item of the rail is from the bottom, see ActionsPadding
                contentPadding = PaddingValues(top = MenuPadding),
                header = {
                    Row(
                        // the icon of the menu button above the ones of the items, whether the rail is expanded or not
                        modifier = Modifier.padding(horizontal = MenuStart),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.toggleExpanded() },
                            // above the brand sliding out from under it
                            modifier = Modifier.zIndex(1f).testTag("x-ui-navigation-menu")
                        ) {
                            // as on the web: the icon tells that the same button collapses the rail again
                            Icon(if (expanded) MenuOpen else Menu, contentDescription = strings.Menu)
                        }
                        if (branded) {
                            RailLabel(
                                progress = { expansion.value },
                                expanded = expanded,
                                start = MenuStart + MenuSize,
                                space = 4.dp
                            ) {
                                Brand(brand)
                            }
                        }
                    }
                }
            ) {
                viewModel.items.forEach { item ->
                    val selected = viewModel.active(item, destination)
                    WideNavigationRailItem(
                        selected = selected,
                        onClick = { viewModel.navigate(item.destination) },
                        modifier = Modifier.testTag("x-ui-navigation-item:${item.destination}"),
                        icon = { icon(item.icon, selected) },
                        label = { Text(item.label) },
                        railExpanded = expanded
                    )
                }
            }
            // from the edge of the rail, as its items are, which keep a distance to it themselves
            Column(Modifier.align(Alignment.BottomStart).padding(vertical = ActionsPadding)) {
                actions()
            }
        }
        // the menu button and the actions are the ones of the rail
        BarAbove(viewModel, destination, strings, title, titleContent, contentMargin, Modifier.weight(1f), content = content)
    }
}

@Composable
private fun <D : Any> Drawer(
    viewModel: NavigationViewModel<D>,
    destination: D,
    icon: @Composable (icon: String, selected: Boolean) -> Unit,
    strings: NavigationStrings,
    brand: @Composable () -> Unit,
    title: (destination: D) -> String,
    titleContent: @Composable (destination: D, text: @Composable () -> Unit) -> Unit,
    contentMargin: Dp,
    drawerActions: @Composable ColumnScope.() -> Unit,
    content: @Composable () -> Unit
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(Modifier.testTag("x-ui-navigation-drawer")) {
                // the headline of the drawer, as high as the top app bar it covers, starting where the icons of the items do.
                // No button closing the drawer, as Material 3 has none: it closes when a destination is chosen,
                // with a click next to it, or when swiped away
                Row(
                    modifier = Modifier.height(BarHeight).padding(horizontal = DrawerIconInset),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Brand(brand)
                }
                viewModel.items.forEach { item ->
                    val selected = viewModel.active(item, destination)
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        selected = selected,
                        onClick = {
                            scope.launch { drawer.close() }
                            viewModel.navigate(item.destination)
                        },
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("x-ui-navigation-item:${item.destination}"),
                        icon = { icon(item.icon, selected) }
                    )
                }
                drawerActions()
            }
        }
    ) {
        BarAbove(
            viewModel = viewModel,
            destination = destination,
            strings = strings,
            title = title,
            titleContent = titleContent,
            contentMargin = contentMargin,
            modifier = Modifier.fillMaxSize(),
            menu = {
                IconButton(
                    onClick = { scope.launch { drawer.open() } },
                    modifier = Modifier.testTag("x-ui-navigation-menu")
                ) {
                    Icon(Menu, contentDescription = strings.Menu)
                }
            },
            content = content
        )
    }
}

/**
 * The top app bar, staying where it is above the [content]: the title of the [destination],
 * and before it the back arrow where that one is below another, or else the [menu] button, if any.
 */
@Composable
private fun <D : Any> BarAbove(
    viewModel: NavigationViewModel<D>,
    destination: D,
    strings: NavigationStrings,
    title: (destination: D) -> String,
    titleContent: @Composable (destination: D, text: @Composable () -> Unit) -> Unit,
    contentMargin: Dp,
    modifier: Modifier,
    menu: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    // how far the content is scrolled, starting at the top again with the screen of each destination
    val scroll = remember(destination) { ContentScroll() }
    val motion = MaterialTheme.motionScheme
    // how far the button and the title move in, from the end, which is the left where the language is written from the right
    val slide = with(LocalDensity.current) { SlideDistance.roundToPx() } *
            (if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1)
    // the color of the content at rest, and the one of the rail once the content is scrolled below the bar.
    // How far it is between them is animated, not the color itself: the two are the ones of the theme of now,
    // so the bar is never behind a theme the application changes, or animates
    val scrolled by animateFloatAsState(
        targetValue = if (scroll.scrolled) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    val color = MaterialTheme.colorScheme.run { lerp(surface, surfaceContainer, scrolled) }
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color)
                .height(BarHeight)
                // the icon of a button, in its middle, starts at the margin of the content
                .padding(horizontal = contentMargin - IconInset)
                .testTag("x-ui-navigation-bar"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // the bar itself does not move when the user does. What it showed is gone at once,
            // and the button and the title of where the user is now come as the screen below them does:
            // fading in at the top level, and also moving in, from the end when the user goes forward,
            // below a destination, and from the start when they go back
            AnimatedContent(
                targetState = destination,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val enter = when (viewModel.transition(initialState, targetState)) {
                        NavigationTransition.TOP_LEVEL -> fadeIn(motion.slowEffectsSpec())
                        NavigationTransition.FORWARD ->
                            slideInHorizontally(motion.defaultSpatialSpec()) { slide } + fadeIn(motion.defaultEffectsSpec())
                        NavigationTransition.BACKWARD ->
                            slideInHorizontally(motion.defaultSpatialSpec()) { -slide } + fadeIn(motion.defaultEffectsSpec())
                    }
                    enter togetherWith ExitTransition.None
                },
                contentAlignment = Alignment.CenterStart
            ) { shown ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when {
                        viewModel.parent(shown) != null -> IconButton(
                            onClick = { viewModel.navigateUp() },
                            modifier = Modifier.testTag("x-ui-navigation-back")
                        ) {
                            Icon(ArrowBack, contentDescription = strings.Back)
                        }
                        menu != null -> menu()
                        // no button: the title starts at the margin of the content, the space after a button included
                        else -> Spacer(Modifier.width(IconInset - 4.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    // a title looking like one is not yet one to a screen reader, whatever the application draws as it
                    Box(
                        Modifier
                            .weight(1f, fill = false)
                            .semantics(mergeDescendants = true) { heading() }
                            .testTag("x-ui-navigation-title")
                    ) {
                        ProvideTextStyle(MaterialTheme.typography.titleLarge) {
                            titleContent(shown) {
                                Text(text = title(shown), overflow = TextOverflow.Ellipsis, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        // whatever scrolls within the content tells the bar how far, after scrolling
        Box(Modifier.weight(1f).nestedScroll(scroll)) {
            content()
        }
    }
}

/**
 * Follows how far the content below the top app bar is scrolled, as the pinned top app bar of Material 3 does:
 * by what the content consumed of each scroll, whatever scrolls there.
 */
private class ContentScroll : NestedScrollConnection {

    // negative once the content is scrolled
    private var offset by mutableFloatStateOf(0f)

    /**
     * Whether the content is scrolled below the bar: by a pixel at least,
     * as what scrolls keeps a part of a pixel to itself, which it never tells of.
     */
    val scrolled: Boolean get() = offset <= -1f

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ): Offset {
        offset = if (available.y > 0f) {
            // scrolled toward the top further than there was to scroll: at the top, whatever was told on the way.
            // What scrolls against its top tells less than it was scrolled away from it by, so the sum alone never gets back to zero
            0f
        } else {
            (offset + consumed.y).coerceAtMost(0f)
        }
        return Offset.Zero
    }

}

@Composable
private fun Brand(brand: @Composable () -> Unit) {
    ProvideTextStyle(MaterialTheme.typography.titleLarge, brand)
}

/** Below this width of the window the rail gives way to the menu button, as in the BeerCSS variant. */
private val SmallWindow = 600.dp

/** What is left below the actions of the rail, and above them. */
private val ActionsPadding = 16.dp

/**
 * What is left above the menu button of the rail: the middle of the button, of 48 dp,
 * is as far from the top as the middle of an item of the rail, of 56 dp, is from the bottom, with the [ActionsPadding] below it.
 */
private val MenuPadding = ActionsPadding + (56.dp - 48.dp) / 2

/**
 * How far the menu button of the rail is from the edge of the rail:
 * its icon, in its middle, is above the ones of the items, 36 dp from the edge.
 */
private val MenuStart = 24.dp

/** The size a Material 3 icon button is laid out in, to be touched. */
private val MenuSize = 48.dp

/** The height of a Material 3 top app bar. */
private val BarHeight = 64.dp

/**
 * How far the icon of an item of the drawer is from the edge of the drawer in Material 3:
 * the 12 dp around the item, and the 16 dp within it.
 */
private val DrawerIconInset = 28.dp

/** How far the button and the title of the bar move in: as far as a screen going forward, or backward, does in Material 3. */
private val SlideDistance = 30.dp

/** How far the icon of a button, of 24 dp, is from the edge of the 48 dp the button is laid out in, to be touched. */
private val IconInset = 12.dp

/**
 * The Material Symbols `arrow_back` icon, pointing the other way where the language is written from the right.
 */
private val ArrowBack: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowBack",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = true
    ).apply {
        // the color is the one of the Icon drawing it
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 11f)
            horizontalLineTo(7.83f)
            lineToRelative(5.59f, -5.59f)
            lineTo(12f, 4f)
            lineToRelative(-8f, 8f)
            lineToRelative(8f, 8f)
            lineToRelative(1.41f, -1.41f)
            lineTo(7.83f, 13f)
            horizontalLineTo(20f)
            close()
        }
    }.build()
}

/** The Material Symbols `menu` icon, drawn here for the navigation to need no icon library. */
private val Menu: ImageVector by lazy { menuIcon("Menu", bars = listOf(21f, 21f, 21f)) }

/** The Material Symbols `menu_open` icon: shorter bars, and an arrow pointing where the expanded rail collapses to. */
private val MenuOpen: ImageVector by lazy {
    menuIcon("MenuOpen", bars = listOf(16f, 13f, 16f)) {
        moveTo(21f, 15.59f)
        lineTo(17.42f, 12f)
        lineTo(21f, 8.41f)
        lineTo(19.59f, 7f)
        lineToRelative(-5f, 5f)
        lineToRelative(5f, 5f)
        close()
    }
}

/**
 * An icon of three bars, each ending at one of the [bars], and of the [arrow] next to them, if any.
 */
private fun menuIcon(
    name: String,
    bars: List<Float>,
    arrow: (PathBuilder.() -> Unit)? = null
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    // the color is the one of the Icon drawing it
    val fill = SolidColor(Color.Black)
    listOf(6f, 11f, 16f).zip(bars).forEach { [top, end] ->
        path(fill = fill) {
            moveTo(3f, top)
            horizontalLineTo(end)
            verticalLineTo(top + 2f)
            horizontalLineTo(3f)
            close()
        }
    }
    if (arrow != null) path(fill = fill, pathBuilder = arrow)
}.build()
