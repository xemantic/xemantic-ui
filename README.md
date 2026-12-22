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

| Module                                           | Web | Compose | What it displays                                         |
|--------------------------------------------------|-----|---------|----------------------------------------------------------|
| [xemantic-ui-time](xemantic-ui-time)             | ✓   | ✓       | a `kotlin.time.Instant`                                  |
| [xemantic-ui-navigation](xemantic-ui-navigation) | ✓   | ✓       | the destinations of an application, in a window of any size |
| [xemantic-ui-theme](xemantic-ui-theme)           | ✓   | ✓       | the button switching between the light and the dark theme |
| [xemantic-ui-icon](xemantic-ui-icon)             | ✓   | ✓       | an icon by its name: hidden from a screen reader, or told to it by a label, on the web, and an `ImageVector` with Compose |
| [xemantic-ui-tree](xemantic-ui-tree)             | ✓   |         | a tree of nodes, each unrolling the nodes nested under it |
| [xemantic-ui-filament](xemantic-ui-filament)     | ✓   | ✓       | a 3D scene, rendered by [Google Filament](https://github.com/google/filament) |

and what none of them displays, but an application of a single page needs:

| Module                                   | Web | Compose | What it does                                                        |
|------------------------------------------|-----|---------|---------------------------------------------------------------------|
| [xemantic-ui-beercss](xemantic-ui-beercss) | ✓   |         | brings the settings of BeerCSS, which every web component is made of |
| [xemantic-ui-router](xemantic-ui-router) | ✓   |         | follows the links, and the history, without reloading the page      |
| [xemantic-ui-storage](xemantic-ui-storage) | ✓ | ✓       | keeps a map of texts on the device, like the local storage of a browser |
| [xemantic-ui-i18n](xemantic-ui-i18n)     | ✓   | ✓       | picks the language of the user, and the translations of the texts to it |
| [xemantic-ui-mesh](xemantic-ui-mesh)     | ✓   | ✓       | works out the shapes of a 3D model, and writes it as a glTF binary, on the web and the JVM only |
| [xemantic-ui-test](xemantic-ui-test)     |     | ✓       | finds a node in a test of a Compose user interface, by a path of test tags |

Each component has two variants, of the same name, and built on the same logic:
the web one made of BeerCSS elements, with the DOM DSL of [xemantic-kotlin-js](https://github.com/xemantic/xemantic-kotlin-js),
and the Compose one made of Material 3 components, for the desktop (JVM) and iOS so far, Android being next.
What a component works out, like how an instant is told, or which destination is the active one,
is common code, tested on every platform.

Next to them, [xemantic-ui-gradle-plugin](xemantic-ui-gradle-plugin) prepares, at build time,
what a user interface is made of, like a font of only the icons in use,
the style sheets of the components in use,
and the translations of the texts, out of the languages they are written in.

All of them are used together in [xemantic-ui-demo](xemantic-ui-demo), see [Demo](#demo).

## Usage

In `build.gradle.kts` add:

```kotlin
dependencies {
    implementation("com.xemantic.ui:xemantic-ui-time:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-navigation:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-theme:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-icon:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-tree:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-filament:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-mesh:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-beercss:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-router:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-storage:0.1.0")
    implementation("com.xemantic.ui:xemantic-ui-i18n:0.1.0")
    // for the tests of a Compose user interface
    testImplementation("com.xemantic.ui:xemantic-ui-test:0.1.0")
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

With Compose the same instant is a text:

```kotlin
Time(instant)
```

How the instant is told is the `text` parameter, of both variants,
and the functions working it out are the same common code on every platform:

| Function                    | Example                                                             |
|-----------------------------|---------------------------------------------------------------------|
| `toLocalDay()`, the default | `Today 11:00`, `Yesterday 11:00`, `Mon 30 Nov 11:00`, `Mon 30 Nov 2026 11:00` |
| `toLocalTime()`             | `11:00:00`                                                          |
| `toLocalDateTime()`         | `2026-11-30 11:00:00.123 +01:00`                                    |

```kotlin
time(instant, klass = "small-text", text = instant.toLocalTime()) // web
Time(instant, text = instant.toLocalTime()) // Compose
```

### xemantic-ui-navigation

An application tells what a place of it is with a type of its own, a destination,
which says nothing of how it is shown, or where it is:

```kotlin
sealed interface Destination {
    data object Home : Destination
    data object Settings : Destination
    data class Profile(val user: String) : Destination
}
```

Its `NavigationViewModel` knows where the user is, and whether they expanded the rail, whatever the navigation is displayed with:

```kotlin
val viewModel = NavigationViewModel<Destination>(
    initialDestination = Home, // where the user is at first
    storage = storage, // where the rail being expanded is kept
    expanded = true, // the rail of a user who did not choose yet, collapsed by default
    // the item a destination belongs to, staying the active one there: each its own by default
    category = { if (it is Profile) Settings else it }
)
```

| Member                  | What it is                                                                                      |
|-------------------------|-------------------------------------------------------------------------------------------------|
| `destination`           | where the user is, a `StateFlow` to collect, for showing what is there                          |
| `navigate(destination)` | moves the user to a destination, also to one no item leads to                                   |
| `active(destination)`   | whether the item leading there is an active one: the user is there, or at a place below it      |
| `expanded`              | whether the rail is expanded, a `StateFlow` to collect, the choice of the user being stored     |
| `expand()`, `collapse()`, `toggleExpanded()` | expands the rail, collapses it, or does what its menu button does          |

The choice of the rail is kept in the [storage](#xemantic-ui-storage) under the `navigation-expanded` key,
so the rail is as the user left it the next time the application starts. Where the user is, is not kept.

What the user chooses from are the items, each leading to a destination,
with a label, and the name of its Material Symbols icon:

```kotlin
val items = listOf<NavigationItem<Destination>>(
    NavigationItem(Home, label = "Home", icon = "home"),
    NavigationItem(Settings, label = "Settings", icon = "settings")
)
```

They are given to what shows the navigation, not to the view model, which stays the same when they are labeled in another language.
The view model knows nothing of what shows it,
so an application can replace the navigation of this module with one of its own, and keep the view model.

Only on the web a place has an address, which the `Routes` of the application tell, both ways:

```kotlin
object AppRoutes : Routes<Destination> {

    override fun location(destination: Destination) = when (destination) {
        Home -> "/"
        Settings -> "/settings/"
        is Profile -> "/settings/${destination.user}"
    }

    override fun destination(location: String): Destination = // parse the path
}
```

There is a destination at each location, so an application has one of its own for where it has no place, like `NotFound(path)`.

The navigation is shown in the way fitting the window. On the web,
where the view model starts at what the routes find at the location of the page, and keeps the choice in the local storage of the browser,
with `browserNavigationViewModel(AppRoutes)`:

```kotlin
document.body!! + {
    navigation(viewModel, items, AppRoutes, scope) {
        h6 { +"My application" }
    }
    main("responsive") {
        screens(viewModel, scope) { destination, scope ->
            when (destination) {
                Home -> home()
                Settings -> settings(scope)
                is Profile -> profile(destination.user, scope)
            }
        }
    }
}
```

The `main` element shows the screen of the destination the view model is at, replaced each time the user moves, as `NavDisplay` does with Compose.
A screen is given a scope of its own, cancelled when it is replaced, so what it collects lasts as long as it is shown.

| Window                              | What is added                                                                                           |
|-------------------------------------|---------------------------------------------------------------------------------------------------------|
| medium and large                    | a BeerCSS navigation rail (`nav.left`), with a menu button on top, expanding it (`nav.left.max`)        |
| small, up to 600 pixels             | a menu button on the top app bar, opening a navigation drawer (`dialog.left`)                           |
| any                                 | a top app bar (`header.fixed`), staying at the top, with the title of the destination, and a back arrow |

The top app bar shows the `title` of the destination the user is at, the label of the item leading there by default.
Where that destination is below another, as its `category` tells, a back arrow before the title is a link to that one,
and the transition between two screens is told by what their destinations are to each other:

```kotlin
val viewModel = browserNavigationViewModel(AppRoutes) { if (it is Profile) Settings else it }
viewModel.parent(Profile("alice")) // Settings, where the back arrow leads to
viewModel.transition(from = Settings, to = Profile("alice")) // FORWARD, and BACKWARD the other way round
viewModel.transition(from = Home, to = Settings) // TOP_LEVEL
```

At the top level of a small window the menu button is in the place of the back arrow.
The bar is of the color of the page, and of the surface container, as the rail is, once the page is scrolled below it.

They are the elements of the [main layout](https://github.com/beercss/beercss/blob/main/docs/MAIN_LAYOUT.md) of BeerCSS,
so they have to be added to the parent of the `main` element.
The icon of the item the user is at is the filled one.

The trailing block is the brand of the application, like its name or its logo,
added at the top of the drawer, and of the expanded rail.
The menu button of the rail expands it, to show the label of an item next to its icon,
and collapses it again, which an application can also do itself:

```kotlin
viewModel.expand()
```

What the user can do wherever they are, like [switching the theme](#xemantic-ui-theme), are the `railActions`,
added at the bottom of the rail.
A link with an icon looks like an item of the rail there,
and `viewModel.expanded` tells it when there is room for a label next to the icon:

```kotlin
navigation(
    viewModel = viewModel,
    routes = AppRoutes,
    scope = scope,
    railActions = { themeSwitcherRailItem(theme, strings, viewModel.expanded, scope) }
) {
    h6 { +"My application" }
}
```

What there is room for only in the drawer are the `drawerActions`, the items of its list after the ones of the navigation,
like the [theme switcher telling the theme by its name](#xemantic-ui-theme). Choosing one does not close the drawer:

```kotlin
navigation(
    viewModel = viewModel,
    routes = AppRoutes,
    scope = scope,
    drawerActions = { themeSwitcherItem(theme, strings, scope) }
) {
    h6 { +"My application" }
}
```

The drawer is opened through the [Popover API](https://developer.mozilla.org/en-US/docs/Web/API/Popover_API), without any script,
so it also closes with a click next to it, and with the Escape key.

The item leading where the user is, or the one the user is below, like at a profile for the settings,
is marked as the active one, and with `aria-current`.
The mark follows the `destination` of the view model for as long as the `scope` lives.
The items are links to where the routes have their destinations, so choosing one does not move the view model: what follows the link does.
An application of a single page keeps the view model in step with the history of the browser,
see [xemantic-ui-router](#xemantic-ui-router):

```kotlin
viewModel.router(AppRoutes, scope)
```

From then on a link followed, and the back button, move the view model to what the routes find there, without reloading the page,
and a destination the application moves to itself is a new entry of the history, to go back from, at the location the routes have it at:

```kotlin
viewModel.navigate(Profile("alice"))
```

No style sheet comes with the module, it is all BeerCSS.
The modules of BeerCSS it is made of are imported by the module itself, see [BeerCSS](#beercss),
so the application names only the ones it uses on its own.
The icons it needs are `menu` and `menu_open`, next to the ones of the items.

What a screen reader calls the navigation and its buttons are the `strings` of it, `NavigationStrings`,
in English unless given in another language, see [xemantic-ui-i18n](#xemantic-ui-i18n):

```kotlin
navigation(viewModel, items, AppRoutes, scope, strings = NavigationStrings.translations[language])
```

The labels of the items are the texts of the application, so it is the one to translate them.

With Compose, where there are no routes, the navigation is around the content, and moves the view model to the destination of the item chosen:

```kotlin
val viewModel = remember { NavigationViewModel<Destination>(Home, storage) }
Navigation(
    viewModel = viewModel,
    // given the name of the icon, and whether its item is the selected one, whose icon Material 3 wants filled
    icon = { icon, selected -> Icon(materialSymbol(icon, outlined = !selected), contentDescription = null) },
    brand = { Text("My application") }
) {
    val destination by viewModel.destination.collectAsState()
    // the screen of the destination
}
```

| Window                              | What is shown                                                                                           |
|-------------------------------------|---------------------------------------------------------------------------------------------------------|
| medium and large                    | a Material 3 navigation rail next to the content, with a menu button on top, expanding it               |
| small, narrower than 600 dp         | a menu button on the top app bar, opening a modal navigation drawer                                     |
| any                                 | a top app bar above the content, with the title of the destination, and a back arrow                    |

The items, the rule of which of them is the active one, and the title, the back arrow and the color of the top app bar, are the same as on the web.
The icons of the bar, and its title, start at the `contentMargin`, the margin the application keeps around its content.
An application draws something else as the title of a destination with `titleContent`, like a logo on its home screen,
and the `text` given to it for the others.
`NavDisplay` of Navigation 3 replaces a screen with no transition at all on the desktop, and with the push of iOS there:
the demo gives it the transitions of Material 3 instead, chosen by `viewModel.transition(from, to)`, see its `ScreenTransition.kt`.
The `icon` of an item is drawn by the application, as Compose has no font of Material Symbols:
`materialSymbol` of [xemantic-ui-icon](#xemantic-ui-icon) finds the icon by its name.

What the user can do wherever they are is a `NavigationRailAction` among the `railActions`, at the bottom of the rail:
a round button of an icon, becoming an item looking like a destination while the rail is expanded,
its label sliding out from under the icon as the labels of the destinations do.
The rail item of the [theme switcher](#xemantic-ui-theme) is one, and an application makes its own the same way:

```kotlin
Navigation(
    viewModel = viewModel,
    items = items,
    icon = { icon, selected -> Icon(materialSymbol(icon, outlined = !selected), contentDescription = null) },
    railActions = {
        val expanded by viewModel.expanded.collectAsState()
        NavigationRailAction(
            expanded = expanded,
            onClick = { signOut() },
            icon = { Icon(signOutIcon, contentDescription = null) }
        ) {
            Text("Sign out")
        }
    }
) {
    // the screen of the destination
}
```

### xemantic-ui-theme

The theme of an application, light or dark, is held by a `ThemeViewModel`, the same code on every platform:
it starts as the theme the user chose before, or else as the one the platform prefers,
and its `theme` is a `StateFlow`, telling whatever collects it when the user switches it.

On the web the one of the browser is all it takes:

```kotlin
val theme = browserThemeViewModel()
theme.applyTo() // the body
document.body!! + {
    themeSwitcher(theme)
}
```

| Function                  | What it does                                                                                             |
|---------------------------|----------------------------------------------------------------------------------------------------------|
| `Theme.preferred`         | the color scheme the browser prefers, which is the one of the system usually                             |
| `browserThemeViewModel()` | starts with the theme kept in the local storage, under the `theme` key, or else with the color scheme the browser prefers, and follows a theme chosen in another tab |
| `applyTo(element)`        | keeps the element, the `body` by default, marked with the class BeerCSS reads the theme from, `light` or `dark` |
| `themeSwitcher(theme)`    | adds a button showing the icon of the theme it switches to, `dark_mode` or `light_mode`                  |
| `themeSwitcherRailItem(theme)` | adds a round button of the icon of the theme it switches to, becoming an item of a BeerCSS navigation rail (`nav.left > a`) with the name of the theme next to the icon while the rail is expanded, for the rail of the [navigation](#xemantic-ui-navigation) |
| `themeSwitcherItem(theme)` | adds an item of a BeerCSS list (`li`) showing the icon and the name of the theme it switches to, like "Dark mode", for the drawer of the [navigation](#xemantic-ui-navigation) |

Any number of switchers of the same view model stay in step, like one on the navigation rail and one in the drawer.
What else depends on the theme collects it, in a scope of its own:

```kotlin
theme.theme.onEach { canvas.redraw(dark = it == Theme.DARK) }.launchIn(scope)
```

`applyTo`, `themeSwitcher`, `themeSwitcherRailItem` and `themeSwitcherItem` collect it in a scope lasting as long as the page, unless given another `scope`,
and show the theme of now before they return.

What a screen reader calls the switcher, and what the item calls a theme, are the `strings` of it, `ThemeStrings`,
in English unless given in another language, see [xemantic-ui-i18n](#xemantic-ui-i18n):

```kotlin
themeSwitcher(theme, strings = ThemeStrings.translations[language])
```

With Compose the flow is collected as a state, and the application draws the icon of a theme:

```kotlin
val preferred = Theme.preferred // what the system is set to
val viewModel = remember { ThemeViewModel(preferred, storage = localStorage("com.example.app")) }
val theme by viewModel.theme.collectAsState()
MaterialTheme(
    colorScheme = if (theme == Theme.DARK) darkColorScheme() else lightColorScheme()
) {
    ThemeSwitcher(viewModel) {
        Icon(if (it == Theme.DARK) darkModeIcon else lightModeIcon, contentDescription = null)
    }
}
```

Where the choice is kept is a `LocalStorage` of [xemantic-ui-storage](#xemantic-ui-storage), which comes with this module,
under the `theme` key unless another `key` is given.
On the web it is the local storage of the browser by default, elsewhere the one given: a view model always has a storage.

The view model is the one to change the theme in the storage.
When another tab of the browser did, `browserThemeViewModel()` reads it again on the `storage` event,
so all the tabs showing an application are in the same theme.

### xemantic-ui-icon

On the web an icon of the [Material Symbols](https://fonts.google.com/icons) font is an `i` element holding its name,
which the font draws as the icon. The name is still a text, and a screen reader would read it out,
like "dark underscore mode", so the icon is either hidden from it, or told to it by a label:

```kotlin
button {
    icon("settings") // next to its meaning, told by the text
    +"Settings"
}
icon("warning", label = "Warning") // the only thing telling it
```

| Icon                              | What is added                                    | When                                                             |
|-----------------------------------|--------------------------------------------------|------------------------------------------------------------------|
| `icon("settings")`                | `<i aria-hidden="true">settings</i>`             | what stands next to it tells the same, or the element it is in has a label of its own |
| `icon("warning", label = "Warning")` | `<i role="img" aria-label="Warning">warning</i>` | nothing else tells what the icon means                           |

The `klass` parameter gives the element the classes of BeerCSS, like `fill` or `large`.
The icons of the [navigation](#xemantic-ui-navigation), and of the [theme switcher](#xemantic-ui-theme), are added this way.
The font has to hold the icon, see [xemantic-ui-gradle-plugin](#xemantic-ui-gradle-plugin).

With Compose, `materialSymbol` finds the icon by the same name, as an `ImageVector`, the outlined one or the filled one:

```kotlin
Icon(materialSymbol("settings"), contentDescription = null) // outlined, as the font has it by default
Icon(materialSymbol("settings", outlined = false), contentDescription = null)
```

It is a composable, knowing the icons listed in the build script of the application, the same list the font is made of,
and any other name fails the composition, see [generateMaterialSymbolDrawables](#compose-icons).
The icons of the components are to be listed as well: `menu`, `menu_open` and `arrow_back` of the [navigation](#xemantic-ui-navigation).

The modules of BeerCSS an icon is made of, the [settings](#xemantic-ui-beercss) and `elements/icon`, are imported by the module itself,
see [BeerCSS](#beercss).

With Compose there is nothing to add: an `Icon` is given its `contentDescription`, or `null` when it is a decoration.

### xemantic-ui-beercss

The settings of [BeerCSS](https://www.beercss.com/) are what all its other modules are written on:
the measures and the fonts, the colors of the light and of the dark theme, the reset of the elements, and the classes of the colors.
`beerCss(…)` brings them into the style sheet of the application, from the `beercss` npm package,
with the modules it is given, each named as `BeerCss.Elements.…` or `BeerCss.Helpers.…`:

```kotlin
fun main() {
    beerCss(BeerCss.Elements.Table, BeerCss.Helpers.Padding)
    // ...
}
```

Each web component of xemantic-ui calls it itself, with the modules it is made of,
so only an application using BeerCSS on its own has to, see [BeerCSS](#beercss).
A module nothing names is not in the style sheet of the application.
The settings alone are brought by `beerCssSettings()`: all of them, as BeerCSS wants it, but `settings/font`,
which refers to the whole icon fonts, the font of [generateMaterialSymbols](#xemantic-ui-gradle-plugin) standing for them.
The ripple, a script next to its style sheet, is brought by `beerCssRipple()`, once, by the application.

### xemantic-ui-tree

A tree is made of nodes, each a label, and under it a body, where the nodes nested in it are.
Whether the body of a node is shown, is its `Expandable`, common code, whatever the tree is displayed with:

```kotlin
val request = Expandable() // collapsed, or Expandable(expanded = true)
```

| Member                   | What it is                                                        |
|--------------------------|-------------------------------------------------------------------|
| `expanded`               | whether the body is shown, a `StateFlow` to collect               |
| `toggle()`               | does what a click on the label does                               |
| `expand()`, `collapse()` | shows the body, or hides it, like a button expanding all the nodes |

A node of an application tells its `Expandable`, and the nodes under it, as a `TreeNodeViewModel`,
an interface, so it can be of any class, with the state of its own:

```kotlin
class Folder(
    val name: String,
    override val children: List<File> // each a TreeNodeViewModel
) : TreeNodeViewModel {
    override val expandable = Expandable() // null of a leaf, as it is unless overridden
}
```

| Extension                     | What it is                                                                                   |
|-------------------------------|----------------------------------------------------------------------------------------------|
| `descendants`                 | all the nodes under the node, however deep, each before the ones under it                    |
| `expandAll()`, `collapseAll()` | expands, or collapses, all the nodes under the node, but not the node itself                 |
| `allExpanded`                 | whether there is nothing left to expand under the node, a `Flow` to collect                  |
| `toggleAll()`                 | what a single button does: expands all, until nothing is left to expand, and only then collapses |

It is the view model of a tree which is all there from the start: nothing tells a view that the `children` changed.

On the web a node is added by `treeNode`, the nodes nested in it by the `treeNode` calls of its body:

```kotlin
treeNode(scope, request, label = { +"Request" }, aside = { +"2" }) { scope ->
    treeNode(scope, label = { +"model: fable" }) // a leaf
    treeNode(scope, Expandable(), label = { +"messages" }) { scope ->
        // rendered once the node is expanded
    }
}
```

| Node                    | What is added                                                                                  |
|-------------------------|------------------------------------------------------------------------------------------------|
| with an `Expandable`    | a `details.x-ui-tree-node` element, the label its `summary.x-ui-tree-label`, the body a `div.x-ui-tree-body` after it        |
| without one, a leaf     | a `div.x-ui-tree-node.x-ui-tree-leaf` element, with a `div.x-ui-tree-label`, and a `div.x-ui-tree-body` when it has a body, always shown |

A click on the label asks the `Expandable` to toggle, and the element only shows what it tells,
for as long as the `scope` lives.
The body is rendered only once it is shown, so a tree of thousands of nodes costs what is unrolled of it,
and stays a part of the page when collapsed, as the user left it.

| Parameter      | What it is                                                                                               |
|----------------|----------------------------------------------------------------------------------------------------------|
| `label`        | what the node is called, always shown, a `span.x-ui-tree-header`                                                   |
| `aside`        | what stands at the end of the label, like a count of what is under the node, a `span.x-ui-tree-aside`              |
| `actions`      | what can be done to the body, like copying it, at the end of the label only while the body is shown      |
| `klass`        | what the node is of, a class next to the `x-ui-tree-node` one, for an application to style it by                   |
| `name`, `type` | what the node is called among the ones next to it, and the kind of what it shows, its `data-name` and `data-type` |

A click on one of the `actions` is not a click on the label, and the scope they are given lasts as long as they are offered.

The tree is made of nested `details` elements, opened also with the keyboard, and found by the search of the browser.
It is not the `tree` role, which would promise a navigation with the arrow keys.

The classes of a node and of its parts all start with `x-ui-tree-`,
so a `label` or a `body` class of the application, or of another library, does not reach into the tree.
An application styles a kind of nodes by its `klass`, like `.request > .x-ui-tree-label`.

What a tree looks like is a style sheet of the module, on top of BeerCSS:
the marker turning as a node opens, the body unrolling, and the line the nested nodes hang on.
The script of the tree imports it, and the [gradle plugin](#the-style-sheets-of-the-components) hands it to the bundler of the application.
Its measures are custom properties, for an application to change:

```css
:root {
    --x-ui-tree-marker: 1rem; /* the place of the marker */
    --x-ui-tree-gap: 0.5rem; /* between the marker, the label, and what stands at its end */
    --x-ui-tree-line: 0.0625rem; /* the line the nested nodes hang on */
}
```

There is no Compose variant yet.

### xemantic-ui-filament

A 3D scene rendered by [Google Filament](https://github.com/google/filament), written once, in common code, as a `FilamentContent`:
it is given the engine and an empty scene, puts lights and things into it, moves them before each frame, and destroys them at the end.

```kotlin
class Planet(private val engine: Engine, private val scene: Scene) : FilamentContent {

    private val sun = engine.entityManager.create()

    init {
        LightManager.Builder(LightManager.Type.SUN).direction(0.5f, -1f, -0.5f).build(engine, sun)
        scene.addEntity(sun)
    }

    override val camera = FilamentCamera(eye = Point(0f, 1f, 5f))

    override fun update(time: Duration) {
        // move what moves
    }

    override fun destroy() {
        scene.remove(sun)
        engine.destroy(sun)
        engine.entityManager.destroy(sun)
    }

}
```

On the web it is shown in a canvas, as wide as what it is in, and rendered until the scope is cancelled:

```kotlin
filamentView(scope, label = "A planet", content = ::Planet)
```

and with Compose in a view of the size its modifier gives it, rendered for as long as it is in the composition:

```kotlin
FilamentView(Modifier.fillMaxWidth().aspectRatio(16f / 9f), label = "A planet", content = ::Planet)
```

The camera sees in perspective, unless it is given a `parallelHeight`, how many meters high what it sees is:
then nothing gets smaller the farther away it is, as in an isometric drawing.

Both take `transparent = true` to let what is behind the view be seen where the scene has nothing.
The view makes and destroys all the scene is rendered with, and with Compose also the engine, unless it is given one.

On the web there may be any number of views, although a browser lets a page have only some 16 WebGL contexts:
all of them are rendered by a single engine, each into a region of a single WebGL canvas, which is not in the page,
and copied from there to the canvases which are, two-dimensional ones.
So a view is scrolled, clipped and covered like any other element, and one scrolled out of the window is not rendered.

[FeatureScene.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/FeatureScene.kt) of the demo is a complete example,
glTF models worked out with [xemantic-ui-mesh](#xemantic-ui-mesh), like the pocket watch of [Watch.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/Watch.kt), coming apart into its wheels, or the steam locomotive of [Locomotive.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/Locomotive.kt), its rods and its valve gear at work, and loaded with `io.github.erkko68.filament:gltfio`, which an application adds to its dependencies on its own.
The home screen has the ones of all the features in a single scene, around the light bulb in the middle, [HomeScene.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/HomeScene.kt).
They stand on an endless grid of lines, worked out by a shader, see [Grid.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/Grid.kt).
The light bulb is a lamp for all the others, casting their shadows, see `Lamp` of [Illustration.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/Illustration.kt).
The camera turns to one of them after another, in a random order, see [Tour.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/Tour.kt),
with a light of its own on what it looks at, see [Headlight.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/Headlight.kt).
Its glass, the one of the beer mug, and the grid have [materials](https://google.github.io/filament/Materials.md.html) written for them, in [CompileMaterials.kt](xemantic-ui-demo/src/jvmMaterials/kotlin/CompileMaterials.kt), which the build compiles with `io.github.erkko68.filament:filamat`.
The sky around the models, seen behind them on the feature screens, and reflected by their metals, has clouds drifting by: [SkyStage.kt](xemantic-ui-demo/src/filamentMain/kotlin/features/filament/SkyStage.kt) renders it into a cube map, given to both the `Skybox` and the `IndirectLight` of a scene, once blurred by the `IBLPrefilterContext` of `io.github.erkko68.filament:filament-utils`.

The API of Filament comes from [filament-kmp](https://github.com/Erkko68/filament-kmp), a library of its community, not of Google:
its version decides which one of Filament there is, 1.82 for now, the same on each platform.
It renders with WebGL 2 on the web, with Metal on macOS and iOS, and with Vulkan on Linux and Windows.
There is none for native macOS, so a project with the `macosArm64` target cannot depend on this module there.

On the web Filament is a WebAssembly of some 3 MB, loaded once the first scene is shown.
It is in no library, so [the gradle plugin](#the-runtime-of-filament) downloads it when the application is built.

### xemantic-ui-mesh

A 3D model needs no file: its shapes are worked out in common code, and written as a [glTF](https://www.khronos.org/gltf/) binary,
which Filament loads with its `gltfio`, and any other engine knowing glTF with its own loader:

```kotlin
val gold = Material(0xFFC44D, roughness = 0.14, metallic = 1.0)
val steel = Material(0xD5D6DE, roughness = 0.34, metallic = 1.0)

val glb: ByteArray = model {
    // what has a name is moved by it, once the model is loaded
    group("wheel") {
        part(plate(cog(teeth = 48, radius = 0.5), depth = 0.05, hole = 0.1, bevel = 0.006), gold)
    }
    part(slab(0.1, 0.1, 0.3), steel)
}
```

- `plate` is cut out along an outline of any shape, with `holes` of any shape, and its edges taken away by a `bevel` to catch the light.
  It throws an `IllegalArgumentException` if they cross each other, instead of making a broken shape.
- `slab` is a board with round corners, up to a coin or a pill, and `box`, `sphere` and `facets` are what they are called.
- `turned` is a profile turned around an axis, with a sharp edge at each point of a `crisp()` one.
- `wire` is bent along a path, as thick as it is told to be at each part of it.
- `cog` is the outline of a cogwheel, and `meshed` tells its angle from the one of the wheel turning it, so that the teeth are in the gaps.
- `circle`, `arc`, `rounded` and `grown` help with the outlines, `arc`, `frame` and `spiral` with the paths, `point`, `polar` and `move` with the places.

The vectors and the matrices are the ones of [openrndr-math](https://github.com/openrndr/openrndr), and the triangles of a plate come from its `openrndr-shape`.
Neither is published for iOS, so this module is not either.
There are no texture coordinates yet: a material is of a single color.

### xemantic-ui-storage

A `LocalStorage` is what an application keeps on the device of its user, to find it there the next time it starts.
It is a `MutableMap<String, String>`, as the [local storage](https://developer.mozilla.org/en-US/docs/Web/API/Window/localStorage) of a browser is,
which is the measure of what every platform can keep, and it is read and written at once, with no suspending:

```kotlin
val storage = browserLocalStorage()        // on the web
val storage = localStorage("com.example.app") // on the desktop, and on iOS

storage["language"] = "pl"
val language = storage["language"]
storage -= "language"
```

| Platform | Function                | Where it is kept                                             | What to know                                                        |
|----------|-------------------------|--------------------------------------------------------------|---------------------------------------------------------------------|
| web      | `browserLocalStorage()` | the local storage of the browser, a key being an item of it  | about 5 MB for an origin, shared by all the tabs showing it         |
| desktop  | `localStorage(name)`    | the node `name` of `java.util.prefs.Preferences` of the user | a key has 80 characters at most, a value 8192                       |
| iOS      | `localStorage(name)`    | the domain `name` of `NSUserDefaults`                        | the application declares the use of user defaults, see below        |

Outside a browser nothing like the origin of a page tells the applications of a device apart,
so the `name` is to be the one only this application uses, like its reversed domain name.

It is made for a handful of short texts, like the preferences of a user, not for the data of an application.
Anything else is kept as a text, for example as JSON written with `kotlinx.serialization`.

An iOS application using it reads the user defaults, which is one of the
[required reason APIs](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api) of Apple:
its `PrivacyInfo.xcprivacy` declares `NSPrivacyAccessedAPICategoryUserDefaults` with the reason `CA92.1`.
It is checked when the application is uploaded to the App Store, and the user is never asked anything.

### xemantic-ui-i18n

The texts of a component are held by a class with a property for each of them, like `NavigationStrings`,
and the component is given an instance of it, its `strings`, knowing nothing about languages.
Each property is named after its English text, so the code using it reads as what is shown:

```kotlin
aria.label = strings.`Main navigation`
```

Each language is an instance of its own, in a file of its own, in the `i18n` package of the module,
like `enNavigationStrings`, `deNavigationStrings` and `plNavigationStrings`.
A text missing in a translation does not compile, and none is looked up by a name which could be mistyped.
It is the same on the web and with Compose, and it is plain Kotlin, with no resource files to bundle.
An application keeps its own texts the same way:

```kotlin
// AppStrings.kt
@Suppress("PropertyName")
class AppStrings(
    val Settings: String,
    val `Sign out`: String
)

// i18n/PlAppStrings.kt
val plAppStrings = AppStrings(
    Settings = "Ustawienia",
    `Sign out` = "Wyloguj"
)
```

An application in a single language names the instances, and that is all there is to it:

```kotlin
navigation(viewModel, scope, strings = plNavigationStrings)
```

One in several languages puts them into `Translations`, by their language, the first of them being the default one.
The modules come with theirs, `NavigationStrings.translations` and `ThemeStrings.translations`, in English, German and Polish:

```kotlin
val translations = Translations(
    "en" to enAppStrings,
    "pl" to plAppStrings
)
```

The [gradle plugin](#xemantic-ui-gradle-plugin) writes them out of the files of the `i18n` package, as `AppStrings.translations`,
so that a language is added by adding its file, see [generateTranslations](#translations).
The class of the strings declares a `companion object` for it.

The language is picked once, when the application starts, and each of the translations is asked for it:

```kotlin
val language = pickLanguage(supported = AppStrings.translations.languages)
val strings = AppStrings.translations[language]

navigation(
    viewModel = browserNavigationViewModel(AppRoutes),
    items = listOf(NavigationItem(Settings, strings.Settings, "settings")),
    routes = AppRoutes,
    scope = scope,
    strings = NavigationStrings.translations[language]
)
```

| Function                    | What it does                                                                                           |
|-----------------------------|--------------------------------------------------------------------------------------------------------|
| `preferredLanguages()`      | the languages the user prefers, the most preferred one first, as BCP 47 tags like `pl` or `de-AT`      |
| `pickLanguage(supported)`   | the first of the preferred languages which is supported, or else the first of the supported ones       |
| `translations[language]`    | the translation of the language, or else the default one                                               |

| Platform | Where the preferred languages come from                                |
|----------|------------------------------------------------------------------------|
| web      | `navigator.languages`, the languages set in the browser, in their order |
| desktop  | the default `Locale` of the Java runtime                               |
| iOS      | `NSLocale.preferredLanguages`, the languages set on the device          |

A user preferring `de-AT` is shown `de`, the language of the regional variant.
A supported regional variant, like `pt-BR`, is shown only to a user preferring that very variant.

The supported languages are the ones the application itself is translated to:
`NavigationStrings.translations["fr"]` is the English one, so a language picked from a longer list than the modules have
leaves their texts in English, while a language picked for each of the translations apart would mix the languages on a screen.
An application in a language the modules are not translated to gives them strings of its own, like `NavigationStrings(…)`.

On the web the language picked is also the one to tell the browser, and a screen reader:

```kotlin
document.documentElement!!.setAttribute("lang", language)
```

With Compose the language is picked the same way, remembered, and the strings are passed down as parameters:

```kotlin
val language = remember { pickLanguage(supported = AppStrings.translations.languages) }
Navigation(
    viewModel = viewModel,
    items = items,
    icon = { icon, selected -> Icon(materialSymbol(icon, outlined = !selected), contentDescription = null) },
    strings = NavigationStrings.translations[language]
) {
    ThemeSwitcher(viewModel, strings = ThemeStrings.translations[language]) { /* the icon */ }
}
```

In a test the language is given, never picked: the one picked is the language of whoever runs the test.

How an instant is told by [xemantic-ui-time](#xemantic-ui-time) is not translated yet, it is in English.

### xemantic-ui-router

An application of a single page still has many locations, like `/settings/profile`,
each of them a link to share, and an entry of the history to go back to.
The `Router` keeps the page where it is while the location changes,
and tells the new location each time, for the application to show what is there.
On its own it is `Router { location -> … }`, and with a `NavigationViewModel` it is made by `viewModel.router(routes, scope)`,
which keeps the two in step, the [routes](#xemantic-ui-navigation) of the application telling what is at a location:

```kotlin
val viewModel = browserNavigationViewModel(AppRoutes) // at what is where the page was loaded at

val router = viewModel.router(AppRoutes, scope) // closed when the scope is cancelled

screens(viewModel, scope) { destination, scope ->
    // show what is there
}
```

The location is the path, the query and the fragment of the URL, like `/settings/profile?tab=keys#ssh`.
It changes when:

- a link of the page is clicked, anywhere in the page, the items of the navigation included,
- the user goes back or forward in the history,
- the application calls `router.navigateTo("/settings/")`,
  or `router.navigateTo("/not-found", replace = true)` for a location which going back should skip.

A link is left to the browser when it leads to another origin, has a `target` other than `_self`, or the `download` attribute,
when it is clicked with a modifier key, or with another button than the main one (opening a new tab),
when the application has prevented the click already,
and when it leads to a fragment of the very location, which the browser scrolls to on its own.

What a location means is for the application to tell, the router itself knows no routes.
As each location can be loaded directly, the server has to serve the page of the application at any of them —
the webpack development server does with [`historyApiFallback`](xemantic-ui-demo/webpack.config.d/devServer.js).
`router.close()` hands the links and the history back to the browser.

### xemantic-ui-test

A test of a Compose user interface finds a node by where it is in the tree of components, with a path of test tags:

```kotlin
@Test
fun `should switch to the dark theme`() = runComposeUiTest {
    setContent { App() }
    onNodeWithTagPath("screen:Home", "x-ui-theme-switcher").performClick()
    onNodeWithTagPath("screen:Home", "x-ui-theme-switcher").assertContentDescriptionEquals("Switch to light mode")
}
```

`onNodeWithTagPath` finds the node tagged with the last tag, within the one tagged with the tag before it, and so on.
A node is within another one at any depth, so a path names only the nodes telling where the node is.
It stands next to `onNodeWithTag` of Compose, which the module brings, and takes its `useUnmergedTree` as well.

| Function                    | What it does                                                                            |
|-----------------------------|-----------------------------------------------------------------------------------------|
| `onNodeWithTagPath(…)`      | finds the only node of the path, to act on, or to assert on                             |
| `hasTagPath(…)`             | matches the nodes of the path, for a finder or an assertion taking a matcher, like `onAllNodes` |

Each tag is one given in a source, with `Modifier.testTag(…)`: by the application to a screen of its own,
and by a Compose component of xemantic-ui to itself, starting with `x-ui-` and the name of the component,
like `x-ui-navigation-rail` or `x-ui-time`, as its documentation tells.
A text is asserted on the node found, instead of finding the node by it:
a text changes with the language, and easily stands twice, like the label of a destination being also the title of its screen.

The web needs no such function: there a CSS selector is the path.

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

xemanticUi {
    icons = listOf("menu", "dark_mode", "light_mode")
}
```

and `./gradlew generateMaterialSymbols` writes `build/xemantic-ui/material-symbols/material-symbols-outlined.woff2`,
with `material-symbols-outlined.css` next to it, the `@font-face` rule telling the font.
The font is downloaded again only when what the task is set up with changes.

There is nothing else to set up in an application with the `cssSupport` enabled, see [BeerCSS](#beercss) below:
the plugin adds the style sheet to what webpack bundles, and webpack takes the font it refers to,
so no script and no style sheet of the application imports it.
Without any icons listed the task is skipped, and nothing is added.

| Property   | Default                                 | What it is                                                                          |
|------------|-----------------------------------------|-------------------------------------------------------------------------------------|
| `icons`    | the ones of `xemanticUi`                | the names of the icons, as listed on [Material Symbols](https://fonts.google.com/icons) |
| `style`    | `Outlined`                              | or `Rounded`, or `Sharp`                                                            |
| `axes`     | none                                    | the variable axes kept in the font, like `mapOf("FILL" to "0..1", "wght" to "300..500")` |
| `font`     | `material-symbols-<style>.woff2`, as above | the font to write                                                                |
| `css`      | `material-symbols-<style>.css`, as above | the style sheet to write, the `@font-face` rule referring to the `font` relatively |
| `fontsApi` | `https://fonts.googleapis.com/css2`     | the Google Fonts endpoint, or a mirror of it                                        |

They are the ones of the task, set in `tasks.generateMaterialSymbols { … }`.
The task can be registered any number of times, for example once per style.
Such a task has no defaults, fails without icons, and its style sheet is for the application to import,
or to add to `styleSheets` of `generateWebpackConfig`:

```kotlin
tasks.register<GenerateMaterialSymbols>("generateFilledIcons") {
    icons = listOf("favorite")
    style = "Rounded"
    axes = mapOf("FILL" to "1")
    font = layout.buildDirectory.file("assets/fonts/filled-icons.woff2")
    css = layout.buildDirectory.file("assets/css/filled-icons.css")
}
```

#### Compose icons

With Compose there is no font: `materialSymbol` of [xemantic-ui-icon](#xemantic-ui-icon) draws a vector drawable.
The `generateMaterialSymbolDrawables` task downloads the outlined and the filled drawable of each icon listed in `xemanticUi`,
so an application lists its icons once, whatever it is displayed with.
A variant with icons of its own has them listed in its task instead.

There is nothing else to set up: the drawables are resources of the JVM and the native targets of the application,
and the web ones have the font alone. A build of a Compose application never downloads the font.

| Property       | Default                                            | What it is                                                              |
|----------------|----------------------------------------------------|-------------------------------------------------------------------------|
| `icons`        | the ones of `xemanticUi`                           | the names of the icons                                                  |
| `style`        | the one of `generateMaterialSymbols`               | `Outlined`, `Rounded` or `Sharp`                                        |
| `resources`    | `build/generated/xemantic-ui-material-symbols`     | the resource folder to write the drawables to                           |
| `drawablesApi` | `https://fonts.gstatic.com/s/i/short-term/release` | where Google Fonts has the drawables, or a mirror of it                 |

A library of components does not bring its icons to an application: they are listed by the application, as on the web.
Only its tests need them, from a `GenerateMaterialSymbolDrawables` task of its own, whose output is among the resources of the tests.

#### BeerCSS

[BeerCSS](https://www.beercss.com/) is usually loaded whole from a CDN, another third party.
An application of xemantic-ui bundles only the modules in use, from the `beercss` npm package:
each web component names the modules it is made of, which [xemantic-ui-beercss](#xemantic-ui-beercss) imports, and webpack follows the imports.

```kotlin
internal fun iconStyles() {
    beerCss(BeerCss.Elements.Icon) // xemantic-ui-beercss: the module, and the settings it is written on
}

public fun NodeBuilder<*>.icon(name: String) = i {
    iconStyles()
    +name
}
```

In `xemantic-ui-beercss` each module is an `external object` of its style sheet, referred to by the property naming it:

```kotlin
@JsModule("beercss/dist/cdn/elements/icon.css")
private external object ElementsIcon

public val BeerCss.Elements.Icon: BeerCssModule
    get() {
        ElementsIcon // referred to, as an import nothing refers to is not generated
        return module
    }
```

| What                          | Why                                                                                                    |
|-------------------------------|--------------------------------------------------------------------------------------------------------|
| an `external object`          | it becomes `import * as`; an `external val` becomes a default import, which a style sheet does not have, so webpack fails |
| an extension of `BeerCss.Elements` | compiled on its own, it is left out, with its import, when nothing names it; a member of the object is compiled with the object, and all the modules would be imported |
| named by the component        | no import is generated otherwise, and a component the application does not call brings no style sheet into the bundle |
| the settings, each time       | the modules depend on them: the icon is drawn in the `--font-icon` of `settings/global`, on top of `settings/reset`, and BeerCSS wants all the settings, never some of them, see [xemantic-ui-beercss](#xemantic-ui-beercss) |

A module many components name is bundled once.
The application names the modules it uses on its own the same way,
and imports its own style sheet, see [Styles.kt](xemantic-ui-demo/src/jsMain/kotlin/Styles.kt) of the demo.
It asks webpack for a style sheet next to the script:

```kotlin
kotlin {
    js {
        browser {
            commonWebpackConfig {
                cssSupport {
                    enabled = true
                    mode = "extract" // a style sheet next to the script
                }
            }
        }
        compilerOptions {
            target = "es2020" // ES modules, which webpack minifies across, and Long as bigint: a much smaller script
            freeCompilerArgs.add("-Xir-generate-inline-anonymous-functions") // experimental, a little smaller still
        }
    }
}
```

Compiled to ES2015 or above the script is made of ES modules, where there is no `require`:
`require("./css/app.css")` fails in the browser with `require is not defined`.

The [demo](#demo) is set up this way, see its [build.gradle.kts](xemantic-ui-demo/build.gradle.kts).

`xemantic-ui-beercss` imports the plain style sheets of BeerCSS, not the `.min.css` ones, readable in a development bundle:
the gradle plugin has the style sheets of a production bundle minified, as webpack minifies its script,
with the [css-minimizer-webpack-plugin](https://github.com/webpack/css-minimizer-webpack-plugin) it adds to the npm packages of the application.
An application setting up a `CssMinimizerPlugin` of its own in its `webpack.config.d` keeps that one alone.

#### The order of the modules

Webpack bundles the style sheets in the order the scripts import them in, which the Kotlin compiler decides,
and BeerCSS has no cascade layers: the order of its modules is its cascade.
The gradle plugin puts the modules in order with [beercss-order](xemantic-ui-gradle-plugin/src/main/resources/beercss-order),
a loader and a plugin of webpack shipped within it: there is nothing to set up in an application with the `cssSupport` enabled.
`generateWebpackConfig` writes the scripts into `build/xemantic-ui/beercss-order`,
and a config file setting them up into `build/xemantic-ui/webpack.config.d`, next to a copy of each file of the `webpack.config.d` of the project:
the config directory of the webpack tasks of Kotlin, bundling or serving the application.
A file of the project must not be named `xemantic-ui-beercss-order.js`, as the one generated is.
The webpack of the tests is not set up: Karma runs it, with the `webpack.config.d` of the project only.

| Part       | What it does                                                                                                   |
|------------|----------------------------------------------------------------------------------------------------------------|
| the loader | marks where each module of BeerCSS, and each style sheet of a component, begins and ends, also one imported by a style sheet; any other style sheet is left as it is |
| the plugin | sorts what is marked in each bundled style sheet, before it is minified, and takes the marks away              |

The bundled style sheet is in three parts, each written to win against the ones before it,
as of two rules as specific as each other the later one wins:

| Part                                | Told by                                         | In the order                                                          |
|-------------------------------------|-------------------------------------------------|-----------------------------------------------------------------------|
| the modules of BeerCSS              | their path in the `beercss` npm package         | of the `src/cdn/beer.css` file of the package installed               |
| the style sheets of the components  | the `xemantic-ui` folder they are in, see below | they were imported in                                                 |
| the rest, of the application        |                                                 | it was imported in, the style sheets `generateWebpackConfig` adds first |

So a rule of the application always wins against one of a component as specific as it is, whatever the scripts import first.
A module bundled twice is kept once.
Only the statements which have to lead a style sheet (`@charset`, `@import`, `@layer`) stay in front. The source map follows.
Only a single style sheet is put in order: the plugin warns when the modules are in more than one.
Without the gradle plugin the application still has all the modules, in an order which is not the one of BeerCSS.

#### The style sheets of the components

What a component needs on top of BeerCSS is a style sheet of its own, the `xemantic-ui/<name>.css` resource of its library,
like the one of the [tree](#xemantic-ui-tree), which its script imports as `./xemantic-ui/<name>.css`.
Webpack does not look into the libraries, so `collectComponentStyles` writes them
into `build/generated/xemantic-ui/xemantic-ui`, and the plugin has them among the resources of the application, with nothing to set up.
A library, with no `binaries.executable()`, does not get them: it would ship the style sheets of the components it depends on.

| Property     | Default                                          | What it is                                   |
|--------------|--------------------------------------------------|----------------------------------------------|
| `components` | the runtime classpath of the `js` target, if any | the libraries the style sheets are looked for in |
| `styles`     | `build/generated/xemantic-ui/xemantic-ui`        | the folder to write them to, which the task owns |

Without the plugin webpack fails with `Module not found` on the style sheet of the component.

#### The runtime of Filament

What [xemantic-ui-filament](#xemantic-ui-filament) runs on in a browser, a WebAssembly and its script,
is published only among the files of the [releases of filament-kmp](https://github.com/Erkko68/filament-kmp/releases),
and has to be of the very version of the library.
`downloadFilamentRuntime` downloads both files from there, and the plugin has them among the resources of the application,
with nothing to set up. Without the component in the application nothing is downloaded.

| Property    | Default                                                      | What it is                                     |
|-------------|--------------------------------------------------------------|------------------------------------------------|
| `version`   | the one of filament-kmp on the runtime classpath of the `js` target, if any | the release to download         |
| `releases`  | `https://github.com/Erkko68/filament-kmp/releases/download`  | where the releases are, or a mirror of it      |
| `resources` | `build/generated/xemantic-ui-filament`                       | the resource folder to write to, which the task owns |

#### Translations

`generateTranslations` writes the `Translations` of [xemantic-ui-i18n](#xemantic-ui-i18n)
out of the strings found in the `i18n` package: every `*Strings.kt` of an `i18n` folder in `src/commonMain/kotlin`
(or `src/main/kotlin`), each declaring a property named after its language and the type of the strings,
like `val plAppStrings = AppStrings(…)`.
Of `EnAppStrings.kt` and `PlAppStrings.kt` it writes `AppTranslations.kt`, to the same package, and of the same visibility:

```kotlin
private val appTranslations: Translations<AppStrings> = Translations(
    "en" to enAppStrings,
    "pl" to plAppStrings
)

val AppStrings.Companion.translations: Translations<AppStrings> get() = appTranslations
```

They are asked for as `AppStrings.translations`, an extension of the companion object of the strings,
so the class of the strings declares one, be it empty: `companion object`.

It needs no setup: the plugin adds the folder it writes to, `build/generated/xemantic-ui-i18n`,
to the `commonMain` source set of a Kotlin Multiplatform project (the `main` one of a Kotlin JVM project),
so the translations are there when the project is compiled — and in the IDE once it is built.
The regional variant `pt-BR` is named `ptBrAppStrings`, and each type of strings gets translations of its own.

`generateTestTranslations` does the same for the strings in the `i18n` package of the tests,
an `i18n` folder in `src/commonTest/kotlin` (or `src/test/kotlin`):
it writes to `build/generated/xemantic-ui-i18n-test`, a source folder of the `commonTest` source set (or the `test` one),
for translations to test with, which the application does not ship.

| Property          | Default                                      | What it is                                                   |
|-------------------|----------------------------------------------|--------------------------------------------------------------|
| `strings`         | `**/i18n/*Strings.kt` of the common sources  | the source files of the strings, one for each language       |
| `defaultLanguage` | `en`                                         | the language of the first translation, the others follow by the alphabet |
| `translations`    | `build/generated/xemantic-ui-i18n`           | the source folder to write the translations to               |

## Demo

[xemantic-ui-demo](xemantic-ui-demo) is a small application using all the modules together, in both variants:
the same screens, of the destinations listed once in [Destination.kt](xemantic-ui-demo/src/commonMain/kotlin/Destination.kt).

On the web it is an application of a single page:
its [build.gradle.kts](xemantic-ui-demo/build.gradle.kts) sets up the gradle plugin,
and webpack bundling and minifying all the style sheets into one, the ones imported by the components and by [Styles.kt](xemantic-ui-demo/src/jsMain/kotlin/Styles.kt),
its [Main.kt](xemantic-ui-demo/src/jsMain/kotlin/Main.kt) adds the navigation, and the router moving between its screens,
each of them a BeerCSS page replacing the one before in the `main` element,
and each screen is a file of its own, like [TimeScreen.kt](xemantic-ui-demo/src/jsMain/kotlin/features/TimeScreen.kt), telling the instants in every way.
To see it in a browser, reloaded on each change, run:

```shell
./gradlew :xemantic-ui-demo:jsBrowserDevelopmentRun --continuous
```

With Compose it is [App.kt](xemantic-ui-demo/src/composeMain/kotlin/App.kt), with the screens next to it.
To see it in a window on the desktop, run:

```shell
./gradlew :xemantic-ui-demo:run
```

Starting it with hot reload needs a JetBrains Runtime, see [DEVELOPMENT.md](DEVELOPMENT.md#run-the-desktop-demo-with-compose-hot-reload).

The variants below are not part of the build until they are stable, each is asked for with a Gradle property.

For iOS the demo is built as the `XemanticUiDemo` framework, its `MainViewController()` being what an Xcode project shows:

```shell
./gradlew -Pxemantic.ui.ios=true -Pxemantic.ui.demo.ios=true :xemantic-ui-demo:linkDebugFrameworkIosSimulatorArm64
```

On macOS it also runs without any JVM, as a native executable opening a window of AppKit —
a spike, Compose for native macOS being experimental:

```shell
./gradlew -Pxemantic.ui.macos=true :xemantic-ui-demo:runDebugExecutableMacosArm64
```

## Development

See [DEVELOPMENT.md](DEVELOPMENT.md) for the documentation conventions,
and for maintenance notes on updating the gradle wrapper and the project dependencies.
