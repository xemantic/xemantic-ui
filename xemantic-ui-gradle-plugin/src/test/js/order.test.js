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

const test = require("node:test");
const assert = require("node:assert/strict");
const { moduleKey, componentKey, parseOrder, compare } = require("../../main/resources/beercss-order/order");
const { BeerCssOrderPlugin, sort, install, addStyleSheets, bundlesStyleSheets, minifyStyleSheets } = require("../../main/resources/beercss-order/index");
const loader = require("../../main/resources/beercss-order/loader");

const order = parseOrder(`
@import "./settings/dark.css";
@import "./settings/theme.css";
/* begin scoped */
@import "./helpers/elevate.css";
@import "./helpers/form.css";
@import "./elements/button.css";
@import "./elements/icon.css";
@import "./elements/shape.css";
@import "./elements/selection.css";
@import "./elements/table.css";
@import "./elements/tab.css";
`);

const block = (key, css = `.${key.replace("/", "-")}{}`) => `/*beercss-order:begin ${key}*/\n${css}\n/*beercss-order:end ${key}*/\n`;

test("should tell the module of BeerCSS a file is, in any of its variants", () => {
    // when, then
    assert.equal(moduleKey("/app/node_modules/beercss/dist/cdn/elements/icon.css"), "elements/icon");
    assert.equal(moduleKey("/app/node_modules/beercss/dist/cdn/elements/icon.min.css"), "elements/icon");
    assert.equal(moduleKey("/app/node_modules/beercss/dist/cdn/elements/mainLayout.scoped.min.css"), "elements/mainLayout");
    assert.equal(moduleKey("C:\\app\\node_modules\\beercss\\src\\cdn\\settings\\all.css"), "settings/all");
});

test("should tell no module for a file which is not one of BeerCSS", () => {
    // when, then
    assert.equal(moduleKey("/app/kotlin/css/app.css"), null);
    assert.equal(moduleKey("/app/node_modules/beercss/dist/cdn/beer.min.css"), null);
    assert.equal(moduleKey("/app/node_modules/other/dist/cdn/elements/icon.css"), null);
});

test("should tell the component a style sheet is of, by the xemantic-ui folder it is in", () => {
    // when, then
    assert.equal(componentKey("/app/kotlin/xemantic-ui/xemantic-ui-tree.css"), "components/xemantic-ui-tree");
    assert.equal(componentKey("C:\\app\\kotlin\\xemantic-ui\\xemantic-ui-tree.min.css"), "components/xemantic-ui-tree.min");
});

test("should tell no component for a style sheet of the application", () => {
    // when, then
    assert.equal(componentKey("/app/kotlin/css/app.css"), null);
    assert.equal(componentKey("/app/kotlin/xemantic-ui/css/app.css"), null);
    assert.equal(componentKey("/app/node_modules/beercss/dist/cdn/elements/icon.css"), null);
});

test("should read the order of the modules from the style sheet importing them", () => {
    // when, then
    assert.deepEqual(order.slice(0, 4), ["settings/dark", "settings/theme", "helpers/elevate", "helpers/form"]);
});

test("should order the modules as BeerCSS does, not by the alphabet", () => {
    // given
    const modules = ["elements/tab", "elements/selection", "elements/table", "elements/shape"];

    // when
    modules.sort((a, b) => compare(a, b, order));

    // then
    assert.deepEqual(modules, ["elements/shape", "elements/selection", "elements/table", "elements/tab"]);
});

test("should order the tiers as settings, helpers and elements, a whole tier first, an unknown module last in its tier", () => {
    // given
    const modules = ["elements/zebra", "elements/button", "helpers/unknown", "helpers/form", "settings/theme", "settings/all", "elements/alpha"];

    // when
    modules.sort((a, b) => compare(a, b, order));

    // then
    assert.deepEqual(
        modules,
        ["settings/all", "settings/theme", "helpers/form", "helpers/unknown", "elements/button", "elements/alpha", "elements/zebra"]
    );
});

test("should mark a module of BeerCSS and pass any other style sheet through", () => {
    // when
    const marked = loader.call({ resourcePath: "/app/node_modules/beercss/dist/cdn/elements/icon.min.css" }, "i{}");
    const passed = loader.call({ resourcePath: "/app/kotlin/css/app.css" }, ".demo{}");

    // then
    assert.equal(marked, "/*beercss-order:begin elements/icon*/\ni{}\n/*beercss-order:end elements/icon*/\n");
    assert.equal(passed, ".demo{}");
});

test("should mark the style sheet of a component", () => {
    // when
    const marked = loader.call({ resourcePath: "/app/kotlin/xemantic-ui/xemantic-ui-tree.css" }, ".x-ui-tree-node{}");

    // then
    assert.equal(
        marked,
        "/*beercss-order:begin components/xemantic-ui-tree*/\n.x-ui-tree-node{}\n/*beercss-order:end components/xemantic-ui-tree*/\n"
    );
});

