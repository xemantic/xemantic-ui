# Development

Notes for working on this project itself:
the conventions its documentation follows,
and the tooling and dependency updates worth doing from time to time.

## Update gradlew wrapper

```shell
./gradlew wrapper --gradle-version latest --distribution-type bin
```

## Update all the dependencies to the latest versions

All the gradle dependencies are managed by the
[libs.versions.toml](gradle/libs.versions.toml) file in the `gradle` dir.

To resolve the latest versions,
and apply them automatically to [libs.versions.toml](gradle/libs.versions.toml),
run the [version-catalog-update](https://github.com/littlerobots/version-catalog-update-plugin) plugin:

```shell
./gradlew versionCatalogUpdate
```

To review and pick the updates one by one instead of applying them all,
use the interactive mode:

```shell
./gradlew versionCatalogUpdate --interactive
```

then apply the staged changes with:

```shell
./gradlew versionCatalogApplyUpdates
```

> [!NOTE]
> The plugin is configured in [build.gradle.kts](build.gradle.kts)
> to preserve the manual ordering of `libs.versions.toml` (`sortByKey = false`),
> and to keep the version constants which have no `version.ref` and would otherwise be removed as unused:
> `kotlinTarget`, `javaTarget`, and the versions of the npm packages of the demo.

## Build all the targets

A plain `./gradlew build` is the development build: the web (`js`) and the desktop (`jvm`) targets only.
The iOS targets of the modules are built by the workflows of GitHub, for a pull request, `main` and a release,
which ask for them with a Gradle property, and so does a developer before pushing a change to what is specific to iOS:

```shell
./gradlew -Pxemantic.ui.ios=true build
```

On a Mac it also runs the tests on the iOS simulator, which the Linux runners of GitHub cannot: they only compile the iOS targets.

The ABI of a module with iOS targets is validated only in such a build, as its dump names them.
After an intended change to a public API update the dumps with the property as well, in a Gradle invocation of its own:

```shell
./gradlew -Pxemantic.ui.ios=true updateKotlinAbi
```

To have the iOS source sets (`appleMain`) in the IDE, set `xemantic.ui.ios=true` in `~/.gradle/gradle.properties`.

## Run the desktop demo with Compose Hot Reload

The demo can be started with [Compose Hot Reload](https://github.com/JetBrains/compose-hot-reload),
which applies a code change to the running window,
either with the gutter icon next to `main` in the IDE, or with:

```shell
./gradlew :xemantic-ui-demo:hotRunJvm --mainClass com.xemantic.ui.demo.MainKt
```

Hot reload runs only on a [JetBrains Runtime](https://github.com/JetBrains/JetBrainsRuntime), version 25 by default,
and no other JDK will do, whatever its version.
Without one, the task fails with:

```
Failed to find suitable JetBrains Runtime 25 installation on your system
```

IntelliJ IDEA comes with a JetBrains Runtime, in the `jbr` folder of its installation,
but Gradle does not look for a JDK there.
Tell Gradle where it is in your own `~/.gradle/gradle.properties`,
not in the one of the project, as the path differs from machine to machine.
On macOS it is:

```properties
org.gradle.java.installations.paths=/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home
```

Alternatively, let Gradle download a JetBrains Runtime, with this line in the same file:

```properties
compose.reload.jbr.autoProvisioningEnabled=true
```

> [!NOTE]
> The plain `./gradlew :xemantic-ui-demo:run` needs none of it:
> it starts the demo on the JDK of the build, without hot reload.

## Redraw the icons of the web demo

The icon of the browser tab is a drawing, `xemantic-ui-demo/src/jsMain/resources/favicon.svg`.
The two files next to it are the same drawing as pixels, and are redrawn by hand whenever it changes,
with [librsvg](https://wiki.gnome.org/Projects/LibRsvg) and [Pillow](https://python-pillow.github.io/):

```shell
cd xemantic-ui-demo/src/jsMain/resources
rsvg-convert -w 32 -h 32 favicon.svg -o /tmp/favicon.png
python3 -c "from PIL import Image; Image.open('/tmp/favicon.png').save('favicon.ico', sizes=[(32, 32)])"
sed 's/ rx="260"//' favicon.svg | rsvg-convert -w 180 -h 180 -o /tmp/apple-touch-icon.png
python3 -c "from PIL import Image; Image.open('/tmp/apple-touch-icon.png').convert('RGB').save('apple-touch-icon.png', optimize=True)"
```

`apple-touch-icon.png` is drawn without the round corners, and without transparency:
iOS rounds the icon of a home screen itself, and shows what is transparent as black.

## Documentation conventions

All the Markdown files in this project are authored with
[semantic line breaks](https://sembr.org/).
Each sentence starts on its own line,
and long sentences may be split further at clause boundaries.
This keeps `git diff` and code review focused on the sentence that actually changed,
instead of on a whole reflowed paragraph.

There is no maximum line length,
and paragraphs are never hard-wrapped to a fixed column.
Line length is a rendering concern,
so it is left to the editor.

### Markdown soft wrapping in the IDE

**IntelliJ IDEA**:
`Settings` → `Editor` → `General` → `Soft Wraps`,
enable `Soft-wrap these files` and make sure the mask contains `*.md`
(the default mask already does).
To toggle it for the file at hand only,
use `View` → `Active Editor` → `Soft-Wrap`.

**VS Code**:
add the following to your `settings.json`:

```json
{
  "[markdown]": {
    "editor.wordWrap": "on"
  }
}
```

Alternatively toggle it for the current file with `Alt`+`Z` (`Option`+`Z` on macOS).