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

package com.xemantic.ui.time

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import kotlin.time.Instant

/**
 * Tells the [instant] as the [text],
 * which is how it reads best where it stands, in the time zone of the device.
 *
 * A test finds it by its tag, `x-ui-time`, unless the [modifier] gives it another one.
 *
 * @param instant the instant to tell.
 * @param modifier the modifier of the text.
 * @param text how the instant is told to the reader, see [toLocalDay], [toLocalTime] and [toLocalDateTime].
 * @param style the style of the text.
 */
@Composable
public fun Time(
    instant: Instant,
    modifier: Modifier = Modifier,
    text: String = instant.toLocalDay(),
    style: TextStyle = LocalTextStyle.current
) {
    Text(
        text = text,
        modifier = modifier.testTag("x-ui-time"),
        style = style
    )
}
