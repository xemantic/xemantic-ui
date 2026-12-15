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

package com.xemantic.ui.demo.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.REPOSITORY
import com.xemantic.ui.demo.Screen
import com.xemantic.ui.demo.common.LinkCard
import com.xemantic.ui.demo.common.Paragraph
import com.xemantic.ui.demo.description
import com.xemantic.ui.demo.title

/**
 * Where the demo starts, leading to the other sections.
 *
 * @param onLocation told the location of the section chosen.
 */
@Composable
fun HomeScreen(
    strings: DemoStrings,
    onLocation: (String) -> Unit
) {
    Paragraph(strings.`Introduction in Compose`)
    // the call to action: a button bigger than any other of the demo, opening the repository the way of the platform
    val uriHandler = LocalUriHandler.current
    Button(
        onClick = { uriHandler.openUri(REPOSITORY) },
        modifier = Modifier.heightIn(min = 56.dp).testTag("open-repository"),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp)
    ) {
        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text(strings.`Open on GitHub`, style = MaterialTheme.typography.titleMedium)
    }
    Screen.entries.filter { it != HOME }.forEach { screen ->
        LinkCard(screen.title(strings), screen.description(strings), screen.path, onLocation)
    }
}
