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

package com.xemantic.ui.beercss

@JsModule("beercss/dist/cdn/settings/dark.min.css")
private external object SettingsDark

@JsModule("beercss/dist/cdn/settings/global.min.css")
private external object SettingsGlobal

@JsModule("beercss/dist/cdn/settings/light.min.css")
private external object SettingsLight

@JsModule("beercss/dist/cdn/settings/reset.min.css")
private external object SettingsReset

@JsModule("beercss/dist/cdn/settings/theme.min.css")
private external object SettingsTheme

/**
 * Brings the settings of [BeerCSS](https://www.beercss.com/) into the style sheet of the application,
 * from the `beercss` npm package this module depends on: what every other module of BeerCSS is written on.
 *
 * | Settings | What they are                                                                   |
 * |----------|---------------------------------------------------------------------------------|
 * | `global` | the measures, like `--size` and `--speed1`, and the fonts, like `--font-icon`   |
 * | `light`  | the colors of the light theme, like `--primary`, also when no theme is chosen   |
 * | `dark`   | the colors of the dark theme, of a `body` of the `dark` class                   |
 * | `reset`  | what all the elements start from                                                |
 * | `theme`  | the classes of the colors, like `primary` or `transparent`                      |
 *
 * All of them, as BeerCSS wants it, never some, but `settings/font`: it refers to the whole icon fonts,
 * which a font of only the icons in use stands for, see the `GenerateMaterialSymbols` task of the `com.xemantic.ui` gradle plugin.
 *
 * It is called by what adds a web component, next to the modules the component is made of, and by an application
 * using BeerCSS on its own:
 *
 * ```kotlin
 * @JsModule("beercss/dist/cdn/elements/icon.min.css")
 * private external object ElementsIcon
 *
 * internal fun iconStyles() {
 *     beerCssSettings()
 *     ElementsIcon
 * }
 * ```
 *
 * Each is an import of the script, which a bundler like webpack follows. An import is generated only for what is referred to,
 * so they are referred to here: what the application does not call brings no style sheet,
 * and a style sheet imported by many is bundled once.
 * Each is an `external object`, which becomes `import * as`: an `external val` becomes a default import,
 * which a style sheet does not have.
 *
 * The bundler has the style sheets in the order they are imported in, which is not the one of BeerCSS, and its cascade:
 * the `beercss-order` plugin of webpack, set up by the `com.xemantic.ui` gradle plugin, puts them back in order.
 */
@Suppress("UNUSED_EXPRESSION")
public fun beerCssSettings() {
    SettingsDark
    SettingsGlobal
    SettingsLight
    SettingsReset
    SettingsTheme
}
