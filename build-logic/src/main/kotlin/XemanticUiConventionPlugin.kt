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

package com.xemantic.ui.buildlogic

import com.vanniktech.maven.publish.MavenPublishPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinCommonCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradleExtension
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradlePlugin

/**
 * What all the modules have in common, the targets being for each module to declare:
 * a component is made for the platform it is displayed on.
 */
@Suppress("unused") // used by gradle
class XemanticUiConventionPlugin : Plugin<Project> {

    @OptIn(ExperimentalKotlinGradlePluginApi::class, ExperimentalAbiValidation::class)
    override fun apply(target: Project): Unit = with(target) {

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val javaTarget = libs.findVersion("javaTarget").get().toString()
        val kotlinTarget = KotlinVersion.fromVersion(libs.findVersion("kotlinTarget").get().toString())

        plugins.apply(PowerAssertGradlePlugin::class.java)
        extensions.configure<PowerAssertGradleExtension> {
            functions.set(
                listOf(
                    "com.xemantic.kotlin.test.assert",
                    "com.xemantic.kotlin.test.have"
                )
            )
        }

        plugins.apply("org.jetbrains.dokka")
        plugins.apply(MavenPublishPlugin::class.java)

        plugins.withId("org.jetbrains.kotlin.multiplatform") {
            extensions.configure<KotlinMultiplatformExtension> {

                explicitApi()

                abiValidation()

                compilerOptions {
                    conventions(kotlinTarget)
                }

                // set up according to https://jakewharton.com/gradle-toolchains-are-rarely-a-good-idea/
                targets.withType(KotlinJvmTarget::class.java).configureEach {
                    compilerOptions {
                        jvmTarget.set(JvmTarget.fromTarget(javaTarget))
                        freeCompilerArgs.add("-Xjdk-release=$javaTarget")
                    }
                }

            }
        }

        // a module running in the build itself, like a gradle plugin
        plugins.withId("org.jetbrains.kotlin.jvm") {
            extensions.configure<KotlinJvmProjectExtension> {

                explicitApi()

                abiValidation()

                compilerOptions {
                    conventions(kotlinTarget)
                    jvmTarget.set(JvmTarget.fromTarget(javaTarget))
                    freeCompilerArgs.add("-Xjdk-release=$javaTarget")
                }

            }
            tasks.withType(JavaCompile::class.java).configureEach {
                options.release.set(javaTarget.toInt())
            }
        }

    }

}

private fun KotlinCommonCompilerOptions.conventions(kotlinTarget: KotlinVersion) {
    apiVersion.set(kotlinTarget)
    languageVersion.set(kotlinTarget)
    extraWarnings.set(true)
    progressiveMode.set(true)
}
