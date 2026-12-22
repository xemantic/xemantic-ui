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

import androidx.compose.runtime.Composable
import com.xemantic.ui.demo.DemoStrings

/**
 * xemantic-ui-filament: an illustration of each feature, a scene of common code,
 * on the desktop: a library the scenes are made with is not published for the targets of Apple.
 */
@Composable
expect fun FilamentScreen(strings: DemoStrings)
