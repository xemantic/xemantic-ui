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

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.compose)
    // the mocks of the tests: applied to the test source sets only, with its runtime added to them
    alias(libs.plugins.mokkery)
    // in an application: id("com.xemantic.ui") version "…"
    id("com.xemantic.ui")
}

description = "An application showing how the modules of xemantic-ui are used together"

kotlin {

    // the iOS framework of the demo is not built unless asked for with -Pxemantic.ui.demo.ios=true, next to -Pxemantic.ui.ios=true
    val ios = providers.gradleProperty("xemantic.ui.demo.ios").orNull == "true"
    // the native macOS executable, a spike, is not built unless asked for with -Pxemantic.ui.macos=true
    val macos = providers.gradleProperty("xemantic.ui.macos").orNull == "true"

    compilerOptions {
        // as in the modules, where the convention plugin of build-logic sets it
        freeCompilerArgs.add("-Xcontext-sensitive-resolution")
    }

    // the web variant, made of BeerCSS elements
    js {
        browser {
            commonWebpackConfig {
                // the style sheets imported by Main.kt are bundled into a single one, next to the script
                cssSupport {
                    enabled = true
                    mode = "extract"
                }
            }
        }
        binaries.executable()
        compilerOptions {
            // modern JavaScript, ES modules included: the bundle is much smaller, as the minifier sees across the modules,
            // and with ES2020 a Long is a native bigint instead of an object of the standard library
            target = "es2020"
            // a lambda stays where it is passed, instead of becoming a named function of the module:
            // experimental, about 0.5% of the bundle
            freeCompilerArgs.add("-Xir-generate-inline-anonymous-functions")
        }
    }

    // the desktop variant, made of Compose components
    jvm {
        // not the Java of the build: the demo also starts on an older one, like the JetBrains Runtime of hot reload
        compilerOptions {
            val javaTarget = libs.versions.javaTarget.get()
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(javaTarget)
            freeCompilerArgs.add("-Xjdk-release=$javaTarget")
        }
        // what compiles the materials of Filament while the demo is built, and is no part of it
        compilations.create("materials") {
            defaultSourceSet.dependencies {
                implementation(libs.filament.filamat)
                // the compiler plugin of Compose runs over each compilation of the target, and fails without it
                compileOnly(libs.compose.runtime)
                implementation(libs.jetbrains.annotations)
            }
        }
    }

    // the variants below are not built unless asked for, until they are stable: the demo is the web and the desktop one

    // the iOS variant, made of Compose components: a framework for an Xcode project to embed
    if (ios) {
        // the modules it is made of have their iOS targets only when asked for as well
        require(providers.gradleProperty("xemantic.ui.ios").orNull == "true") {
            "The iOS variant of the demo needs the iOS targets of the modules: add -Pxemantic.ui.ios=true"
        }
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { target ->
            // the debug one only: linking a release framework takes minutes, and more memory than the build is given
            target.binaries.framework(
                listOf(org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType.DEBUG)
            ) {
                baseName = "XemanticUiDemo"
                isStatic = true
            }
        }
    }

    // the macOS variant, made of Compose components: a native executable opening a window of AppKit
    if (macos) {
        macosArm64 {
            binaries.executable {
                entryPoint = "com.xemantic.ui.demo.main"
            }
        }
    }

    // the default hierarchy, applied again: wiring a source set by hand, as below, would otherwise cancel it
    applyDefaultHierarchyTemplate()

    sourceSets {

        // what the variants rendered with Compose share, the desktop one and the ones of Apple
        val composeMain = create("composeMain") { dependsOn(commonMain.get()) }
        jvmMain.get().dependsOn(composeMain)
        if (ios || macos) {
            appleMain.get().dependsOn(composeMain)
        }

        // the scenes of the Filament screen are common code of the web and of the desktop variant:
        // openrndr-math, which xemantic-ui-mesh works them out with, is not published for the targets of Apple
        val filamentMain = create("filamentMain") { dependsOn(commonMain.get()) }
        jsMain.get().dependsOn(filamentMain)
        jvmMain.get().dependsOn(filamentMain)
        val filamentTest = create("filamentTest") { dependsOn(commonTest.get()) }
        jsTest.get().dependsOn(filamentTest)
        jvmTest.get().dependsOn(filamentTest)

        filamentMain.dependencies {
            implementation(project(":xemantic-ui-filament"))
            // the glTF models of Filament
            implementation(libs.filament.gltfio)
            // the blurring of the sky reflected by the models
            implementation(libs.filament.utils)
            // the shapes the models are made of, with the vectors and the matrices of openrndr-math placing them
            implementation(project(":xemantic-ui-mesh"))
        }

        commonMain {
            dependencies {
                // in an application: implementation("com.xemantic.ui:xemantic-ui-time:…")
                implementation(project(":xemantic-ui-time"))
                implementation(project(":xemantic-ui-navigation"))
                implementation(project(":xemantic-ui-theme"))
                implementation(project(":xemantic-ui-storage"))
                implementation(project(":xemantic-ui-i18n"))
                // the view model of the tree screen is common code, the tree itself a component of the web only so far
                implementation(project(":xemantic-ui-tree"))
                // @Language("markdown"): tells the IDE what a text of the demo is written in
                implementation(libs.jetbrains.annotations)
            }
        }

        // the tests of the common code run on every target, the ones of a variant (jsTest, jvmTest) on its own
        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
                // the view model of the tree screen tells a flow
                implementation(libs.kotlinx.coroutines.test)
            }
        }

        jsMain {
            dependencies {
                implementation(project(":xemantic-ui-router"))
                // the modules of BeerCSS the demo uses itself, and the settings they are written on, see Styles.kt
                implementation(project(":xemantic-ui-beercss"))
                // the icon of the call to action of the home screen
                implementation(project(":xemantic-ui-icon"))
                // the Markdown of the texts of the feature screens: parsed into events, each becoming an element
                implementation(libs.markanywhere.parse)
                implementation(libs.markanywhere.js)
            }
            // the logo and the drawings of the features, the masks of css/app.css
            resources.srcDir("src/brand")
        }

        composeMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            // the icons, called by the names they have on the web
            implementation(project(":xemantic-ui-icon"))
            // the back stack of the screens, and going back the way of each platform
            implementation(libs.compose.navigation3.ui)
            implementation(libs.compose.ui)
            // the logo and the drawings of the features, each an SVG, are resources drawn as they are
            implementation(libs.compose.components.resources)
        }

        jvmTest {
            dependencies {
                // in an application: implementation("com.xemantic.ui:xemantic-ui-test:…")
                implementation(project(":xemantic-ui-test"))
            }
        }

    }

}

