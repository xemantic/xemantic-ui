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

"use strict";

const { moduleKey, componentKey } = require("./order");

/**
 * Marks where a module of BeerCSS, or the style sheet of a component, begins and ends,
 * for the plugin to find it in the bundled style sheet.
 * Any other style sheet, the ones of the application, is passed through as it is.
 *
 * The marks are plain comments, not the ones a minifier keeps: nothing of them is left where the plugin does not run.
 */
module.exports = function beerCssOrderLoader(source) {
    const key = moduleKey(this.resourcePath) || componentKey(this.resourcePath);
    return key
        ? `/*beercss-order:begin ${key}*/\n${source}\n/*beercss-order:end ${key}*/\n`
        : source;
};
