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

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xemantic.ui.navigation.Destination
import com.xemantic.ui.navigation.Navigation

/**
 * The demo made of Compose components: the same screens as on the web, at the same locations.
 */
@Composable
fun App() {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    ) {
        Surface(Modifier.fillMaxSize()) {

            // where the user is: there is no address bar here, and no router, the state is all there is
            var location by rememberSaveable { mutableStateOf(Screen.TIME.destination.href) }
            val screen = Screen.at(location)

            // xemantic-ui-navigation: the rail, or the menu button and the drawer, around the screen
            Navigation(
                destinations = Screen.destinations,
                current = location,
                onDestination = { location = it.href },
                icon = { DestinationIcon(it) },
                brand = { Text("xemantic-ui") }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .widthIn(max = 840.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(screen.title, style = MaterialTheme.typography.headlineMedium)
                    when (screen) {
                        Screen.TIME -> TimeScreen()
                        Screen.NAVIGATION -> NavigationScreen()
                        Screen.BUILD -> BuildScreen()
                        null -> Text("There is nothing at $location.")
                    }
                }
            }

        }
    }
}

/**
 * A destination names a Material Symbols icon, which is a font on the web.
 * Here the closest of the icons coming with Compose is drawn for it.
 */
@Composable
private fun DestinationIcon(destination: Destination) {
    Icon(
        imageVector = when (destination.icon) {
            "schedule" -> Icons.Default.DateRange
            "explore" -> Icons.Default.Place
            else -> Icons.Default.Build
        },
        contentDescription = null
    )
}
