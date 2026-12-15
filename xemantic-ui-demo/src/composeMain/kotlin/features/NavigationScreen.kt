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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * xemantic-ui-navigation: what to look at, as the navigation itself is around the screen.
 */
@Composable
fun NavigationScreen() {
    Text(
        "The navigation of this demo is a single Navigation(viewModel, …) around the screens. " +
                "Change the width of the window to see both of its forms:"
    )
    Form(
        window = "Medium and large windows",
        navigation = "A navigation rail on the left, the active destination marked on it. " +
                "Its menu button expands it, showing the label of a destination next to its icon."
    )
    Form(
        window = "Small windows, narrower than 600 dp",
        navigation = "A top app bar with a menu button, opening a navigation drawer. " +
                "The drawer closes when a destination is chosen, with a tap next to it, or when swiped away."
    )
    Text(
        "The destinations, and which of them is the active one at a location, " +
                "are the same code as on the web, where the navigation is made of BeerCSS elements."
    )
}

@Composable
private fun Form(
    window: String,
    navigation: String
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(window, style = MaterialTheme.typography.titleMedium)
            Text(navigation)
        }
    }
}