test("should put the modules first, sorted, without the marks, keeping the rest in its order after them", () => {
    // given
    const css = ".before{}\n" +
        block("elements/icon") +
        block("settings/theme") +
        ".between{}\n" +
        block("elements/button") +
        block("helpers/form") +
        ".after{}\n";

    // when
    const sorted = sort(css, order);

    // then
    assert.deepEqual(
        sorted.split("\n").filter(line => line !== ""),
        [".settings-theme{}", ".helpers-form{}", ".elements-button{}", ".elements-icon{}", ".before{}", ".between{}", ".after{}"]
    );
});

test("should put the components after the modules, in the order they were imported in, and the application last", () => {
    // given
    const css = ".app-before{}\n" +
        block("components/xemantic-ui-tree") +
        block("elements/icon") +
        ".app-between{}\n" +
        block("components/xemantic-ui-navigation") +
        block("settings/theme") +
        ".app-after{}\n";

    // when
    const sorted = sort(css, order);

    // then
    assert.deepEqual(
        sorted.split("\n").filter(line => line !== ""),
        [
            ".settings-theme{}",
            ".elements-icon{}",
            ".components-xemantic-ui-tree{}",
            ".components-xemantic-ui-navigation{}",
            ".app-before{}",
            ".app-between{}",
            ".app-after{}"
        ]
    );
});

test("should keep what has to lead a style sheet in front of the modules", () => {
    // given
    const css = '@charset "utf-8";\n' +
        "/* a comment */\n" +
        '@import url("https://example.com/font.css");\n' +
        "@layer base, components;\n" +
        "@layer base {\n" +
        ".before{}\n" +
        "}\n" +
        block("elements/icon") +
        block("settings/theme");

    // when
    const sorted = sort(css, order);

    // then
    assert.deepEqual(
        sorted.split("\n").filter(line => line !== ""),
        [
            '@charset "utf-8";',
            "/* a comment */",
            '@import url("https://example.com/font.css");',
            "@layer base, components;",
            ".settings-theme{}",
            ".elements-icon{}",
            "@layer base {",
            ".before{}",
            "}"
        ]
    );
});

test("should keep a module bundled twice only once", () => {
    // given
    const css = block("elements/icon") + block("elements/button") + block("elements/icon");

    // when
    const sorted = sort(css, order);

    // then
    assert.deepEqual(sorted.split("\n").filter(line => line !== ""), [".elements-button{}", ".elements-icon{}"]);
});

test("should keep both variants of a module, in the order they were imported in", () => {
    // given
    const css = block("elements/icon", ".second{}") + block("elements/button") + block("elements/icon", ".first{}");

    // when
    const sorted = sort(css, order);

    // then
    assert.deepEqual(sorted.split("\n").filter(line => line !== ""), [".elements-button{}", ".second{}", ".first{}"]);
});

test("should leave a style sheet without a module of BeerCSS as it is", () => {
    // given
    const css = ".a{}\n/* a comment */\n.b{}\n";

    // when, then
    assert.equal(sort(css, order), css);
});

test("should fail when a mark is left without its other end", () => {
    // given
    const css = block("elements/icon") + "/*beercss-order:begin elements/button*/\n.button{}\n";

    // when, then
    assert.throws(() => sort(css, order), /without its other end/);
});

test("should add the loader after the css-loader, also for what a style sheet imports, and the plugin", () => {
    // given
    const config = {
        module: {
            rules: [
                { test: /\.js$/, use: ["source-map-loader"] },
                { test: /\.css$/, use: [{ loader: "extract" }, { loader: "css-loader", options: {} }] }
            ]
        },
        plugins: []
    };

    // when
    install(config);

    // then
    const use = config.module.rules[1].use;
    assert.equal(use.length, 3);
    assert.deepEqual(use[1], { loader: "css-loader", options: { importLoaders: 1 } });
    assert.equal(use[2].loader, require.resolve("../../main/resources/beercss-order/loader"));
    assert.equal(config.plugins.length, 1);
    assert.deepEqual(config.module.rules[0].use, ["source-map-loader"]);
});

test("should fail to install without a rule of the css-loader", () => {
    // given
    const config = { module: { rules: [{ test: /\.js$/, use: ["source-map-loader"] }] } };

    // when, then
    assert.throws(() => install(config), /cssSupport/);
});

test("should tell whether a configuration bundles style sheets, by its rules of the css-loader", () => {
    // when, then
    assert.equal(bundlesStyleSheets({ module: { rules: [{ test: /\.css$/, use: [{ loader: "/tooling/node_modules/css-loader/dist/cjs.js" }] }] } }), true);
    assert.equal(bundlesStyleSheets({ module: { rules: [{ oneOf: [{ test: /\.css$/, use: ["style-loader", "css-loader"] }] }] } }), true);
    assert.equal(bundlesStyleSheets({ module: { rules: [{ test: /\.js$/, use: ["source-map-loader"] }] } }), false);
    assert.equal(bundlesStyleSheets({}), false);
});

