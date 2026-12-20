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

package com.xemantic.ui.demo.features

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.DarkColors
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.demo.LightColors
import com.xemantic.ui.demo.common.drawable
import org.jetbrains.compose.resources.painterResource

/**
 * A card leading to the screen of a feature, when clicked: a drawing of the feature at its top,
 * and below it what the feature is called, and what it is.
 *
 * The drawing is of one color, telling its shapes apart by how opaque they are: it is tinted with a color of the theme,
 * on the container color going with it, as the web variant does with a mask.
 *
 * A drawing with another one for the dark theme is drawn in the colors of each theme itself, one over the other on the way
 * between the themes: each point goes straight from its color of one theme to its color of the other, as all around it does.
 * Two drawings tinted with the colors on their way would both fade away first, these colors meeting half-way.
 *
 * @param feature where the screen is, which the card is also tagged with for a test to find it: `link:TIME`.
 * @param illustration the drawing, the name of a file of `src/brand`, without its extension.
 * @param darkIllustration the drawing of the dark theme, where there is another one for it.
 * @param dark how far the theme is on its way from the light one (`0`) to the dark one (`1`),
 *   which is how much the [darkIllustration] is shown instead of the [illustration].
 * @param onDestination told the [feature], when the card is clicked.
 */
@Composable
fun FeatureCard(
    title: String,
    description: String,
    illustration: String,
    feature: Destination.Feature,
    onDestination: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    darkIllustration: String? = null,
    dark: Float = 0f
) {
    OutlinedCard(
        onClick = { onDestination(feature) },
        modifier = modifier.testTag("link:$feature")
    ) {
        // as wide to its height as the drawing is, and clipped by the card to its round corners
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .testTag("illustration")
        ) {
            if (darkIllustration == null) {
                Drawing(illustration, MaterialTheme.colorScheme)
            } else {
                // only the one of the theme, unless on the way to the other one
                if (dark < 1f) Drawing(illustration, LightColors)
                if (dark > 0f) Drawing(darkIllustration, DarkColors, Modifier.graphicsLayer { alpha = dark })
            }
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                modifier = Modifier.testTag("title"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(description, Modifier.testTag("description"))
        }
    }
}

/**
 * A drawing filling the illustration of a card, tagged for a test to find it: `drawing:feature_time`.
 *
 * @param name the name of a file of `src/brand`, without its extension.
 * @param colors the theme whose colors it is drawn in.
 */
@Composable
private fun BoxScope.Drawing(
    name: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(remember(name) { drawable(name) }),
        // told by the title below, so nothing to a screen reader
        contentDescription = null,
        modifier = modifier
            .matchParentSize()
            .background(colors.primaryContainer)
            .testTag("drawing:$name"),
        colorFilter = ColorFilter.tint(colors.onPrimaryContainer)
    )
}
