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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.demo.description
import com.xemantic.ui.demo.title
import com.xemantic.ui.theme.Theme

/**
 * The features shown here: all but BeerCSS, which only the web demo is made of.
 */
internal val ComposeFeatures: List<Destination.Feature> = Destination.Feature.entries - Destination.Feature.BEERCSS

/**
 * The features, a card each, leading to its screen: one below another where the screen is narrow,
 * and two next to each other where it is wider.
 *
 * @param theme the theme the application is shown in.
 * @param onDestination told the feature chosen.
 */
@Composable
fun FeaturesScreen(
    strings: DemoStrings,
    theme: Theme,
    onDestination: (Destination) -> Unit
) {
    // the drawing of the theme goes to the one of the theme switched to at the pace the colors do, in `App`
    val dark by animateFloatAsState(
        targetValue = if (theme == Theme.DARK) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()
    )
    // told how wide the screen is, not the window: the rail of a wider window takes some of it
    BoxWithConstraints {
        // a medium window of Material 3 starts at 600 dp, where the web variant has two columns as well
        val columns = if (maxWidth < 600.dp) 1 else 2
        // no lazy grid: the screen it is on scrolls, and the features are few
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ComposeFeatures.chunked(columns).forEach { row ->
                // the cards of a row are as high as the highest of them
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    row.forEach { feature ->
                        FeatureCard(
                            title = feature.title(strings),
                            description = feature.description(strings),
                            // src/brand/feature_….svg
                            illustration = "feature_${feature.name.lowercase()}",
                            // the one of the theme has a light and a dark half: cut out of the light color of the dark theme
                            // it is drawn in the negative, the sun staying dark on its light half, and the moon light on its dark half
                            darkIllustration = if (feature == Destination.Feature.THEME) "feature_theme_dark" else null,
                            dark = dark.coerceIn(0f, 1f),
                            feature = feature,
                            onDestination = onDestination,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    // a row with fewer features than columns: its cards are as wide as the ones above
                    repeat(columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