test("should put a style sheet in front of what each entry starts with, the script staying the last", () => {
    // given
    const config = { entry: { main: ["/app/kotlin/app.mjs"], other: "/app/kotlin/other.mjs" } };

    // when
    addStyleSheets(config, ["/app/build/icons.css", "/app/build/more.css"]);

    // then
    assert.deepEqual(config.entry, {
        main: ["/app/build/icons.css", "/app/build/more.css", "/app/kotlin/app.mjs"],
        other: ["/app/build/icons.css", "/app/build/more.css", "/app/kotlin/other.mjs"]
    });
});

class CssMinimizerPlugin {}

test("should minify the style sheets of a production bundle, next to what webpack minifies the script with", () => {
    // given
    const config = { mode: "production" };

    // when
    minifyStyleSheets(config, () => CssMinimizerPlugin);

    // then
    assert.equal(config.optimization.minimizer.length, 2);
    // the minimizers of webpack itself, which a list given replaces otherwise
    assert.equal(config.optimization.minimizer[0], "...");
    assert.ok(config.optimization.minimizer[1] instanceof CssMinimizerPlugin);
});

test("should keep the minimizers an application has set up", () => {
    // given
    const terser = { name: "terser" };
    const config = { mode: "production", optimization: { minimize: true, minimizer: [terser] } };

    // when
    minifyStyleSheets(config, () => CssMinimizerPlugin);

    // then
    assert.equal(config.optimization.minimize, true);
    assert.equal(config.optimization.minimizer.length, 2);
    assert.equal(config.optimization.minimizer[0], terser);
    assert.ok(config.optimization.minimizer[1] instanceof CssMinimizerPlugin);
});

test("should not minify the style sheets twice when the application does it already", () => {
    // given
    const own = new CssMinimizerPlugin();
    const config = { mode: "production", optimization: { minimizer: ["...", own] } };

    // when
    minifyStyleSheets(config, () => { throw new Error("not to be loaded"); });

    // then
    assert.deepEqual(config.optimization.minimizer, ["...", own]);
});

test("should leave a development bundle as it is, not loading the minimizer", () => {
    // given
    const config = { mode: "development" };

    // when
    minifyStyleSheets(config, () => { throw new Error("not to be loaded"); });

    // then
    assert.deepEqual(config, { mode: "development" });
});

test("should put the components of an application without BeerCSS first, not looking for its npm package", () => {
    // given
    let processAssets;
    const updated = {};
    const compilation = {
        hooks: { processAssets: { tap: (options, callback) => { processAssets = callback; } } },
        warnings: [],
        updateAsset: (name, source) => { updated[name] = source.source(); }
    };
    const compiler = {
        // no beercss npm package to be found from here
        context: __dirname,
        webpack: {
            Compilation: { PROCESS_ASSETS_STAGE_OPTIMIZE: 100 },
            WebpackError: Error,
            // what the plugin needs of the sources of webpack: a part of a source cut away, and sources joined
            sources: {
                ReplaceSource: class {
                    constructor(source) { this.text = source.source(); this.cuts = []; }
                    replace(from, to) { this.cuts.push([from, to]); }
                    source() {
                        return [...this.text].filter((char, index) => !this.cuts.some(([from, to]) => index >= from && index <= to)).join("");
                    }
                },
                ConcatSource: class {
                    constructor(...parts) { this.parts = parts; }
                    source() { return this.parts.map(part => part.source()).join(""); }
                }
            }
        },
        hooks: { thisCompilation: { tap: (name, callback) => callback(compilation) } }
    };
    new BeerCssOrderPlugin().apply(compiler);

    // when
    processAssets({ "main.css": { source: () => ".app{}\n" + block("components/xemantic-ui-tree") } });

    // then
    assert.deepEqual(updated["main.css"].split("\n").filter(line => line !== ""), [".components-xemantic-ui-tree{}", ".app{}"]);
    assert.deepEqual(compilation.warnings, []);
});

test("should leave the style sheets of an application without BeerCSS as they are, not looking for its npm package", () => {
    // given
    let processAssets;
    const compilation = {
        hooks: { processAssets: { tap: (options, callback) => { processAssets = callback; } } },
        warnings: [],
        updateAsset: name => assert.fail(`${name} was updated`)
    };
    const compiler = {
        // no beercss npm package to be found from here
        context: __dirname,
        webpack: { Compilation: { PROCESS_ASSETS_STAGE_OPTIMIZE: 100 }, WebpackError: Error, sources: {} },
        hooks: { thisCompilation: { tap: (name, callback) => callback(compilation) } }
    };
    new BeerCssOrderPlugin().apply(compiler);

    // when
    processAssets({
        "app.css": { source: () => ".app{}\n" },
        "app.js": { source: () => "/*beercss-order:begin elements/icon*/" }
    });

    // then
    assert.deepEqual(compilation.warnings, []);
});
