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
    alias(libs.plugins.kotlin.jvm)
    `java-gradle-plugin`
    id("xemantic.ui.convention")
}

description = "Gradle tasks preparing what a user interface is made of, like a font of only the icons in use"

kotlin {

    explicitApi()

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

}

gradlePlugin {
    website = "https://github.com/xemantic/xemantic-ui"
    vcsUrl = "https://github.com/xemantic/xemantic-ui.git"
    plugins {
        create("xemantic-ui") {
            id = "com.xemantic.ui"
            implementationClass = "com.xemantic.ui.gradle.XemanticUiPlugin"
            displayName = "Xemantic UI"
            description = project.description
        }
    }
}

dependencies {
    implementation(libs.xemantic.kotlin.core)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.xemantic.kotlin.test)
    testImplementation(gradleTestKit())
}

tasks.test {
    useJUnitPlatform()
}

// the tests of the scripts of beercss-order, run by the Node.js of the build
val beerCssOrderTest = tasks.register<Exec>("beerCssOrderTest") {
    group = "verification"
    description = "Runs the tests of the beercss-order scripts."
    val nodeJs = rootProject.extensions.getByType<org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec>()
    dependsOn(rootProject.tasks.named("kotlinNodeJsSetup"))
    inputs.dir("src/main/resources/beercss-order").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir("src/test/js").withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.upToDateWhen { true }
    // the tests are found from where node runs
    workingDir = file("src/test/js")
    executable = nodeJs.executable.get()
    args("--test")
}

tasks.check {
    dependsOn(beerCssOrderTest)
}
