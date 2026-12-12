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
package com.xemantic.ui.theme

@Suppress("PropertyName")
public class ThemeStrings(
    public val `Switch to light mode`: String,
    public val `Switch to dark mode`: String,
    public val `Light mode`: String,
    public val `Dark mode`: String
) {

    public fun label(theme: Theme): String = when (theme) {
        LIGHT -> `Light mode`
        DARK -> `Dark mode`
    }

    public fun switchTo(theme: Theme): String = when (theme) {
        LIGHT -> `Switch to light mode`
        DARK -> `Switch to dark mode`
    }

    /** Required to generate: `translations` property. */
    public companion object

}
