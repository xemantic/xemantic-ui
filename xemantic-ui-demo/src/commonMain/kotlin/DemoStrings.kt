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

/**
 * The texts of the demo itself, as an application keeps its own next to the ones of the modules:
 * what its sections and the screens of the components are called,
 * the former being also what the navigation leads to them with.
 * The texts explaining the modules on the screens are left in English.
 *
 * @param `There is nothing at` what is told where there is no screen,
 *   given where that is, each language putting it somewhere else.
 */
@Suppress("PropertyName")
internal class DemoStrings(
    val Home: String,
    val Components: String,
    val Time: String,
    val Navigation: String,
    val Theme: String,
    val `Not found`: String,
    val `There is nothing at`: (location: String) -> String
) {

    /** Required to generate: `translations` property. */
    companion object

}
