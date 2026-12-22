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

package com.xemantic.ui.filament

// the size of a view until the application gives it another: a resource of this module, next to the script in its own tests,
// and collected for the bundler of an application by the collectComponentStyles task of the com.xemantic.ui gradle plugin
@JsModule("./xemantic-ui/xemantic-ui-filament.css")
private external object FilamentStyleSheet

/** Brings the style sheet of a view: called by what adds one, as an import is generated only for what is referred to. */
@Suppress("UNUSED_EXPRESSION")
internal fun filamentStyles() {
    FilamentStyleSheet
}
