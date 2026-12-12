# xemantic-ui

Kotlin multiplatform UI components for the web ([BeerCSS](https://www.beercss.com/)) and mobile (Jetpack Compose)

[<img alt="Maven Central Version" src="https://img.shields.io/maven-central/v/com.xemantic.ui/xemantic-ui-time">](https://central.sonatype.com/artifact/com.xemantic.ui/xemantic-ui-time)
[<img alt="GitHub Release Date" src="https://img.shields.io/github/release-date/xemantic/xemantic-ui">](https://github.com/xemantic/xemantic-ui/releases)
[<img alt="license" src="https://img.shields.io/github/license/xemantic/xemantic-ui?color=blue">](https://github.com/xemantic/xemantic-ui/blob/main/LICENSE)

[<img alt="GitHub Actions Workflow Status" src="https://img.shields.io/github/actions/workflow/status/xemantic/xemantic-ui/build-main.yml">](https://github.com/xemantic/xemantic-ui/actions/workflows/build-main.yml)
[<img alt="GitHub branch check runs" src="https://img.shields.io/github/check-runs/xemantic/xemantic-ui/main">](https://github.com/xemantic/xemantic-ui/actions/workflows/build-main.yml)
[<img alt="GitHub commits since latest release" src="https://img.shields.io/github/commits-since/xemantic/xemantic-ui/latest">](https://github.com/xemantic/xemantic-ui/commits/main/)
[<img alt="GitHub last commit" src="https://img.shields.io/github/last-commit/xemantic/xemantic-ui">](https://github.com/xemantic/xemantic-ui/commits/main/)

[<img alt="GitHub contributors" src="https://img.shields.io/github/contributors/xemantic/xemantic-ui">](https://github.com/xemantic/xemantic-ui/graphs/contributors)
[<img alt="GitHub commit activity" src="https://img.shields.io/github/commit-activity/t/xemantic/xemantic-ui">](https://github.com/xemantic/xemantic-ui/commits/main/)
[<img alt="GitHub code size in bytes" src="https://img.shields.io/github/languages/code-size/xemantic/xemantic-ui">]()
[<img alt="GitHub Created At" src="https://img.shields.io/github/created-at/xemantic/xemantic-ui">](https://github.com/xemantic/xemantic-ui/commits)
[<img alt="kotlin version" src="https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fxemantic%2Fxemantic-ui%2Fmain%2Fgradle%2Flibs.versions.toml&query=versions.kotlin&label=kotlin">](https://kotlinlang.org/docs/releases.html)
[<img alt="discord users online" src="https://img.shields.io/discord/811561179280965673">](https://discord.gg/vQktqqN2Vn)
[![Bluesky](https://img.shields.io/badge/Bluesky-0285FF?logo=bluesky&logoColor=fff)](https://bsky.app/profile/xemantic.com)

## Why?

The same pieces of user interface keep being written again in each of the [Xemantic](https://xemantic.com) projects.
Here each of them is a module of its own, tested once, and made for the platform it is displayed on.

## Modules

| Module                                           | Web | Mobile | What it displays                                         |
|--------------------------------------------------|-----|--------|----------------------------------------------------------|
| [xemantic-ui-time](xemantic-ui-time)             | ✓   |        | a `kotlin.time.Instant`                                  |
| [xemantic-ui-navigation](xemantic-ui-navigation) | ✓   |        | the destinations of an application, on any screen size   |

and what none of them displays, but an application of a single page needs:

| Module                                   | Web | Mobile | What it does                                                        |
|------------------------------------------|-----|--------|---------------------------------------------------------------------|
| [xemantic-ui-router](xemantic-ui-router) | ✓   |        | follows the links, and the history, without reloading the page      |

Next to them, [xemantic-ui-gradle-plugin](xemantic-ui-gradle-plugin) prepares, at build time,
what a user interface is made of, like a font of only the icons in use,
and a style sheet of only the BeerCSS modules in use.

All of them are used together in [xemantic-ui-demo](xemantic-ui-demo), see [Demo](#demo).

## Usage

In `build.gradle.kts` add:

```kotlin
dependencies {
    implementation("com.xemantic.ui:xemantic-ui-time:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-navigation:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-router:0.1.0")
}
```

### xemantic-ui-time

On the web an `Instant` becomes a [`<time>`](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/time) element,
added with the DOM DSL of [xemantic-kotlin-js](https://github.com/xemantic/xemantic-kotlin-js):

```kotlin
val instant = Instant.parse("2026-11-30T10:00:00.123Z")
document.body!! + {
    time(instant)
}
```

which, in a browser in Berlin, on the same day, gives:

```html
<time datetime="2026-11-30T10:00:00.123Z" title="2026-11-30T10:00:00.123Z">Today 11:00</time>
```

The reader is told the instant in the time zone of the browser,
while the instant itself, in UTC, stays in the `datetime` attribute for the machine,
and in the `title` shown when hovering over the element.

How the instant is told is the `text` parameter:

| Function                    | Example                                                             |
|-----------------------------|---------------------------------------------------------------------|
| `toLocalDay()`, the default | `Today 11:00`, `Yesterday 11:00`, `Mon 30 Nov 11:00`, `Mon 30 Nov 2026 11:00` |
| `toLocalTime()`             | `11:00:00`                                                          |
| `toLocalDateTime()`         | `2026-11-30 11:00:00.123 +01:00`                                    |

```kotlin
time(instant, klass = "small-text", text = instant.toLocalTime())
```

### xemantic-ui-navigation

The destinations of an application are listed once,
and shown in the way fitting the screen:

```kotlin
document.body!! + {
    navigation(
        destinations = listOf(
            Destination("Home", "/", "home"),
            Destination("Settings", "/settings/", "settings")
        )
    ) {
        h6 { +"My application" }
    }
    main("responsive") {
        // the content
    }
}
```

| Screen                              | What is added                                                                                           |
|-------------------------------------|---------------------------------------------------------------------------------------------------------|
| medium and large                    | a BeerCSS navigation rail (`nav.left`)                                                                  |
| small, up to 600 pixels             | a top app bar (`header.fixed`) with a menu button, opening a navigation drawer (`dialog.left`)          |

They are the elements of the [main layout](https://github.com/beercss/beercss/blob/main/docs/MAIN_LAYOUT.md) of BeerCSS,
so they have to be added to the parent of the `main` element.
The trailing block is the brand of the application, like its name or its logo,
added next to the menu button, and again at the top of the drawer.
The drawer is opened through the [Popover API](https://developer.mozilla.org/en-US/docs/Web/API/Popover_API), without any script,
so it also closes with a click next to it, and with the Escape key.

The destination the user is at, or below, like at `/settings/profile` for `/settings/`,
is marked as the active one, and with `aria-current`.
Where the user is, is the `current` parameter, the path of the page by default.
An application of a single page tells it whenever it moves somewhere else,
see [xemantic-ui-router](#xemantic-ui-router):

```kotlin
navigation.current = "/settings/"
```

No style sheet comes with the module, it is all BeerCSS, of which it needs, next to the `settings`, the modules:
`helpers/form`, `helpers/responsive`, `helpers/wave`,
`elements/bar`, `elements/button`, `elements/dialog`, `elements/icon`, `elements/list`,
`elements/mainLayout`, `elements/navigation` and `elements/overlay`,
and the icons `menu` and `menu_open`, next to the ones of the destinations —
see [xemantic-ui-gradle-plugin](#xemantic-ui-gradle-plugin) for how to get exactly these.

### xemantic-ui-router

An application of a single page still has many locations, like `/settings/profile`,
each of them a link to share, and an entry of the history to go back to.
The `Router` keeps the page where it is while the location changes,
and tells the new location each time, for the application to show what is there:

```kotlin
val navigation = navigation(destinations)

fun show(location: String) {
    navigation.current = location
    // parse the location, and show what is there
}

val router = Router { location -> show(location) }
show(router.location) // where the page was loaded at
```

The location is the path, the query and the fragment of the URL, like `/settings/profile?tab=keys#ssh`.
It changes when:

- a link of the page is clicked, anywhere in the page, the destinations of the navigation included,
- the user goes back or forward in the history,
- the application calls `router.navigateTo("/settings/")`,
  or `router.navigateTo("/not-found", replace = true)` for a location which going back should skip.

A link is left to the browser when it leads to another origin, has a `target` other than `_self`, or the `download` attribute,
when it is clicked with a modifier key, or with another button than the main one (opening a new tab),
when the application has prevented the click already,
and when it leads to a fragment of the very location, which the browser scrolls to on its own.

What a location means is for the application to tell, the router knows no routes.
As each location can be loaded directly, the server has to serve the page of the application at any of them —
the webpack development server does with [`historyApiFallback`](xemantic-ui-demo/webpack.config.d/devServer.js).
`router.close()` hands the links and the history back to the browser.

### xemantic-ui-gradle-plugin

The [Material Symbols](https://fonts.google.com/icons) font holds thousands of icons, in megabytes,
and is usually loaded from Google Fonts, a third party learning about every visit.
The plugin downloads, at build time, a font of only the icons in use, a few kilobytes,
to be published from the origin of the application.

In `build.gradle.kts` add:

```kotlin
plugins {
    id("com.xemantic.ui") version "0.1.0"
}

tasks.generateMaterialSymbols {
    icons = listOf("menu", "dark_mode", "light_mode")
}
```

and `./gradlew generateMaterialSymbols` writes `build/generated/xemantic-ui/fonts/material-symbols-outlined.woff2`.
The font is downloaded again only when what the task is set up with changes.

| Property   | Default                                 | What it is                                                                          |
|------------|-----------------------------------------|-------------------------------------------------------------------------------------|
| `icons`    |                                         | the names of the icons, as listed on [Material Symbols](https://fonts.google.com/icons) |
| `style`    | `Outlined`                              | or `Rounded`, or `Sharp`                                                            |
| `axes`     | none                                    | the variable axes kept in the font, like `mapOf("FILL" to "0..1", "wght" to "300..500")` |
| `font`     | `material-symbols-<style>.woff2`, as above | the font to write                                                                |
| `css`      | none                                    | the style sheet to write, the `@font-face` rule referring to the `font` relatively  |
| `fontsApi` | `https://fonts.googleapis.com/css2`     | the Google Fonts endpoint, or a mirror of it                                        |

The task can be registered any number of times, for example once per style:

```kotlin
tasks.register<GenerateMaterialSymbols>("generateFilledIcons") {
    icons = listOf("favorite")
    style = "Rounded"
    axes = mapOf("FILL" to "1")
    font = layout.buildDirectory.file("assets/fonts/filled-icons.woff2")
    css = layout.buildDirectory.file("assets/css/filled-icons.css")
}
```

[BeerCSS](https://www.beercss.com/) is usually loaded whole from a CDN, another third party.
The plugin downloads, at build time, only the modules in use, and concatenates them into a single style sheet:

```kotlin
tasks.generateBeerCss {
    version = "5.0.3"
    modules = listOf(
        "settings/dark",
        "settings/global",
        "settings/light",
        "settings/reset",
        "settings/theme",
        "helpers/padding",
        "elements/button",
        "elements/icon"
    )
}
```

and `./gradlew generateBeerCss` writes `build/generated/xemantic-ui/css/beercss.css`.
The modules are the files of the [`dist/cdn`](https://cdn.jsdelivr.net/npm/beercss/dist/cdn/) folder of BeerCSS, without the `.min.css` extension,
concatenated in the order they are listed, which BeerCSS wants to be `settings`, then `helpers`, then `elements`.
Leave `settings/font` out: it refers to the whole icon fonts, which the font of `generateMaterialSymbols` stands for.

| Property  | Default                                | What it is                                              |
|-----------|----------------------------------------|---------------------------------------------------------|
| `version` |                                        | the version of BeerCSS                                  |
| `modules` |                                        | the modules to concatenate                              |
| `css`     | `beercss.css`, as above                | the style sheet to write                                |
| `cdn`     | `https://cdn.jsdelivr.net/npm/beercss` | where the npm package of BeerCSS is served from, or a mirror of it |

## Demo

[xemantic-ui-demo](xemantic-ui-demo) is a small application of a single page, using all the modules together:
its [build.gradle.kts](xemantic-ui-demo/build.gradle.kts) sets up the gradle plugin,
and its [Main.kt](xemantic-ui-demo/src/jsMain/kotlin/Main.kt) adds the navigation, the router moving between its pages, and the instants told in every way.
To see it in a browser, reloaded on each change, run:

```shell
./gradlew :xemantic-ui-demo:jsBrowserDevelopmentRun --continuous
```

## Development

See [DEVELOPMENT.md](DEVELOPMENT.md) for the documentation conventions,
and for maintenance notes on updating the gradle wrapper and the project dependencies.
