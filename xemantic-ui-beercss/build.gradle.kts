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
    id("xemantic.ui.convention")
}

description = "The settings and the modules of BeerCSS every web component is made of, imported from its npm package"

kotlin {

    explicitApi()

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    // only the web is made of BeerCSS
    js {
        browser {
            commonWebpackConfig {
                // the style sheets imported by BeerCss.js.kt and BeerCssModules.js.kt: put into the document of the tests
                cssSupport {
                    enabled = true
                }
            }
        }
        binaries.library()
        compilerOptions {
            // ES modules, as in an application: the style sheet is an import, not a require
            target = "es2020"
        }
    }

    sourceSets {

        jsMain {
            dependencies {
                // the settings and the modules of BeerCSS are imported from it, see BeerCss.js.kt and BeerCssModules.js.kt
                npm("beercss", libs.versions.beerCss.get())
            }
        }

        jsTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.xemantic.kotlin.test)
            }
        }

    }

}

// BeerCssModules.js.kt names the modules of BeerCSS by hand: a release of BeerCSS adding one, or renaming one, is told here
val checkBeerCssModules = tasks.register("checkBeerCssModules") {
    group = "verification"
    description = "Checks that BeerCssModules.js.kt names every element and helper of the beercss npm package installed."
    // the package is there once the npm packages of the build are installed
    dependsOn(":kotlinNpmInstall")
    val source = layout.projectDirectory.file("src/jsMain/kotlin/BeerCssModules.js.kt")
    val beerCss = rootProject.layout.buildDirectory.dir("js/node_modules/beercss/dist/cdn")
    inputs.file(source).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.property("beerCss", libs.versions.beerCss)
    doLast {
        val named = Regex("""@JsModule\("beercss/dist/cdn/((?:elements|helpers)/[A-Za-z]+)\.css"\)""")
            .findAll(source.asFile.readText())
            .map { it.groupValues[1] }
            .toSet()
        // a module is a style sheet of a plain name: not the minified or the scoped one, and not all of them in one,
        // and helpers/ripple, a script as well, is brought by beerCssRipple()
        val installed = listOf("elements", "helpers").flatMap { folder ->
            beerCss.get().dir(folder).asFile.listFiles().orEmpty()
                .filter { Regex("[A-Za-z]+\\.css").matches(it.name) }
                .map { "$folder/${it.nameWithoutExtension}" }
        }.toSet() - setOf("elements/all", "helpers/all", "helpers/ripple")
        check(named == installed) {
            "BeerCssModules.js.kt does not name ${installed - named}, and names ${named - installed}, which the beercss npm package has not"
        }
    }
}

tasks.check {
    dependsOn(checkBeerCssModules)
}
