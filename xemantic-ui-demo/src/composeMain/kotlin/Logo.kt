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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.xemantic.ui.demo.common.drawable
import org.jetbrains.compose.resources.painterResource

/**
 * The logo of xemantic-ui, in the color of the content around it, so in the one of each theme.
 */
@Composable
fun Logo(modifier: Modifier = Modifier) {
    Image(
        // src/brand/logo.svg
        painter = painterResource(remember { drawable("logo") }),
        contentDescription = "xemantic-ui demo",
        // as high as the capitals of a title, and as wide as the drawing is to that
        modifier = modifier.height(20.dp).testTag("logo"),
        colorFilter = ColorFilter.tint(LocalContentColor.current)
    )
}
