# CLAUDE.md

This file captures only what cannot be inferred from the codebase itself.

## Rules for editing this file

Both developers and AI agents are expected to add entries as they encounter surprises.

- **Add an entry** when you encounter something unexpected: a build quirk, a non-obvious constraint, a dependency gotcha, or any behavior that would surprise the next agent or developer.
- **Add an entry** when a developer flags an anti-pattern produced by AI — describe the anti-pattern and the preferred alternative.
- **Do not** add codebase overviews, directory listings, or anything discoverable by reading the source.
- Keep entries concise: the lesson and its non-obvious *why*, grouped under a heading if a theme emerges.
  Name a symbol or test as a pointer, but don't restate what its source comment already says.

## Conventions

### Markdown authoring

Markdown files use [semantic line breaks](https://sembr.org/):
break a line after a sentence,
and optionally at clause boundaries within a long sentence,
so that diffs stay meaningful and reviewable.

There is no column width limit —
never reflow or hard-wrap a paragraph to fit some character count.
Modern editors soft-wrap Markdown visually,
see [DEVELOPMENT.md](DEVELOPMENT.md#markdown-soft-wrapping-in-the-ide) for how to enable it.

### Kotlin Multiplatform

- Code in `commonMain` ships to JVM, JS, Wasm and Native, so it must never reach for `java.*`, `javax.*` or any other JVM-only type (`java.util.ArrayDeque`, `File`, `Thread`, `System.currentTimeMillis`, …), even when dev runs default to `jvmTest`.
  Use the Kotlin stdlib equivalents (`kotlin.collections.ArrayDeque`, `kotlin.time.TimeSource`, `kotlinx.coroutines`), and isolate a genuinely JVM-only API behind `expect`/`actual`.
- `MutableMap.putIfAbsent` is JVM-only and not in the common stdlib.
  For "put only if the key is absent" use `getOrPutIfMissing(key) { value }` (Kotlin 2.4, `@ExperimentalStdlibApi`), not `getOrPut` — `getOrPut` also recomputes when the stored value is `null`, conflating "missing" with "null" ([KEEP-0457](https://github.com/Kotlin/KEEP/blob/main/proposals/stdlib/KEEP-0457-alternative-behavior-for-map-getOrElse.md)).
- Place `@OptIn(...)` at the narrowest scope — on the statement or expression using the experimental API, not on the enclosing function.
  Annotating the whole function silently opts every other call in its body into the same API, hiding future accidental usages.
- A backtick-quoted identifier (e.g. a test name) must not contain CR, LF, or any of ``` ` \ < > [ ] / . : ; * ? " | , # ( ) & ~ @ $ { } ```.
  The JVM accepts most of them, but Native and JS reject them with `Name contains illegal characters: …`, so the strict rules govern — keep to alphanumerics, `_`, `-`, space and `!`.

- A state exposed read-only is a property with an explicit backing field (`public val expanded: StateFlow<Boolean>` with `field = MutableStateFlow(…)` below it, see `NavigationViewModel`),
  never a pair of a private `_expanded` and a public `expanded = _expanded.asStateFlow()` — AI agents tend to write the pair.
  Within the class the property is the mutable flow itself; a parameter of the same name shadows it, so there it is `this.expanded.value`.

### Multiline strings

- In an indented multiline string (`"""…""".trimIndent()`) an empty line is indented as the text before and after it, never left empty —
  AI agents tend to leave it without any character.
  `trimIndent()` gives the same string either way, so the indentation only tells that the line belongs to the string.

### Web components

- A class or a custom property a web component adds of its own starts with `x-ui-` and the name of the component (`x-ui-tree-body`, `--x-ui-tree-gap`),
  never a bare word like `label` or `body` — AI agents tend to name them so.
  A scoped selector (`.node > .label`) keeps our rules in, but not the global `.label` rule of an application or another library out.
  The classes of BeerCSS, and the `klass` an application gives, stay as they are.
- A class an application adds of its own starts with `x-app-` (`x-app-feature-card` of the demo), never with the name of the application or a bare word:
  `x-ui-` is of the components, and neither is ever a class of BeerCSS.

### Tests

- The tests of a web module run in a headless Chrome (`jsBrowserTest`), not in Node.js: they need `document` and `Intl` with the time zone data.
- **Write the failing test first.**
  For any newly found bug, edge case or use case, add a test that reproduces it *before* touching the implementation, watch it fail, then make it pass.
  Add it at the narrowest level that exercises the behavior — an end-to-end test can pass while the bug hides in an untested combination.
  Scratch tests used to probe behavior are fine, but replace them with a named regression test before finishing.
- Tests keep the `// given`, `// when`, `// then` comment structure — AI agents tend to omit it.
  In a functional-style test where the setup is inlined into the action, `// given` may be omitted, but `// when` and `// then` stay.
- Assert a boolean expression with `assert(expr)` from `com.xemantic.kotlin.test` — it is power-assert-instrumented by the convention plugin in `build-logic`, so a failure prints every subvalue of the expression.
  Do not fall back to `assertEquals` / `assertTrue` / `assertNotNull` from `kotlin.test`, which discard that information.
- Several assertions on the same object go into one `subject should { have(expr) … }` block of `com.xemantic.kotlin.test` (see `NavigationViewModelTest`),
  instead of repeating the subject in a row of `assert(subject.…)` calls; `have` is power-assert-instrumented like `assert`.
- A test clicking a link must never let the browser follow it, or the page of the test (the Karma frame) is gone, and the run hangs:
  prevent the click in a listener on `window`, which runs after the code under test (see `clickGuard` in `RouterTest`).
  A test changing the location restores it with `history.replaceState` afterwards.
- Never assert on wall-clock time (a ratio or a bound) in `commonTest`: it runs on every target under whatever CI load there is, and fails with no code change.
  To guard against, say, quadratic backtracking, feed an input large enough that the regression hangs for minutes while the correct code takes milliseconds.
- A test of what picks a language gives it the language (see `App` of the demo), never the `pickLanguage(…)` default:
  that one is the locale of whoever runs the tests, so the texts asserted on would be English only on some machines.
- A test of a view (`ThemeSwitcherTest`, `ComposeThemeSwitcherTest`) asserts only what the view adds to its view model —
  a state becoming the document or the composition, an event becoming a call — one test per binding.
  The logic belongs to the test of the view model, and is not proven again through the view.
- `xemantic-ui-demo-e2e` drives the bundled web demo with Playwright, for what no test of a module can see:
  the style sheets and the font being at work, and the components being one application.
  It asks what the browser computed (a color, a box), never a class name, and has no screenshot comparison:
  Playwright for Java offers none, and the pixels differ between the machines.
  A box is measured only once what it is in has stopped moving (`settle()` in `DemoTest`): the drawer slides in,
  Playwright finds it visible at once, and two boxes measured on its way differ by where it was at each measurement.
  What a mask draws is no computed style: there the colors at some points of a screenshot are compared with each other (`drawn()` in `DemoTest`),
  after waiting for the mask, which the browser loads on its own time —
  and a drawing not served as `image/svg+xml` (`DemoServer`) is no image to it, the mask cutting out nothing, while its URL is still computed and fetched.
  It launches the Chrome of the machine (`setChannel("chrome")`), as `jsBrowserTest` does, instead of downloading a browser.
  A test written as `= demo { … }` returns what its last expression does, and JUnit silently skips a test not returning `Unit`:
  end it with an assertion, never with a call returning a value, like `screenshot(…)`.
- A Compose test goes back, as the back of Android or the swipe of iOS does, with a `DirectNavigationEventInput`
  added to the dispatcher of `LocalNavigationEventDispatcherOwner` (see `AppGoingBack` in `AppTest`):
  it is no click or key a test can perform.
- A mocked dependency is defined in the `// given` of each test case, and its interactions are verified in the `// then` (see `NavigationViewModelTest`) —
  AI agents tend to pull it out into a shared helper or field. The repetition is wanted: each test shows what it stubs and what it expects to be called.
- A test of what takes a storage gives it a mocked `LocalStorage`, never the `localStorage(name)` default of the application (see `App` of the demo):
  on the desktop that one is the real preferences of whoever runs the tests, so a run would depend on the one before it.

### Working with AI agents

- In Claude Code "auto mode", never commit on your own — leave the changes in the working tree so the developer can review the diff first, and commit only when explicitly asked.
- The copyright year range (e.g. 2025-2026) is applied on autosave — a new file uses only the current year.

## Known gotchas

- After upgrading the Gradle wrapper, `jvmTest` may fail with `NoSuchFileException: build/test-results/jvmTest/binary/in-progress-results-generic.bin`, because the results of the previous Gradle version are stale — delete `build/test-results` (or run `clean`) and retry.
- The `rootPackageJson` and `wasmRootPackageJson` tasks do not track yarn `resolution(...)` entries as inputs,
  so after changing them the lock files stay stale unless these tasks are forced with `--rerun`
  (rerun them together with `kotlinUpgradeYarnLock`).
- Dependabot alerts on `kotlin-js-store/yarn.lock` and `kotlin-js-store/wasm/yarn.lock` concern only the Kotlin/JS test tooling (mocha, karma, webpack),
  none of which ships in the published artifacts —
  dismiss them on GitHub as "vulnerable code is not actually used" instead of forcing versions via yarn resolutions,
  which pins majors the tooling never declared support for.
- The `Reporter option 'alsoWithHtml' has no effect` warning printed by JS/Wasm test tasks
  comes from JetBrains' own `kotlin-web-helpers` npm package ([kotlin-web-helpers#11](https://github.com/Kotlin/kotlin-web-helpers/issues/11)) —
  nothing in this build causes it and there is no knob to suppress it, so leave it alone.
- After a fresh Gradle daemon starts, the first build reports `configuration cache cannot be reused because file '.../caches/jreleaser/jreleaser/<version>/marker.txt' has changed` —
  the JReleaser plugin bumps a banner counter in that file behind Gradle's back on every configuration,
  so the cache is invalidated once per daemon lifetime and reused normally afterwards; it is harmless.
- `versionCatalogUpdate` reports `invocation of 'Task.project' at execution time is unsupported with the configuration cache` and discards the cache entry —
  the version-catalog-update plugin is not configuration-cache compatible yet; the task still updates `libs.versions.toml` correctly, so ignore the warning.
- `versionCatalogUpdate` deletes a version no library or plugin refers to, such as the one of an npm package read with `libs.versions.….get()`,
  and the build script using it no longer compiles — name such a version in the `keep` block of the root `build.gradle.kts`.
- ABI validation uses the Kotlin Gradle plugin's built-in `abiValidation()`, not the standalone binary-compatibility-validator plugin, so `apiDump` / `apiCheck` do not exist —
  after an intended public API change run `./gradlew -Pxemantic.ui.ios=true updateKotlinAbi`, which rewrites both `api/*.api` (JVM) and `api/*.klib.api` (all non-JVM targets); `check` runs `checkKotlinAbi`.
  Run `updateKotlinAbi` in a Gradle invocation of its own: together with `build` / `check` it fails with `Property has implicit dependency`, as `checkKotlinAbi` reads the file being rewritten.

- A Kotlin Gradle plugin applied by a module (`kotlin.jvm`, `kotlin.multiplatform`) has to be declared with `apply false` in the root `build.gradle.kts`:
  `build-logic` already puts the Kotlin Gradle plugin on the classpath, so a module requesting it with a version on its own fails with
  `the plugin is already on the classpath with an unknown version`.
- `xemantic-ui-demo` applies the `com.xemantic.ui` plugin of this very build, which a build can only get from its build logic:
  `build-logic/xemantic-ui-plugin` compiles the sources of `xemantic-ui-gradle-plugin` a second time, with the Kotlin embedded in Gradle.
  It is a project of its own, as the `kotlin-dsl` plugin of `build-logic` turns an `Action` lambda into one with a receiver, breaking `{ task -> }` —
  so the plugin sources must also compile with that older Kotlin,
  and a dependency of the gradle plugin is declared a second time there (`xemantic-kotlin-core`).
- Mokkery is a compiler plugin made for one Kotlin version (3.7.0 needs Kotlin 2.5.0 at least, and each Kotlin release tends to break the one before):
  `kotlin` and `mokkeryPlugin` of `libs.versions.toml` are bumped together, after checking the Mokkery release notes.
  Only a module whose tests mock applies it (`alias(libs.plugins.mokkery)`), not the convention plugin of `build-logic`:
  it is a compiler plugin running over the tests of every module it is applied to.
- A task registered in a build script is given a `group` and a `description` (see `composeDrawables` of the demo):
  IntelliJ warns about a task without a description, and `./gradlew tasks` does not list one without a group — AI agents tend to leave both out.
- The Gradle configuration cache is enabled (`gradle.properties`), so a task action (`doLast { … }`) must not call a function declared in the build script — the script object is not serializable.
  Inline the logic or move the helper into `buildSrc` / an included build, and register tasks with `tasks.register(...)` rather than the `by tasks.registering` delegate.
- A `Regex` used with `matches()` in `commonMain` must be explicitly anchored (`^(?:a|b)$`) when it contains a top-level alternation:
  Kotlin/JS resolves `matches` through the leftmost match, so the first branch wins on a prefix and the whole-input check fails (`0x1F` matched `[0-9]+|0x[0-9a-fA-F]+` as `0`) — the JVM backtracks across the branches and never shows it,
  so a JVM-only test run is not enough evidence for a regex change.
- A `commonMain` `Regex` applied to untrusted input must not repeat a group (`(?:_?[0-9])*`):
  `java.util.regex` matches each repetition one stack frame deeper, so a few thousand repetitions throw `StackOverflowError` — an `Error` nothing catches.
  Repeat a character class instead (`[0-9_]*`) and check what the group expressed by hand.

- A module with both a web (`js`) and Compose targets limits the Compose compiler to the Compose ones (`composeCompiler { targetKotlinPlatforms }`):
  applied to `js` it fails with `The Compose Compiler requires the Compose Runtime to be on the class path`, and the web variant is not to depend on that runtime.
  The set includes `KotlinPlatformType.common`, the platform of a shared source set like `composeMain`:
  Gradle compiles without it, but IntelliJ reports `Cannot access class 'androidx.compose.runtime.internal.ComposableFunction0'` on every composable lambda there.
- The `KLIB loader: The same 'unique_name=…' found in more than one library` warnings of the iOS metadata compilations
  come from Compose itself depending on both the JetBrains and the androidx build of the lifecycle and savedstate libraries — nothing in this build causes them.
- The hundreds of `warning: could not open '….konan/…/ios_simulator_arm64-gSTATIC-system/….a(….a.o)'` lines of a `linkDebugTestIosSimulatorArm64` task
  come from `dsymutil`, run by Kotlin/Native after the link, and the files are there:
  the prebuilt stdlib and platform caches carry relative debug paths, so the linker of Xcode records them as `N_AST` instead of `N_OSO` entries, which `dsymutil` cannot read.
  Only the debug info of the stdlib is missing from the `.dSYM` of a test binary — leave them alone.
  `disableNativeCache(…)` silences them, but links each test binary in two minutes instead of three seconds, with a warning of its own.
- The default build is the development one, of the web and the JVM targets only:
  the iOS targets of the modules need `-Pxemantic.ui.ios=true`, which the workflows of GitHub pass.
  A module with iOS targets validates its ABI only then (`if (ios) abiValidation()`), so without the property it has no `checkKotlinAbi` and no `updateKotlinAbi` at all:
  the klib dump names its targets, and Kotlin 2.5 can no longer leave the klibs out of the validation.
  A change to a public API, or to `appleMain` of a module, is to be built once with the property before it is pushed.
- The demo builds only its web and desktop (JVM) variants: the iOS one needs `-Pxemantic.ui.demo.ios=true` next to `-Pxemantic.ui.ios=true`,
  and the native macOS one, a spike, `-Pxemantic.ui.macos=true`, which also adds the `macosArm64` target to the modules.
  A change to `composeMain` of the demo is to be compiled once with these properties: the default build does not see it there.
- The demo links only the debug iOS framework: linking the release one is part of `build` otherwise, takes minutes, and failed with `Java heap space` when the Gradle daemon had `-Xmx2g` (not tried again with the `-Xmx4g` of `gradle.properties`).
- A Compose test selects a node to act on by a path of test tags, written out in the test, with `onNodeWithTagPath(…)` of `xemantic-ui-test` (see `AppTest`):
  `onNodeWithTagPath("screen:Features", "link:TIME")` tells where the node is in the tree of components, and each tag is found in a source.
  AI agents tend to select by a text or a role behind a helper like `card("Time")`, which has to be read to know what is clicked.
  A tag a component of a module adds starts with `x-ui-` and the name of the component, like its classes on the web; the texts are asserted on the node found.
- In a Compose test `onNodeWithText` fails when the text stands twice, which it easily does without being seen:
  the brand of `Navigation` is also on top of the closed drawer, and the title of a demo screen repeats the label of its destination.
- A module of the same build is on the `jsRuntimeClasspath` as the folder of its compiled code, without its resources —
  only a published one is the klib with them. The gradle plugin asks for the `org.jetbrains.kotlin.klib.packaging=packed` variant (`webComponents` in `XemanticUiPlugin`)
  to find the `xemantic-ui/*.css` resource of a component in both cases.
- Within a `NodeBuilder` receiver a local `val main = main(…)` is not what `main { … }` refers to:
  the function of the builder wins over `invoke` on the value, and adds another element instead of filling the one kept.
  It compiles and no test of a module sees it — name the value otherwise.
  The other way round with an extension of the builder, like `icon(…)` of `xemantic-ui-icon`: a local `var icon` wins over it,
  and `icon("settings")` is the `invoke` of the value, failing with `'NodeBuilder<HTMLElement>.() -> Unit' was expected`.
- `NavDisplay` of the JetBrains Navigation 3 has no transition at all by default on the desktop, the web and macOS
  (`EnterTransition.None`, see `NavDisplay.desktop.kt` of `navigation3-ui`), and the push of iOS only there:
  a screen replaced at once is no bug of ours, and the transitions are given to it (`rememberScreenTransition` of the demo).
  The key of a `NavEntry` is private, so a transition asks the metadata of the entry for its destination (`DestinationKey`).
- The logo of the demo is one file, `xemantic-ui-demo/src/brand/logo.svg`, a folder of neither variant:
  the web one has it among its resources, a mask in `css/app.css`, and the `composeDrawables` task copies it, with the drawings of the features next to it, to where a drawable of Compose is looked for.
  Compose draws it with `painterResource`, but with a `DrawableResource` written by hand (`drawable(…)` of `common/Drawable.kt`):
  the gradle plugin of Compose generates the `Res` class into `commonMain`, which is also the web variant, not depending on Compose,
  so with the library on `composeMain` alone it generates none, while still packaging the resources.
- The icons of `materialSymbol` are in no module: `generateMaterialSymbolDrawables` of the gradle plugin writes them into the resources of the application,
  under the `composeResources/com.xemantic.ui.icon` folder the function looks in, from the list of `xemanticUi { icons }`.
  Compose reads, and copies next to an iOS framework, all the resources of a Kotlin source set, not only the ones of its own `composeResources`, so this needs none of its API.
  A module of components calling `materialSymbol` lists its icons for its tests alone (`generateTestIcons` of `xemantic-ui-navigation`), and the README names them for the applications to list:
  a plain resource folder of a library reaches an application only on the JVM, never on iOS.
- The iOS tests read the resources from `build/bin/<target>/debugTest/compose-resources`, which a `Copy` task fills and never empties:
  a drawable removed is still found there, and the test passes, until the folder is deleted.
- The SVG painter of Compose takes the size of a drawing from the `width` and `height` of the file, never from its `viewBox`:
  a file with a `viewBox` alone is drawn squeezed into a square in the middle of its box, which no test of bounds sees.
- `NavDisplay` keeps the entry of a screen it already shows, with what its content captured when the entry was made:
  what changes while the user stays at a screen, like the texts of another language,
  is read by the content as a state (`rememberUpdatedState`, see `Screen` in `App` of the Compose demo), or the screen stays as it was.
- A destination below another has no menu button on the top app bar of a small window, the back arrow being in its place:
  a test of the drawer starts at the top level (`Place.Settings`, not `Place.Profile`), or `x-ui-navigation-menu` is not there.
- Within the `banner` role Playwright finds also the `header` of the drawer, still there to a screen reader while it slides out:
  an e2e test of a small window asks `body > header` for the top app bar after the drawer was open.
- A place of an application is a type of its own (`D` of `NavigationViewModel<D>`), never a location string, in common code and in Compose:
  only the web has addresses, told by the `Routes` of the application, in `jsMain`.
  The router does not rewrite the address when the view model is already at what the routes find there (see `router` in `Navigation.js.kt`):
  moving to `/a?tab=x#y` would otherwise be answered with a second history entry for `/a`.
- The flows of events of xemantic-kotlin-js (`keyDowns`, `clicks`, `events(…)`) listen as passive, where `preventDefault()` is silently ignored:
  what prevents the default is a handler of the element (`onClick`, `node.onkeydown`), or `listen(…)`.
  `onEach { … }.launchIn(scope)` in turn shows nothing before returning in a scope which dispatches, like the one of a page (see `show` in `ThemeSwitcher.js.kt`).
- `collectLatest` does not show the value of now before returning, even in a coroutine launched `UNDISPATCHED`:
  it hands each value over through a coroutine of its own, starting only once the scope dispatches.
  What has to be in the document at once collects with `collect`, and cancels what it replaces by hand (see `screens`).
- The modules of BeerCSS are sensitive to their order (no `@layer`, no `:where`), and `beer.css` does not have them by the alphabet (`table` before `tab`):
  `beercss-order` reads the order from the `src/cdn/beer.css` of the npm package installed.
- BeerCSS colors `.secondary-container > a.active` with `--secondary`, a much stronger color than the container:
  a helper color class marking an active item goes on the link itself, never on its parent (see the drawer of `navigation`).
- BeerCSS takes the pointer away from all there is in a `summary` (`summary > * { pointer-events: none }` of `elements/expansion`):
  a button there is dead until a rule gives the pointer back to it (see the actions of `xemantic-ui-tree.css`),
  and Playwright never clicks a text within a `summary` — it waits for the text to receive the pointer — so a test clicks the `summary` itself.
- A web component names the modules of BeerCSS it is made of in its script (`iconStyles()` of `xemantic-ui-icon`), as `beerCss(BeerCss.Elements.Icon)` of `xemantic-ui-beercss`, which brings the settings as well,
  and the function naming them is called by what adds the component: a module nothing names is no import at all.
  There is no list of modules in use to keep anywhere else — AI agents tend to add a class of BeerCSS without naming its module,
  which no test of the module sees, as another component of the demo usually brings it.
- A module of BeerCSS is an extension property of `BeerCss.Elements` or `BeerCss.Helpers` (`BeerCssModules.js.kt`), never a member of these objects:
  a member is compiled with its object, so naming a single module would import all of them, into every application, which no test of a component sees.
  The list is written by hand, and `checkBeerCssModules`, part of `check`, compares it with the `beercss` npm package installed.
  The scripts are bundled in an order of their own: only an application with the `com.xemantic.ui` gradle plugin, whose `beercss-order` plugin of webpack sorts them, has the modules in the order of BeerCSS.
- `beercss-order` tells the style sheet of a component only by the `xemantic-ui` folder it is in, and puts it after BeerCSS, before all the rest:
  a style sheet of an application in a folder of that name is no longer the last one, and loses against its other ones.
- The font of the icons is in the bundle with no import of it anywhere: `generateWebpackConfig` puts its style sheet in front of the entry of webpack (`addStyleSheets`).
  In front, never after: the exports of a bundle are the ones of the last module of its entry.
  The `generateMaterialSymbols` task of the plugin is skipped without icons, as every webpack task depends on it, while one registered by a build script fails.
  The webpack of the tests bundles such an import with no loader, so a module depending on the component needs no `cssSupport`,
  but the styles are in the document of a test only with it (the `style-loader`), see `IconTest`.
- The style sheet of a component (`xemantic-ui-tree.css`) is imported as `./xemantic-ui/<name>.css`, relative to the compiled script:
  it is there in the tests of the module itself, its own resources, but in an application only as the gradle plugin has the output of `collectComponentStyles` among its resources, and never in those of a library (`isWebApplication`) —
  another module of this build using such a component in its tests would fail with `Module not found`.
- The scripts of `beercss-order` are resources of the gradle plugin, required by webpack from where `generateWebpackConfig` writes them, by an absolute path:
  no npm package, as yarn copies one depended on as a folder into `build/js/node_modules` only once, and a change to it was not in the build.
  Their tests (`beerCssOrderTest`, part of `check` of the gradle plugin) are of Node.js, in `src/test/js`.
- The gradle plugin replaces the config directory of a webpack task of Kotlin through `webpackConfigApplier`, by reflection (see `WebpackConfigDirectory`):
  Kotlin reads a single directory, and has no public way to add a script to the `webpack.config.js`.
  The task still tells the `webpack.config.d` of the project as its input, and Karma, running the webpack of the tests, is not reached at all.
- The development and the production bundle of the demo (`jsBrowserDevelopmentWebpack`, and `jsBrowserDistribution` or the e2e tests) are built in Gradle invocations of their own:
  together they fail with `Property has implicit dependency`, as both compile into the same `build/js/packages` folder.
  After a development build the production webpack may fail with hundreds of `export '…' was not found in './kotlin-kotlin-stdlib.mjs'`:
  the development script is still in that folder, and Gradle takes the production one for up to date —
  run `:xemantic-ui-demo:jsProductionExecutableCompileSync --rerun` once.
- `BeerCssModules.js.kt` imports the plain style sheet of a BeerCSS module (`elements/icon.css`), never the `.min.css` one — AI agents tend to reach for that one:
  the gradle plugin has the style sheets of a production bundle minified (`minifyStyleSheets` of `beercss-order`), to the very same bytes,
  and the plain one is readable in a development bundle.
  The version of the `css-minimizer-webpack-plugin` it adds to the npm packages of an application is a constant of the plugin (`CSS_MINIMIZER_VERSION`),
  in no version catalog, so `versionCatalogUpdate` does not bump it.
- The banner comments webpack writes above each module of a development style sheet stay where they were when `beercss-order` sorts the modules,
  so they name the wrong modules, and carry the path of the loader — the order is told by the rules, never by them.
- BeerCSS positions every element, and has it inherit the round corners of what it is in (`* { position: relative; border-radius: inherit }`):
  what is positioned absolutely is within its parent, not within the card meant, until the ones between are `static`,
  and what fills a card from edge to edge is round at all of its corners until told otherwise.
- Playwright clicks no element another one covers — it waits for it to receive the pointer, and times out —
  so a layer drawn over a card takes no pointer (`pointer-events: none`, see `.x-app-feature-card::after` of `css/app.css`).
- A card of the web demo leading somewhere is told the `NavigationViewModel` and navigates when clicked (`featureCard`), as the Compose one does:
  no link of its title stretched over it — AI agents tend to reach for that one — so it is a `link` by its role, and no `article`, to a test.
- The ripple of BeerCSS is the only helper with a script next to its style sheet: `beerCssRipple()` of `xemantic-ui-beercss` brings both,
  an import of `helpers/ripple.css` alone only tints what the pointer is over.
  It is called once, by the `main` of the application, never by a component, unlike every other module of BeerCSS:
  a component only marks its elements with the `ripple` class, and its own tests see neither the tint nor the ripple.
  The layer and the ripple fill the element of the `ripple` class, also the item of a collapsed rail, a square over its icon and its label:
  `xemantic-ui-navigation.css` keeps both within the pill of the icon.
  No component names `helpers/wave` (`.wave`, and every `button`, `.button` and `.chip` not of a `ripple` class):
  each button, chip and link of a component, and of the demo, is of the `ripple` class — one without it has no feedback at all.
- The row of BeerCSS (`.row`, formatted like `nav`, with its `max` and `tiny-space`) is in `elements/navigation`, not in a helper,
  while the `vertical` class having it one below another is in `helpers/direction`.
- BeerCSS draws the circle of a radio button with the font of the icons (`radio_button_unchecked`, `radio_button_checked`):
  both are named among the icons of `xemanticUi`, or the names are spelled out next to each label.
- The glyph of a Material Symbol starts some 3 pixels within the box of its icon, 4 of `home`:
  what is to be in line with the icons, like the headline of the drawer, is in line with what is drawn of them, not with their boxes —
  an e2e test compares the drawings (`drawnFrom()` in `DemoTest`), the boxes being equal while the eye sees a step.
- The backdrop of a BeerCSS dialog opened as a popover is styled by `elements/overlay`, not by `elements/dialog` —
  without that module the page behind a drawer is not dimmed.
- All the views of `filamentView` share one engine (`FilamentStage`), as a browser takes the oldest WebGL context of a page away once there are more than some 16:
  the canvas in the page is a two-dimensional one, and asking it for `webgl2` gives `null`.
  The WebGL one is empty once the browser has shown its frame, so it is copied from within the same animation frame callback.
- On the JVM a failed precondition of Filament aborts the process instead of throwing, so a test run ends with exit value 134, and the reason only in its output:
  met with an engine used from another thread than the one it was made on (`This thread has not been adopted`).
- A `FilamentView` asks for a frame after each frame, so a Compose test showing one is never idle: it sets `mainClock.autoAdvance = false`,
  and gives the view an engine of `Backend.NOOP`, as the machines of the workflows have no graphics card — so no test of the demo opens its Filament screen.
- The scene at the top of the home screen of the Compose demo is given to `App` by the `main` of the desktop (`homeScene`), never a default of `App`:
  each test of `AppTest` starts at home, and none would ever be idle.
- Filament fades the reflections of a glTF material of `alphaMode` `BLEND` as much as its color, so glass has no shine of its own:
  the glass of the demo has shaders of ours (`Glass.kt`), put on the parts of the models by the names of their materials.
- The shaders are written in `src/jvmMaterials` of the demo, and compiled by the build (`compileFilamentMaterials`) into Kotlin sources, one for each variant:
  a compiled material is of one version of Filament, and of the graphics APIs named, the web needing `MOBILE` and `OPENGL`.
  A variant left out by `variantFilter` is missing only once a scene needs it, like fog.
- Glass of `RefractionMode.SCREEN_SPACE` shows only what is opaque behind it: other glass there is gone, also what blends.
  So the wall of the bulb, with more glass within, is a `TRANSPARENT` one, bending nothing.
- `TransformManager.getChildren` of filament-kmp ends the process when given an empty array: ask `getChildCount` before.
- What is in the group of a `Lamp` casts no shadow, not even in the sun: so close to the light it would darken the whole scene.
  The sun of the demo casts shadows, on the web and the desktop: in the iOS simulator those turned the whole scene black.
- `Renderer.readPixels` gives the rows from the top with Metal, and from the bottom with OpenGL: a picture upside down is no bug of the scene.
- A skybox seen by a camera in parallel (`parallelHeight`) is drawn as if it was on the near plane:
  the closer that one, the wider the piece of the sky (`near` of `isometric` in `Illustration.kt`), while the models only have to be behind it.
- A scene without a skybox leaves what it does not cover of a render target as it was, and such a pixel may be no number, which blending keeps even under what is opaque:
  the renderer of `SkyStage` clears it. A color of `gltfio` not told (`baseColorFactor`) is black, not white,
  and the colors of vertices are to be multiplied by their alpha already, or a soft edge shines.
- The irradiance of an `IndirectLight` cannot be changed, only its intensity: another one is to be made.
- Filament takes a single directional light: a second one is ignored, while a point light, like the one of the bulb, is no such one.
- The ground of the home scene reflects nothing (`reflectance` of 0 in the `grid` material), or all of it would change at once with a cloud passing by: seen in parallel, it reflects a single point of the sky.
- A flat metal seen in parallel reflects a single point of the sky, so it is of a single color:
  the normals of a `plate` are bent a bit (`dome`), or it looks like cardboard.
- The triangulation of `openrndr-shape` does not fail on outlines crossing each other: it takes a point nearby for the crossing, giving wrong triangles.
  `plate` compares the areas and throws, which usually means a `bevel` wider than half of the teeth of a `cog`, or of the wall around a hole.
- What is rendered into a side of a cube map is upside down everywhere but with OpenGL, so on the desktop and not on the web:
  the camera is scaled by -1 there (`SkyStage` of the demo), and a change to it is to be looked at on both.
- The `baseColorUvMatrix` of the materials of `gltfio` is given row by row, unlike the other matrices of Filament:
  the other way round a shift is silently ignored, while the scale still works.
- Filament dithers each frame in another way, so no two screenshots of a scene standing still are equal: a test compares averages of areas.
- filament-kmp has no `macosArm64` target, and openrndr-math no target of Apple at all, not even iOS:
  so `xemantic-ui-mesh` has no iOS targets even with `-Pxemantic.ui.ios=true`, and its ABI is validated in every build,
  and what uses them in the demo is in `filamentMain`, of the web and the desktop variant alone, never in `commonMain` or `composeMain`.
- `Matrix44` of openrndr-math goes row by row in `toDoubleArray()`, and its angles are in degrees,
  while glTF and Filament have a matrix column by column (`columns` of `xemantic-ui-mesh`).

## Anti-patterns to avoid

- Do not add content to this file that is already discoverable by reading the source or build scripts — that inflates context without adding signal, reducing AI agent task success rates (see [arxiv 2602.11988](https://arxiv.org/abs/2602.11988)).
