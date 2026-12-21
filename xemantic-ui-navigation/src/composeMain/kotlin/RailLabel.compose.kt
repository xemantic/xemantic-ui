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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Brings in what stands next to an icon of a wide navigation rail, like the brand, or the label of a [NavigationRailAction],
 * by the rule Material 3 brings in the label of a `WideNavigationRailItem` by,
 * see `placeAnimatedLabelAndIcon` in `NavigationItem.kt` of Material 3, which offers it to its own items only:
 *
 * - it is as far from the edge of the rail as where it stands in the end, multiplied by the [progress],
 *   so it slides out from under the icon, and back under it,
 * - starting 20 dp closer to the edge, the padding of an item, less with the progress, while the rail expands,
 * - and as opaque as `4 * (progress - 0.5)²`, so it fades in over the second half of the way.
 *   Over the first half Material 3 fades out the label below the icon of the collapsed rail, which is not there here.
 *
 * It takes as much of the width as the progress, so what it is in grows with it.
 *
 * @param progress how far the rail is expanded, from 0 to 1, and a bit beyond where the motion of the theme springs.
 *   It is the one of the items when animated to whether the rail is expanded by the default spatial motion of the theme.
 * @param expanded whether the rail is expanded, or expanding.
 * @param start how far this layout starts from the edge of the rail.
 * @param space what is left before the [content] in the end.
 */
@Composable
internal fun RailLabel(
    progress: () -> Float,
    expanded: Boolean,
    start: Dp,
    space: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        // a single node to place, whatever the content is made of
        content = { Box { content() } },
        modifier = modifier
    ) { measurables, constraints ->
        val placeable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        // a spring goes below zero when it collapses
        val p = progress().coerceAtLeast(0f)
        val behind = if (expanded) ItemPadding.toPx() * (1f - p) else 0f
        val x = ((start + space).toPx() - behind) * p - start.toPx()
        val width = ((space.roundToPx() + placeable.width) * p).roundToInt()
        layout(constraints.constrainWidth(width), placeable.height) {
            placeable.placeRelativeWithLayer(x.toInt(), 0) {
                alpha = if (p < 0.5f) 0f else (4 * (p - 0.5f) * (p - 0.5f)).coerceAtMost(1f)
            }
        }
    }
}

/** What Material 3 leaves before an item of a wide navigation rail, and after it. */
private val ItemPadding = 20.dp
