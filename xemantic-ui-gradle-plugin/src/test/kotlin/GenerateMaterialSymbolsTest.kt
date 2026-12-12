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
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Runs the task in a build of its own, against a local stand-in
 * for Google Fonts, so that the tests need no network.
 */
class GenerateMaterialSymbolsTest {

    @TempDir
    lateinit var projectDir: File

    private lateinit var googleFonts: HttpServer

    private val fontBytes = byteArrayOf(0x77, 0x4f, 0x46, 0x32, 0, 1, 2, 3)

    /** The requests for a font description: a query to a user agent. */
    private val requests = mutableListOf<Pair<String, String>>()

    private val fontsApi get() = "http://localhost:${googleFonts.address.port}/css2"

    @BeforeTest
    fun startGoogleFonts() {
        googleFonts = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        googleFonts.createContext("/css2") { exchange ->
            requests += exchange.requestURI.rawQuery to exchange.requestHeaders.getFirst("User-Agent")
            val css = """
                @font-face {
                  font-family: 'Material Symbols Outlined';
                  font-style: normal;
                  font-weight: 400;
                  font-display: block;
                  src: url(http://localhost:${googleFonts.address.port}/font.woff2) format('woff2');
                }

                .material-symbols-outlined {
                  font-family: 'Material Symbols Outlined';
                }
            """.trimIndent().encodeToByteArray()
            exchange.sendResponseHeaders(200, css.size.toLong())
            exchange.responseBody.use { it.write(css) }
        }
        googleFonts.createContext("/font.woff2") { exchange ->
            exchange.sendResponseHeaders(200, fontBytes.size.toLong())
            exchange.responseBody.use { it.write(fontBytes) }
        }
        googleFonts.start()
        File(projectDir, "settings.gradle.kts").writeText("""rootProject.name = "test"""")
    }

    @AfterTest
    fun stopGoogleFonts() {
        googleFonts.stop(0)
    }

    private fun buildScript(configuration: String) {
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("com.xemantic.ui")
            }

            tasks.generateMaterialSymbols {
                fontsApi = "$fontsApi"
            ${configuration.prependIndent("    ")}
            }
            """.trimIndent()
        )
    }

    private fun runner() = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .withArguments("generateMaterialSymbols", "--stacktrace")

    private val BuildResult.outcome get() = task(":generateMaterialSymbols")?.outcome

    @Test
    fun `should download the font of the listed icons`() {
        // given
        buildScript("""icons = listOf("menu", "dark_mode", "light_mode")""")

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        val font = File(projectDir, "build/generated/xemantic-ui/fonts/material-symbols-outlined.woff2")
        assert(font.readBytes().contentEquals(fontBytes))
        val (query, userAgent) = requests.single()
        assert(query == "family=Material+Symbols+Outlined&display=block&icon_names=dark_mode,light_mode,menu")
        // otherwise Google Fonts would answer with a TrueType font
        assert(userAgent.startsWith("Mozilla/5.0") && "Chrome/" in userAgent)
    }

    @Test
    fun `should name the font after the style of the icons`() {
        // given
        buildScript(
            """
            icons = listOf("menu")
            style = "Rounded"
            axes = mapOf("FILL" to "0..1")
            """.trimIndent()
        )

        // when
        runner().build()

        // then
        assert(File(projectDir, "build/generated/xemantic-ui/fonts/material-symbols-rounded.woff2").isFile)
        assert(requests.single().first == "family=Material+Symbols+Rounded:FILL@0..1&display=block&icon_names=menu")
    }

    @Test
    fun `should write the font-face rule referring to the font relatively`() {
        // given
        buildScript(
            """
            icons = listOf("menu", "dark_mode")
            font = layout.buildDirectory.file("assets/fonts/icons.woff2")
            css = layout.buildDirectory.file("assets/css/icons.css")
            """.trimIndent()
        )

        // when
        runner().build()

        // then
        assert(File(projectDir, "build/assets/fonts/icons.woff2").readBytes().contentEquals(fontBytes))
        assert(
            File(projectDir, "build/assets/css/icons.css").readText() == """
                /*
                 * Generated by the :generateMaterialSymbols gradle task, do not edit.
                 * Material Symbols Outlined (Apache License 2.0, https://github.com/google/material-design-icons),
                 * icons: dark_mode, menu.
                 */
                @font-face {
                  font-family: 'Material Symbols Outlined';
                  font-style: normal;
                  font-weight: 400;
                  font-display: block;
                  src: url(../fonts/icons.woff2) format('woff2');
                }

            """.trimIndent()
        )
    }

    @Test
    fun `should download the font again only when the icons change`() {
        // given
        buildScript("""icons = listOf("menu")""")
        runner().build()

        // when
        val unchanged = runner().build()

        // then
        assert(unchanged.outcome == TaskOutcome.UP_TO_DATE)
        assert(requests.size == 1)

        // given
        buildScript("""icons = listOf("menu", "dark_mode")""")

        // when
        val changed = runner().build()

        // then
        assert(changed.outcome == TaskOutcome.SUCCESS)
        assert(requests.size == 2)
    }

    @Test
    fun `should be stored in the configuration cache`() {
        // given
        buildScript("""icons = listOf("menu")""")

        // when
        val result = runner()
            .withArguments("generateMaterialSymbols", "--configuration-cache")
            .build()

        // then
        assert("Configuration cache entry stored" in result.output)
    }

    @Test
    fun `should fail the build when no icons are listed`() {
        // given
        buildScript("")

        // when
        val result = runner().buildAndFail()

        // then
        assert(result.outcome == TaskOutcome.FAILED)
        assert("No icons to generate the font of" in result.output)
        assert(requests.isEmpty())
    }

}