// the web variant is no Compose: its functions are not to be transformed, and need no Compose runtime
composeCompiler {
    targetKotlinPlatforms = setOf(
        // the source sets shared by the Compose targets, like composeMain: without it the IDE does not know their composables
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.common,
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.jvm,
        org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.native
    )
}

// the shaders of the glass and of the grid, compiled into a source for each variant, see src/jvmMaterials
val materialsCompiler = kotlin.jvm().compilations.named("materials")
val compileFilamentMaterials = tasks.register<JavaExec>("compileFilamentMaterials") {
    group = "xemantic-ui"
    description = "Compiles the Filament materials of the demo into Kotlin sources"
    val sources = layout.buildDirectory.dir("generated/filament-materials")
    classpath(materialsCompiler.map { it.output.allOutputs }, materialsCompiler.map { it.runtimeDependencyFiles!! })
    mainClass = "com.xemantic.ui.demo.materials.CompileMaterialsKt"
    // the compiler is a native library
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    args(listOf("js", "jvm").map { sources.get().dir(it).asFile.path })
    outputs.dir(sources)
}

kotlin.sourceSets {
    listOf("js", "jvm").forEach { variant ->
        named("${variant}Main") {
            kotlin.srcDir(compileFilamentMaterials.map { layout.buildDirectory.dir("generated/filament-materials/$variant").get() })
        }
    }
}

// the drawings of the demo, src/brand/*.svg, are the same files for both variants: the web one has the folder among its resources,
// and here they are copied to where the drawables of Compose are looked for
val composeDrawables = tasks.register<Sync>("composeDrawables") {
    group = "xemantic-ui"
    description = "Copies the drawings of the demo to where the drawables of Compose are looked for"
    from(layout.projectDirectory.dir("src/brand")) {
        // BeerCSS is a feature of the web demo alone
        exclude("feature_beercss.svg")
    }
    into(layout.buildDirectory.dir("generated/compose-drawables/drawable"))
}

compose.resources {
    // the folder the drawings are packaged in, composeResources/<package>, which drawable(…) of common/Drawable.kt repeats:
    // named here, it does not follow the group and the name of the project
    packageOfResClass = "com.xemantic.ui.demo"
    customDirectory(
        sourceSetName = "composeMain",
        directoryProvider = composeDrawables.map { it.destinationDir.parentFile }.let { layout.dir(it) }
    )
}

compose.desktop {
    application {
        mainClass = "com.xemantic.ui.demo.MainKt"
    }
}

// the icons of both variants: the font of the web one, and the drawables of the Compose one
xemanticUi {
    icons = listOf(
        // of the navigation module
        "menu",
        "menu_open",
        "arrow_back",
        // of the theme module
        "light_mode",
        "dark_mode",
        // of the destinations of the demo
        "home",
        "widgets",
        "settings",
        "build",
        // of the call to action of the home screen
        "open_in_new",
        // of the actions of the root of the tree screen
        "expand_all",
        "collapse_all",
        // of the radio buttons of BeerCSS, which draws them with the font: the languages of the settings screen
        "radio_button_unchecked",
        "radio_button_checked"
    )
}

tasks.generateMaterialSymbols {
    // BeerCSS fills the icon of the active destination
    axes = mapOf("FILL" to "0..1")
}
