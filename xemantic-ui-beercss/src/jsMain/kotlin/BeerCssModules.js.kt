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

// the modules of BeerCSS, each a style sheet of the beercss npm package: all of its elements and helpers,
// but helpers/ripple, a script as well, see beerCssRipple() — the checkBeerCssModules task compares them with the package

@JsModule("beercss/dist/cdn/elements/badge.css")
private external object ElementsBadge

@JsModule("beercss/dist/cdn/elements/bar.css")
private external object ElementsBar

@JsModule("beercss/dist/cdn/elements/button.css")
private external object ElementsButton

@JsModule("beercss/dist/cdn/elements/card.css")
private external object ElementsCard

@JsModule("beercss/dist/cdn/elements/chip.css")
private external object ElementsChip

@JsModule("beercss/dist/cdn/elements/dialog.css")
private external object ElementsDialog

@JsModule("beercss/dist/cdn/elements/divider.css")
private external object ElementsDivider

@JsModule("beercss/dist/cdn/elements/expansion.css")
private external object ElementsExpansion

@JsModule("beercss/dist/cdn/elements/field.css")
private external object ElementsField

@JsModule("beercss/dist/cdn/elements/grid.css")
private external object ElementsGrid

@JsModule("beercss/dist/cdn/elements/icon.css")
private external object ElementsIcon

@JsModule("beercss/dist/cdn/elements/layout.css")
private external object ElementsLayout

@JsModule("beercss/dist/cdn/elements/list.css")
private external object ElementsList

@JsModule("beercss/dist/cdn/elements/mainLayout.css")
private external object ElementsMainLayout

@JsModule("beercss/dist/cdn/elements/media.css")
private external object ElementsMedia

@JsModule("beercss/dist/cdn/elements/menu.css")
private external object ElementsMenu

@JsModule("beercss/dist/cdn/elements/navigation.css")
private external object ElementsNavigation

@JsModule("beercss/dist/cdn/elements/overlay.css")
private external object ElementsOverlay

@JsModule("beercss/dist/cdn/elements/page.css")
private external object ElementsPage

@JsModule("beercss/dist/cdn/elements/progress.css")
private external object ElementsProgress

@JsModule("beercss/dist/cdn/elements/selection.css")
private external object ElementsSelection

@JsModule("beercss/dist/cdn/elements/shape.css")
private external object ElementsShape

@JsModule("beercss/dist/cdn/elements/slider.css")
private external object ElementsSlider

@JsModule("beercss/dist/cdn/elements/snackbar.css")
private external object ElementsSnackbar

@JsModule("beercss/dist/cdn/elements/tab.css")
private external object ElementsTab

@JsModule("beercss/dist/cdn/elements/table.css")
private external object ElementsTable

@JsModule("beercss/dist/cdn/elements/tooltip.css")
private external object ElementsTooltip

@JsModule("beercss/dist/cdn/elements/typography.css")
private external object ElementsTypography

@JsModule("beercss/dist/cdn/helpers/alignment.css")
private external object HelpersAlignment

@JsModule("beercss/dist/cdn/helpers/blur.css")
private external object HelpersBlur

@JsModule("beercss/dist/cdn/helpers/color.css")
private external object HelpersColor

@JsModule("beercss/dist/cdn/helpers/direction.css")
private external object HelpersDirection

@JsModule("beercss/dist/cdn/helpers/elevate.css")
private external object HelpersElevate

@JsModule("beercss/dist/cdn/helpers/form.css")
private external object HelpersForm

@JsModule("beercss/dist/cdn/helpers/margin.css")
private external object HelpersMargin

@JsModule("beercss/dist/cdn/helpers/opacity.css")
private external object HelpersOpacity

@JsModule("beercss/dist/cdn/helpers/padding.css")
private external object HelpersPadding

@JsModule("beercss/dist/cdn/helpers/position.css")
private external object HelpersPosition

@JsModule("beercss/dist/cdn/helpers/responsive.css")
private external object HelpersResponsive

