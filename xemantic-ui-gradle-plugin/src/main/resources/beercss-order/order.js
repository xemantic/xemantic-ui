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

const fs = require("fs");
const path = require("path");

// the tiers of BeerCSS, and the style sheets of the components after them
const COMPONENTS = "components";
const TIERS = ["settings", "helpers", "elements", COMPONENTS];

// a module of BeerCSS in its npm package, in any of its variants: elements/icon.css, elements/icon.scoped.min.css
const MODULE = /[\\/]beercss[\\/](?:dist|src)[\\/]cdn[\\/](settings|helpers|elements)[\\/]([A-Za-z0-9]+)(?:\.scoped)?(?:\.min)?\.css$/;

// the style sheet of a component, where the application has it: the xemantic-ui/<name>.css resource of its library
const COMPONENT = /[\\/]xemantic-ui[\\/]([A-Za-z0-9._-]+)\.css$/;

const IMPORT = /@import\s+["']\.\/(settings|helpers|elements)\/([A-Za-z0-9]+)\.css["']/g;

/**
 * The key of the module of BeerCSS a file is, like `elements/icon`, or `null` for any other file.
 */
function moduleKey(resourcePath) {
    const match = MODULE.exec(resourcePath);
    return match ? `${match[1]}/${match[2]}` : null;
}

/**
 * The key of the component a style sheet is of, like `components/xemantic-ui-tree`, or `null` for any other file:
 * the style sheet of a component is told by the `xemantic-ui` folder it is in.
 */
function componentKey(resourcePath) {
    const match = COMPONENT.exec(resourcePath);
    return match ? `${COMPONENTS}/${match[1]}` : null;
}

/**
 * The keys of the modules a style sheet imports, in the order it imports them:
 * the one of `src/cdn/beer.css`, the style sheet BeerCSS is whole in.
 */
function parseOrder(css) {
    return [...css.matchAll(IMPORT)].map(match => `${match[1]}/${match[2]}`);
}

/**
 * The order BeerCSS has its modules in, read from the `beercss` npm package found from the folder given:
 * not always the one of the alphabet (`table` is before `tab`), and the one of the version installed.
 */
function canonicalOrder(context) {
    const beercss = path.dirname(require.resolve("beercss/package.json", { paths: [context] }));
    return parseOrder(fs.readFileSync(path.join(beercss, "src", "cdn", "beer.css"), "utf8"));
}

/**
 * Where a module stands: its tier, then its place in the order given.
 * A whole tier (`settings/all`) leads its tier, and a module the order does not know comes last in its tier.
 * The components come after the modules, all at the same place: BeerCSS has no order for them.
 */
function rank(key, order) {
    const [tier, name] = key.split("/");
    if (tier === COMPONENTS) return [TIERS.indexOf(tier), 0];
    const index = order.indexOf(key);
    return [
        TIERS.indexOf(tier),
        name === "all" ? -1 : index < 0 ? Number.MAX_SAFE_INTEGER : index
    ];
}

const isComponent = key => key.startsWith(`${COMPONENTS}/`);

/**
 * Compares two modules by where they stand in the order given, and by their names when it knows neither.
 * Two components are equal, so a stable sort keeps them in the order they were imported in:
 * a component made of another one imports it before its own style sheet is evaluated.
 */
function compare(a, b, order) {
    const [tierA, indexA] = rank(a, order);
    const [tierB, indexB] = rank(b, order);
    if (isComponent(a) && isComponent(b)) return 0;
    return tierA - tierB || indexA - indexB || (a < b ? -1 : a > b ? 1 : 0);
}

/**
 * Whether a module is one the order given knows, a whole tier included. A component is not for the order to know.
 */
function isKnown(key, order) {
    return isComponent(key) || key.endsWith("/all") || order.includes(key);
}

module.exports = { moduleKey, componentKey, parseOrder, canonicalOrder, compare, isKnown };
