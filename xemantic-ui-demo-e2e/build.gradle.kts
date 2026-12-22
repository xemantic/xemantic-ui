import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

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
    alias(libs.plugins.kotlin.plugin.power.assert)
}

description = "The web demo as a user meets it: bundled, served, and driven in a browser"

kotlin {
    compilerOptions {
        val javaTarget = libs.versions.javaTarget.get()
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(javaTarget)
        freeCompilerArgs.add("-Xjdk-release=$javaTarget")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = libs.versions.javaTarget.get().toInt()
}

// as in the modules, where the convention plugin of build-logic sets it
@OptIn(ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions = listOf(
        "com.xemantic.kotlin.test.assert",
        "com.xemantic.kotlin.test.have"
    )
}

dependencies {
    testImplementation(libs.kotlin.test)
    testImplementation(libs.xemantic.kotlin.test)
    testImplementation(libs.playwright)
}

tasks.test {
    useJUnitPlatform()
    // what webpack made of the demo: the very files a server of the application is given
    val distribution = project(":xemantic-ui-demo").layout.buildDirectory.dir("dist/js/productionExecutable")
    dependsOn(":xemantic-ui-demo:jsBrowserDistribution")
    inputs.dir(distribution).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("xemantic.ui.demo.distribution", distribution.get().asFile.path)
}