@JsModule("beercss/dist/cdn/helpers/scroll.css")
private external object HelpersScroll

@JsModule("beercss/dist/cdn/helpers/shadow.css")
private external object HelpersShadow

@JsModule("beercss/dist/cdn/helpers/size.css")
private external object HelpersSize

@JsModule("beercss/dist/cdn/helpers/space.css")
private external object HelpersSpace

@JsModule("beercss/dist/cdn/helpers/wave.css")
private external object HelpersWave

@JsModule("beercss/dist/cdn/helpers/zoom.css")
private external object HelpersZoom

/**
 * A module of [BeerCSS](https://www.beercss.com/) brought into the style sheet of the application, see [BeerCss]:
 * there is nothing to it but being referred to.
 */
public class BeerCssModule internal constructor()

private val module = BeerCssModule()

/**
 * The modules of [BeerCSS](https://www.beercss.com/), each a style sheet of the `beercss` npm package this module depends on:
 * its [Elements], like [BeerCss.Elements.Table], and its [Helpers], like [BeerCss.Helpers.Padding].
 *
 * Referring to one brings it into the style sheet of the application, which [beerCss] is given them for:
 *
 * ```kotlin
 * beerCss(BeerCss.Elements.Table, BeerCss.Helpers.Padding)
 * ```
 *
 * Each is an import of the script, which a bundler like webpack follows, and an import is generated only for what is referred to:
 * what the application, and its components, do not name brings no style sheet, and a style sheet named by many is bundled once.
 * So each is an extension of [Elements] or of [Helpers], imported where it is used:
 * a member of an object is compiled with the object, and all the modules would be imported with a single one named.
 *
 * The bundler has the style sheets in the order they are imported in, which is not the one of BeerCSS, and its cascade:
 * the `beercss-order` plugin of webpack, set up by the `com.xemantic.ui` gradle plugin, puts them back in order.
 */
public object BeerCss {

    /** The elements of BeerCSS, the `elements` folder of its package. */
    public object Elements

    /**
     * The helpers of BeerCSS, the `helpers` folder of its package.
     * The ripple is not among them: a script next to its style sheet, it is brought by [beerCssRipple].
     */
    public object Helpers

}

/**
 * Brings the [modules] of [BeerCSS](https://www.beercss.com/) named into the style sheet of the application,
 * and the settings they are written on, see [beerCssSettings].
 *
 * It is called by what adds a web component, with the modules the component is made of,
 * and by an application using BeerCSS on its own:
 *
 * ```kotlin
 * internal fun iconStyles() {
 *     beerCss(BeerCss.Elements.Icon)
 * }
 * ```
 *
 * @param modules what to bring: naming a module is what brings it, see [BeerCss].
 */
public fun beerCss(@Suppress("unused") vararg modules: BeerCssModule) {
    beerCssSettings()
}

