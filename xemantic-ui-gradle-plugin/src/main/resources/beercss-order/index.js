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

const { canonicalOrder, compare, isKnown } = require("./order");

const NAME = "BeerCssOrderPlugin";

// to be changed together with the marks of loader.js
const BLOCK = /\/\*beercss-order:begin ([a-z]+\/[A-Za-z0-9._-]+)\*\/([\s\S]*?)\/\*beercss-order:end \1\*\//g;
const MARK = /\/\*beercss-order:(?:begin|end) [^*]*\*\//;
// a module of BeerCSS, not the style sheet of a component
const BEERCSS = /\/\*beercss-order:begin (?:settings|helpers|elements)\//;
// what has to lead a style sheet, or is of no matter where: the statements of @charset, @import and @layer, and the comments
const LEAD = /^(?:\s+|\/\*[\s\S]*?\*\/|@(?:charset|import|layer)\b[^;{]*;)*/;

const isCssLoader = use => /(?:^|[\\/])css-loader(?:$|[\\/])/.test(typeof use === "string" ? use : (use && use.loader) || "");

/**
 * Whether a webpack configuration bundles style sheets: it has a rule of the `css-loader`, like the `cssSupport` of Kotlin adds.
 * Where it does not, there is nothing to [install](BeerCssOrderPlugin.install) the plugin for.
 */
function bundlesStyleSheets(config) {
    const visit = rules => (rules || []).some(rule =>
        rule && typeof rule === "object" &&
        (visit(rule.oneOf) || visit(rule.rules) || (Array.isArray(rule.use) && rule.use.some(isCssLoader)))
    );
    return visit(config.module && config.module.rules);
}

/**
 * Where the parts of a bundled style sheet go, for its modules of BeerCSS to be in the order given:
 * the modules come first, sorted, then the style sheets of the components, in the order they were imported in,
 * both without their marks, and all the rest, the styles of the application, keeps its order after them.
 * A script cannot tell where the style sheet it imports is bundled, while a component is written to win against BeerCSS,
 * and the application against both: of two rules as specific as each other the later one wins.
 * Only what has to lead a style sheet stays in front: the statements of `@charset`, `@import` and `@layer`.
 * A module bundled twice is kept once.
 *
 * @returns `null` for a style sheet without a module of BeerCSS, or
 *   `pieces`, the `[start, end)` ranges of the style sheet in their new order,
 *   `keys`, the modules in their new order, and `unknown`, the ones of them the order does not know.
 * @throws when a mark is left over: something altered the style sheet, and the order cannot be told.
 */
function plan(css, order) {
    const blocks = [];
    const rest = [];
    let end = 0;
    for (const match of css.matchAll(BLOCK)) {
        rest.push([end, match.index]);
        const start = match.index + match[0].indexOf("*/") + 2;
        blocks.push({ key: match[1], range: [start, start + match[2].length], content: match[2] });
        end = match.index + match[0].length;
    }
    if (blocks.length === 0 && !MARK.test(css)) return null;
    rest.push([end, css.length]);
    for (const [from, to] of rest) {
        const mark = MARK.exec(css.slice(from, to));
        if (mark) {
            throw new Error(`${NAME}: a mark of a module of BeerCSS without its other end: ${mark[0]}`);
        }
    }
    const seen = new Set();
    const modules = blocks
        .filter(block => {
            const id = `${block.key}\n${block.content}`;
            return !seen.has(id) && seen.add(id);
        })
        // stable: what is the same module twice, in two variants, stays in the order it was imported in
        .sort((a, b) => compare(a.key, b.key, order));
    const keys = modules.map(block => block.key);
    const [from, to] = rest[0];
    const lead = from + LEAD.exec(css.slice(from, to))[0].length;
    return {
        pieces: [[from, lead], ...modules.map(block => block.range), [lead, to], ...rest.slice(1)]
            .filter(([from, to]) => to > from),
        keys,
        unknown: [...new Set(keys.filter(key => !isKnown(key, order)))]
    };
}

/**
 * The style sheet given with its modules of BeerCSS in the order given, see [plan].
 */
function sort(css, order) {
    const planned = plan(css, order);
    return planned ? planned.pieces.map(([from, to]) => css.slice(from, to)).join("") : css;
}

/**
 * Puts the modules of BeerCSS of each bundled style sheet into the order BeerCSS has them in,
 * whatever order the script imports them in: there are no layers in BeerCSS, so the order of its modules is its cascade.
 * The style sheets of the components follow them, and the ones of the application come last, see [plan].
 *
 * The modules and the components are the ones marked by the loader of this package, see [install].
 */
class BeerCssOrderPlugin {

    /**
     * @param options `order`: the keys of the modules in their order, like `elements/icon`,
     *   instead of the one read from the `beercss` npm package.
     */
    constructor(options = {}) {
        this.order = options.order;
    }

    apply(compiler) {
        const { Compilation, WebpackError, sources } = compiler.webpack;
        compiler.hooks.thisCompilation.tap(NAME, compilation => {
            compilation.hooks.processAssets.tap(
                // once the style sheets are extracted, before a minifier takes the marks away and merges the rules of the modules
                { name: NAME, stage: Compilation.PROCESS_ASSETS_STAGE_OPTIMIZE },
                assets => {
                    // read only once a module of BeerCSS is found: an application without it has no such npm package
                    let order = this.order;
                    const sorted = [];
                    for (const name of Object.keys(assets)) {
                        if (!/\.css(?:$|\?)/i.test(name)) continue;
                        const source = assets[name];
                        const css = source.source().toString();
                        if (!MARK.test(css)) continue;
                        if (BEERCSS.test(css)) order = order || canonicalOrder(compiler.context);
                        const planned = plan(css, order || []);
                        if (!planned) continue;
                        sorted.push(name);
                        for (const key of planned.unknown) {
                            compilation.warnings.push(new WebpackError(
                                `${NAME}: ${key} is not a module BeerCSS has an order for, it comes last among the ${key.split("/")[0]}`
                            ));
                        }
                        // each piece is the whole style sheet with the rest cut away, so it keeps its source map
                        const length = css.length;
                        compilation.updateAsset(name, new sources.ConcatSource(
                            ...planned.pieces.map(([from, to]) => {
                                const piece = new sources.ReplaceSource(source);
                                if (from > 0) piece.replace(0, from - 1, "");
                                if (to < length) piece.replace(to, length - 1, "");
                                return piece;
                            })
                        ));
                    }
                    if (sorted.length > 1) {
                        compilation.warnings.push(new WebpackError(
                            `${NAME}: the modules of BeerCSS are in more than one style sheet (${sorted.join(", ")}), ` +
                            "each is in order on its own, but not across them"
                        ));
                    }
                }
            );
        });
    }

    /**
     * Sets a webpack configuration up: the loader marking the modules of BeerCSS is added to each rule of the `css-loader`,
     * also for what a style sheet imports, and the plugin is added.
     *
     * @throws when there is no rule of the `css-loader`: nothing bundles the style sheets, like the `cssSupport` of Kotlin does.
     */
    static install(config, options) {
        const loader = require.resolve("./loader");
        let installed = false;
        const visit = rules => {
            for (const rule of rules || []) {
                if (!rule || typeof rule !== "object") continue;
                visit(rule.oneOf);
                visit(rule.rules);
                if (!Array.isArray(rule.use)) continue;
                const index = rule.use.findIndex(isCssLoader);
                if (index < 0) continue;
                const cssLoader = typeof rule.use[index] === "string" ? { loader: rule.use[index] } : rule.use[index];
                cssLoader.options = cssLoader.options || {};
                // the loaders after the css-loader, also run for what a style sheet imports
                cssLoader.options.importLoaders = (cssLoader.options.importLoaders || 0) + 1;
                // right after it, so the first to run: the loaders run from the last one
                rule.use.splice(index, 1, cssLoader, { loader });
                installed = true;
            }
        };
        visit(config.module && config.module.rules);
        if (!installed) {
            throw new Error(`${NAME}: no rule of the css-loader to add the loader to, is the cssSupport enabled?`);
        }
        config.plugins = config.plugins || [];
        config.plugins.push(new BeerCssOrderPlugin(options));
        return config;
    }

}

/**
 * Adds style sheets to a webpack configuration, as if the script imported them: ones no script can import,
 * like the font of the icons, generated for the application. Each is put in front of what an entry starts with,
 * the script staying the last, the one whose exports are the ones of the bundle.
 */
function addStyleSheets(config, styleSheets) {
    if (styleSheets.length === 0 || !config.entry || typeof config.entry !== "object") return config;
    for (const name of Object.keys(config.entry)) {
        const entry = config.entry[name];
        config.entry[name] = [...styleSheets, ...(Array.isArray(entry) ? entry : [entry])];
    }
    return config;
}

/**
 * Has the style sheets of a production bundle minified, with the `css-minimizer-webpack-plugin` the `load` function returns:
 * it is required by the config file, which finds the npm packages of the application, as a script from here does not.
 * The minimizer is added to the ones there are, or to the ones of webpack itself (`"..."`), minifying the script,
 * and not at all when the application has set one up already.
 */
function minifyStyleSheets(config, load) {
    if (config.mode !== "production") return config;
    const minimizer = (config.optimization && config.optimization.minimizer) || ["..."];
    const isCssMinimizer = plugin => Boolean(plugin && plugin.constructor && plugin.constructor.name === "CssMinimizerPlugin");
    if (minimizer.some(isCssMinimizer)) return config;
    const CssMinimizerPlugin = load();
    config.optimization = config.optimization || {};
    config.optimization.minimizer = [...minimizer, new CssMinimizerPlugin()];
    return config;
}

module.exports = BeerCssOrderPlugin;
module.exports.BeerCssOrderPlugin = BeerCssOrderPlugin;
module.exports.install = BeerCssOrderPlugin.install;
module.exports.addStyleSheets = addStyleSheets;
module.exports.bundlesStyleSheets = bundlesStyleSheets;
module.exports.minifyStyleSheets = minifyStyleSheets;
module.exports.plan = plan;
module.exports.sort = sort;
