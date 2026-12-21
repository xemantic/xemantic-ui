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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex

/**
 * What the user can do wherever they are, at the bottom of the rail of a [Navigation], one of its `railActions`:
 * a round button of its [icon] in the collapsed rail,
 * and an item looking like a destination when the rail is [expanded], where there is room for its [label] next to the icon.
 * The icon is above the ones of the destinations, and stays where it is when the rail expands,
 * while the label slides out from under it, fading in, as the labels of the destinations do, and with them:
 *
 * ```kotlin
 * Navigation(
 *     viewModel = navigation,
 *     icon = { /* the icon of an item */ },
 *     railActions = {
 *         val expanded by navigation.expanded.collectAsState()
 *         NavigationRailAction(
 *             expanded = expanded,
 *             onClick = { signOut() },
 *             icon = { Icon(signOutIcon, contentDescription = null) }
 *         ) {
 *             Text("Sign out")
 *         }
 *     }
 * ) {
 *     // the content
 * }
 * ```
 *
 * A test finds it by its tag, `x-ui-navigation-rail-action`, unless the [modifier] gives it another one.
 *
 * @param expanded whether the rail is expanded, see [NavigationViewModel.expanded].
 * @param onClick what the action does.
 * @param modifier the modifier of the action, also telling a screen reader what it does where the label does not,
 *   with a `contentDescription`: in the collapsed rail there is nothing to read but the icon.
 * @param icon the icon of the action, of 24 dp, as the ones of the items are.
 * @param label what the action is called, next to the icon of the expanded rail,
 *   a text in the color and the style of the label of a destination.
 */
@Composable
public fun NavigationRailAction(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit
) {
    // no WideNavigationRailItem: one without a label is marked as hovered by a pill, and moves its icon when it gets one.
    // What is marked here grows from a circle around the icon, as the one of an icon button,
    // to what a destination of the expanded rail is marked by, around an icon which stays where it is
    // how far the rail is expanded: animated as a WideNavigationRailItem animates where its icon and its label are,
    // so the action grows, and its label comes, together with the labels of the destinations
    val expansion = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )
    // a spring goes below zero when it collapses
    val progress = expansion.value.coerceAtLeast(0f)
    val height = lerp(CollapsedSize, ExpandedHeight, progress)
    val iconPadding = lerp((CollapsedSize - IconSize) / 2, ExpandedIconPadding, progress)
    // there is room for the label only in a rail which is not collapsed
    val labeled by remember { derivedStateOf { expansion.value > 0f } }
    Box(
        // what keeps the icon where it is while the marked shape grows around it:
        // the height is always the one of the pill, so the growing shape, centered, does not push the icon up or down,
        // and the start shrinks by as much as the padding within the shape grows, so the icon stays below the ones of the destinations
        modifier = Modifier.height(ExpandedHeight).padding(start = IconStart - iconPadding),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = modifier
                .testTag("x-ui-navigation-rail-action")
                .height(height)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = iconPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // the colors and the text of a destination which is not the selected one
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                // above the label sliding out from under it
                Box(Modifier.zIndex(1f)) {
                    icon()
                }
                if (labeled) {
                    RailLabel(
                        progress = { expansion.value },
                        expanded = expanded,
                        start = IconStart + IconSize,
                        space = LabelSpace
                    ) {
                        ProvideTextStyle(MaterialTheme.typography.labelLarge, label)
                    }
                }
            }
        }
    }
}

/** The size of what marks a Material 3 icon button as hovered. */
private val CollapsedSize = 40.dp

/** The height of what marks a destination of an expanded Material 3 rail as hovered. */
private val ExpandedHeight = 56.dp

/** How far the icon of a destination of an expanded Material 3 rail is from the edge of what marks it. */
private val ExpandedIconPadding = 16.dp

/** How far the icon of a destination of a Material 3 rail is from the edge of the rail. */
private val IconStart = 36.dp

/** What Material 3 leaves between the icon and the label of a destination of an expanded rail. */
private val LabelSpace = 8.dp

/** The size of a Material 3 icon. */
private val IconSize = 24.dp
