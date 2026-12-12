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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * The navigation of an application, made of Material 3 components, around its [content]:
 *
 * - in a medium or a large window a navigation rail next to the content,
 * - in a small window, narrower than 600 dp, a top app bar with a menu button above the content,
 *   opening a modal navigation drawer.
 *
 * ```kotlin
 * var current by remember { mutableStateOf("/") }
 * Navigation(
 *     destinations = listOf(
 *         Destination("Home", "/", "home"),
 *         Destination("Settings", "/settings/", "settings")
 *     ),
 *     current = current,
 *     onDestination = { current = it.href },
 *     icon = { Icon(iconOf(it.icon), contentDescription = null) }
 * ) {
 *     // what is at the current location
 * }
 * ```
 *
 * @param destinations where the navigation leads to.
 * @param current where the user is, marking the destination being there, or the one it is nested below, as the active one.
 * @param onDestination called with the destination the user chose, for the application to move there.
 * @param icon the icon of a destination, the application deciding how the name of an icon is drawn.
 * @param modifier the modifier of the whole navigation, the content included.
 * @param brand what stands next to the menu button, and on top of the drawer, like the name of the application.
 * @param content what the navigation is around.
 */
@Composable
public fun Navigation(
    destinations: List<Destination>,
    current: String?,
    onDestination: (Destination) -> Unit,
    icon: @Composable (Destination) -> Unit,
    modifier: Modifier = Modifier,
    brand: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier) {
        if (maxWidth < SmallWindow) {
            Drawer(destinations, current, onDestination, icon, brand, content)
        } else {
            Rail(destinations, current, onDestination, icon, content)
        }
    }
}

@Composable
private fun Rail(
    destinations: List<Destination>,
    current: String?,
    onDestination: (Destination) -> Unit,
    icon: @Composable (Destination) -> Unit,
    content: @Composable () -> Unit
) {
    Row(Modifier.fillMaxSize()) {
        NavigationRail {
            destinations.forEach { destination ->
                NavigationRailItem(
                    selected = ariaCurrent(destination.href, current) != null,
                    onClick = { onDestination(destination) },
                    icon = { icon(destination) },
                    label = { Text(destination.label) }
                )
            }
        }
        Box(Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun Drawer(
    destinations: List<Destination>,
    current: String?,
    onDestination: (Destination) -> Unit,
    icon: @Composable (Destination) -> Unit,
    brand: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet {
                Box(
                    modifier = Modifier.height(BarHeight).padding(horizontal = 28.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Brand(brand)
                }
                destinations.forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.label) },
                        selected = ariaCurrent(destination.href, current) != null,
                        onClick = {
                            scope.launch { drawer.close() }
                            onDestination(destination)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        icon = { icon(destination) }
                    )
                }
            }
        }
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(BarHeight).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { scope.launch { drawer.open() } }
                ) {
                    Icon(Menu, contentDescription = "Menu")
                }
                Spacer(Modifier.width(4.dp))
                Brand(brand)
            }
            Box(Modifier.weight(1f)) {
                content()
            }
        }
    }
}

@Composable
private fun Brand(brand: @Composable () -> Unit) {
    ProvideTextStyle(MaterialTheme.typography.titleLarge, brand)
}

/** Below this width of the window the rail gives way to the menu button, as in the BeerCSS variant. */
private val SmallWindow = 600.dp

/** The height of a Material 3 top app bar. */
private val BarHeight = 64.dp

/** The Material Symbols `menu` icon, drawn here for the navigation to need no icon library. */
private val Menu: ImageVector by lazy {
    ImageVector.Builder(
        name = "Menu",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        listOf(6f, 11f, 16f).forEach { top ->
            path(fill = SolidColor(androidx.compose.ui.graphics.Color.Black)) {
                moveTo(3f, top)
                horizontalLineTo(21f)
                verticalLineTo(top + 2f)
                horizontalLineTo(3f)
                close()
            }
        }
    }.build()
}
