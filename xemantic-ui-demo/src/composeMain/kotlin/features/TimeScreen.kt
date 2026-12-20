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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.features.time.timeExamples
import com.xemantic.ui.time.Time
import com.xemantic.ui.time.toLocalDateTime
import com.xemantic.ui.time.toLocalTime
import kotlin.time.Clock

/**
 * xemantic-ui-time: the same instants, told in each of the ways the module offers.
 */
@Composable
fun TimeScreen() {
    val now = remember { Clock.System.now() }
    Text(
        "Each instant is told by Time(instant), in the time zone of this device, " +
                "in each of the ways the module offers. " +
                "The labels are worked out by the same code as on the web."
    )
    timeExamples(now).forEach { [label, instant] ->
        OutlinedCard(Modifier.fillMaxWidth().testTag("example:$label")) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Told("toLocalDay()") { Time(instant) }
                Told("toLocalTime()") { Time(instant, text = instant.toLocalTime()) }
                Told("toLocalDateTime()") { Time(instant, text = instant.toLocalDateTime()) }
            }
        }
    }
}

/**
 * A way of telling an instant, named by the function working out the label.
 */
@Composable
private fun Told(
    function: String,
    time: @Composable () -> Unit
) {
    Column {
        Text(
            text = function,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        time()
    }
}