/** The `elements/badge` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Badge: BeerCssModule
    get() {
        ElementsBadge
        return module
    }

/** The `elements/bar` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Bar: BeerCssModule
    get() {
        ElementsBar
        return module
    }

/** The `elements/button` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Button: BeerCssModule
    get() {
        ElementsButton
        return module
    }

/** The `elements/card` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Card: BeerCssModule
    get() {
        ElementsCard
        return module
    }

/** The `elements/chip` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Chip: BeerCssModule
    get() {
        ElementsChip
        return module
    }

/** The `elements/dialog` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Dialog: BeerCssModule
    get() {
        ElementsDialog
        return module
    }

/** The `elements/divider` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Divider: BeerCssModule
    get() {
        ElementsDivider
        return module
    }

/** The `elements/expansion` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Expansion: BeerCssModule
    get() {
        ElementsExpansion
        return module
    }

/** The `elements/field` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Field: BeerCssModule
    get() {
        ElementsField
        return module
    }

/** The `elements/grid` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Grid: BeerCssModule
    get() {
        ElementsGrid
        return module
    }

/** The `elements/icon` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Icon: BeerCssModule
    get() {
        ElementsIcon
        return module
    }

/** The `elements/layout` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Layout: BeerCssModule
    get() {
        ElementsLayout
        return module
    }

/** The `elements/list` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.List: BeerCssModule
    get() {
        ElementsList
        return module
    }

/** The `elements/mainLayout` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.MainLayout: BeerCssModule
    get() {
        ElementsMainLayout
        return module
    }

/** The `elements/media` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Media: BeerCssModule
    get() {
        ElementsMedia
        return module
    }

/** The `elements/menu` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Menu: BeerCssModule
    get() {
        ElementsMenu
        return module
    }

/** The `elements/navigation` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Navigation: BeerCssModule
    get() {
        ElementsNavigation
        return module
    }

/** The `elements/overlay` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Overlay: BeerCssModule
    get() {
        ElementsOverlay
        return module
    }

/** The `elements/page` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Page: BeerCssModule
    get() {
        ElementsPage
        return module
    }

/** The `elements/progress` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Progress: BeerCssModule
    get() {
        ElementsProgress
        return module
    }

/** The `elements/selection` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Selection: BeerCssModule
    get() {
        ElementsSelection
        return module
    }

/** The `elements/shape` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Shape: BeerCssModule
    get() {
        ElementsShape
        return module
    }

/** The `elements/slider` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Slider: BeerCssModule
    get() {
        ElementsSlider
        return module
    }

/** The `elements/snackbar` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Snackbar: BeerCssModule
    get() {
        ElementsSnackbar
        return module
    }

/** The `elements/tab` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Tab: BeerCssModule
    get() {
        ElementsTab
        return module
    }

/** The `elements/table` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Table: BeerCssModule
    get() {
        ElementsTable
        return module
    }

/** The `elements/tooltip` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Tooltip: BeerCssModule
    get() {
        ElementsTooltip
        return module
    }

/** The `elements/typography` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Elements.Typography: BeerCssModule
    get() {
        ElementsTypography
        return module
    }

/** The `helpers/alignment` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Alignment: BeerCssModule
    get() {
        HelpersAlignment
        return module
    }

/** The `helpers/blur` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Blur: BeerCssModule
    get() {
        HelpersBlur
        return module
    }

/** The `helpers/color` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Color: BeerCssModule
    get() {
        HelpersColor
        return module
    }

/** The `helpers/direction` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Direction: BeerCssModule
    get() {
        HelpersDirection
        return module
    }

/** The `helpers/elevate` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Elevate: BeerCssModule
    get() {
        HelpersElevate
        return module
    }

/** The `helpers/form` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Form: BeerCssModule
    get() {
        HelpersForm
        return module
    }

/** The `helpers/margin` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Margin: BeerCssModule
    get() {
        HelpersMargin
        return module
    }

/** The `helpers/opacity` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Opacity: BeerCssModule
    get() {
        HelpersOpacity
        return module
    }

/** The `helpers/padding` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Padding: BeerCssModule
    get() {
        HelpersPadding
        return module
    }

/** The `helpers/position` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Position: BeerCssModule
    get() {
        HelpersPosition
        return module
    }

/** The `helpers/responsive` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Responsive: BeerCssModule
    get() {
        HelpersResponsive
        return module
    }

/** The `helpers/scroll` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Scroll: BeerCssModule
    get() {
        HelpersScroll
        return module
    }

/** The `helpers/shadow` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Shadow: BeerCssModule
    get() {
        HelpersShadow
        return module
    }

/** The `helpers/size` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Size: BeerCssModule
    get() {
        HelpersSize
        return module
    }

/** The `helpers/space` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Space: BeerCssModule
    get() {
        HelpersSpace
        return module
    }

/** The `helpers/wave` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Wave: BeerCssModule
    get() {
        HelpersWave
        return module
    }

/** The `helpers/zoom` module of BeerCSS. */
@Suppress("UNUSED_EXPRESSION")
public val BeerCss.Helpers.Zoom: BeerCssModule
    get() {
        HelpersZoom
        return module
    }
