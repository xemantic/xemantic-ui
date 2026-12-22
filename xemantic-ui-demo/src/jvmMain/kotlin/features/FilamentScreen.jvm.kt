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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.Destination
import com.xemantic.ui.demo.features.filament.FeatureScene
import com.xemantic.ui.demo.features.filament.locomotiveScene
import com.xemantic.ui.demo.title
import com.xemantic.ui.filament.FilamentContent
import com.xemantic.ui.filament.FilamentView
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.compose.rememberFilamentEngine

@Composable
actual fun FilamentScreen(strings: DemoStrings) {
    Text(
        "The illustrations are 3D models, rendered by Google Filament, each in a FilamentView. " +
                "What it shows is a FilamentContent, common code: " +
                "the web variant of this demo renders the very same class with filamentView."
    )
    // a single one renders them all
    val engine = rememberFilamentEngine()
    BoxWithConstraints {
        // as the cards of the features are
        val columns = if (maxWidth < 600.dp) 1 else 2
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Destination.Feature.entries.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    row.forEach { feature ->
                        SceneCard(feature.title(strings), engine, Modifier.weight(1f)) { engine, scene ->
                            FeatureScene(feature, engine, scene)
                        }
                    }
                }
            }
            // as long as it is, it takes all the columns
            SceneCard(strings.Locomotive, engine, content = ::locomotiveScene)
        }
    }
}

@Composable
private fun SceneCard(
    title: String,
    engine: Engine,
    modifier: Modifier = Modifier,
    content: (engine: Engine, scene: Scene) -> FilamentContent
) {
    OutlinedCard(modifier) {
        FilamentView(
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            engine = engine,
            content = content
        )
        Text(
            text = title,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleMedium
        )
    }
}
