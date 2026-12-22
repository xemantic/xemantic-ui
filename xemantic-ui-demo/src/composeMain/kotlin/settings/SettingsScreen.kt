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

package com.xemantic.ui.demo.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.DemoStrings
import com.xemantic.ui.demo.LanguageViewModel
import com.xemantic.ui.demo.languageName

/**
 * What the user sets the demo to: the language it is shown in, one of the ones it is translated to.
 *
 * @param languageViewModel the language of the demo, which a radio button changes:
 *   what shows the demo starts it again in the one chosen, see `App`.
 */
@Composable
fun SettingsScreen(
    strings: DemoStrings,
    languageViewModel: LanguageViewModel
) {
    val chosen by languageViewModel.language.collectAsState()
    Text(strings.Language, Modifier.testTag("language"), style = MaterialTheme.typography.titleMedium)
    Column(Modifier.selectableGroup()) {
        languageViewModel.languages.forEach { language ->
            // the whole row is the radio button, as Material 3 wants it: the circle alone is too small to hit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .selectable(
                        selected = language == chosen,
                        role = Role.RadioButton,
                        onClick = { languageViewModel.choose(language) }
                    )
                    .testTag("language:$language"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = language == chosen, onClick = null)
                Text(languageName(language), Modifier.padding(start = 16.dp))
            }
        }
    }
}
