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

package com.xemantic.ui.gradle

import com.sun.net.httpserver.HttpServer
import com.xemantic.kotlin.test.assert
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Runs the task in a build of its own, against a local stand-in for GitHub, so that the tests need no network.
 */
class DownloadFilamentRuntimeTest {

    @TempDir
    lateinit var projectDir: File

    private lateinit var gitHub: HttpServer

    private val requests = CopyOnWriteArrayList<String>()

    private val resources get() = File(projectDir, "build/generated/xemantic-ui-filament")

    @BeforeTest
    fun startGitHub() {
        gitHub = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        gitHub.createContext("/releases") { exchange ->
            val path = exchange.requestURI.path.removePrefix("/releases/")
            requests += path
            val file = path.encodeToByteArray()
            exchange.sendResponseHeaders(200, file.size.toLong())
            exchange.responseBody.use { it.write(file) }
        }
        gitHub.start()
        File(projectDir, "settings.gradle.kts").writeText("""rootProject.name = "test"""")
    }

    @AfterTest
    fun stopGitHub() {
        gitHub.stop(0)
    }

    private fun buildScript(configuration: String) {
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("com.xemantic.ui")
            }
            
            tasks.downloadFilamentRuntime {
                releases = "http://localhost:${gitHub.address.port}/releases"
            }
            
            """.trimIndent() + configuration
        )
    }

    private fun runner() = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .withArguments("downloadFilamentRuntime", "--stacktrace")

    private val BuildResult.outcome get() = task(":downloadFilamentRuntime")?.outcome

    @Test
    fun `should download the script and the WebAssembly of the version given`() {
        // given
        buildScript("""tasks.downloadFilamentRuntime { version = "1.2.3" }""")

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(File(resources, "xemantic-ui-filament/filament-kmp.js").readText() == "1.2.3/filament-kmp.js")
        assert(File(resources, "xemantic-ui-filament/filament-kmp.wasm").readText() == "1.2.3/filament-kmp.wasm")
    }

    @Test
    fun `should download the version the js target depends on also through another library`() {
        // given
        val repository = File(projectDir, "repository")
        library(repository, "com.example", "scenes", "1.0", dependency = "io.github.erkko68.filament:filament:3.2.1")
        library(repository, "io.github.erkko68.filament", "filament", "3.2.1")
        buildScript(
            """
            repositories { maven(uri("repository")) }
            
            // as the Kotlin plugin has it for the js target
            configurations.create("jsRuntimeClasspath")
            
            dependencies {
                "jsRuntimeClasspath"("com.example:scenes:1.0")
            }
            """.trimIndent()
        )

        // when
        runner().withArguments("downloadFilamentRuntime", "--configuration-cache").build()

        // then
        assert(requests.sorted() == listOf("3.2.1/filament-kmp.js", "3.2.1/filament-kmp.wasm"))
    }

    @Test
    fun `should download nothing when the application does not depend on Filament`() {
        // given
        buildScript("""configurations.create("jsRuntimeClasspath")""")

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(requests.isEmpty())
        assert(resources.list().orEmpty().isEmpty())
    }

    @Test
    fun `should take the WebAssembly away once the application no longer depends on Filament`() {
        // given
        buildScript("""tasks.downloadFilamentRuntime { version = "1.2.3" }""")
        runner().build()
        buildScript("")

        // when
        runner().build()

        // then
        assert(resources.list().orEmpty().isEmpty())
    }

    @Test
    fun `should fail on what is not a version`() {
        // given
        buildScript("""tasks.downloadFilamentRuntime { version = "../1.2.3" }""")

        // when
        val result = runner().buildAndFail()

        // then
        assert("Not a version of filament-kmp: ../1.2.3" in result.output)
        assert(requests.isEmpty())
    }

    /** A library of a Maven repository, with the metadata alone: nothing asks for its files. */
    private fun library(
        repository: File,
        group: String,
        name: String,
        version: String,
        dependency: String? = null
    ) {
        val folder = File(repository, "${group.replace('.', '/')}/$name/$version")
        folder.mkdirs()
        val dependencies = dependency?.split(":")?.let { [dependencyGroup, dependencyName, dependencyVersion] ->
            """
            <dependencies>
              <dependency>
                <groupId>$dependencyGroup</groupId>
                <artifactId>$dependencyName</artifactId>
                <version>$dependencyVersion</version>
              </dependency>
            </dependencies>
            """.trimIndent()
        }.orEmpty()
        File(folder, "$name-$version.pom").writeText(
            """
            <project>
              <modelVersion>4.0.0</modelVersion>
              <groupId>$group</groupId>
              <artifactId>$name</artifactId>
              <version>$version</version>
              $dependencies
            </project>
            """.trimIndent()
        )
    }

}
