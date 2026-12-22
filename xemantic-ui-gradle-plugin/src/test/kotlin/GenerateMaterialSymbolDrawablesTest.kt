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
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Runs the task in a build of its own, against a local stand-in
 * for Google Fonts, so that the tests need no network.
 */
class GenerateMaterialSymbolDrawablesTest {

    @TempDir
    lateinit var projectDir: File

    private lateinit var googleFonts: HttpServer

    /** The paths asked for: the drawables are downloaded in parallel. */
    private val requests = CopyOnWriteArrayList<String>()

    private val drawables get() = File(
        projectDir,
        "build/generated/xemantic-ui-material-symbols/composeResources/com.xemantic.ui.icon/drawable"
    )

    @BeforeTest
    fun startGoogleFonts() {
        googleFonts = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        googleFonts.createContext("/icons") { exchange ->
            val path = exchange.requestURI.path.removePrefix("/icons/")
            requests += path
            @Language("xml")
            val xml = """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp"
                    android:height="24dp"
                    android:viewportWidth="960"
                    android:viewportHeight="960"
                    android:tint="?attr/colorControlNormal">
                  <path
                      android:fillColor="@android:color/white"
                      android:pathData="M313,520Z"/>
                </vector>
            """.trimIndent().encodeToByteArray()
            if ("no_such_icon" in path) {
                exchange.sendResponseHeaders(404, -1)
                exchange.close()
            } else {
                exchange.sendResponseHeaders(200, xml.size.toLong())
                exchange.responseBody.use { it.write(xml) }
            }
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
            
            tasks.generateMaterialSymbolDrawables {
                drawablesApi = "http://localhost:${googleFonts.address.port}/icons"
            }
            
            """.trimIndent() + configuration
        )
    }

    private fun runner() = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .withArguments("generateMaterialSymbolDrawables", "--stacktrace")

    private val BuildResult.outcome get() = task(":generateMaterialSymbolDrawables")?.outcome

    @Test
    fun `should download the outlined and the filled drawable of each icon listed`() {
        // given
        buildScript("""xemanticUi { icons = listOf("menu", "dark_mode") }""")

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(
            drawables.list().orEmpty().sorted() ==
                listOf("dark_mode.xml", "dark_mode_filled.xml", "menu.xml", "menu_filled.xml")
        )
        assert(
            requests.sorted() == listOf(
                "materialsymbolsoutlined/dark_mode/default/24px.xml",
                "materialsymbolsoutlined/dark_mode/fill1/24px.xml",
                "materialsymbolsoutlined/menu/default/24px.xml",
                "materialsymbolsoutlined/menu/fill1/24px.xml"
            )
        )
        // the font is of the web: nothing asked for it
        assert(result.task(":generateMaterialSymbols") == null)
    }

    @Test
    fun `should leave out of a drawable what only Android knows`() {
        // given
        buildScript("""xemanticUi { icons = listOf("menu") }""")

        // when
        runner().build()

        // then
        assert(
            File(drawables, "menu.xml").readText() == """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp"
                    android:height="24dp"
                    android:viewportWidth="960"
                    android:viewportHeight="960">
                  <path
                      android:fillColor="#000000"
                      android:pathData="M313,520Z"/>
                </vector>
                
            """.trimIndent()
        )
    }

    @Test
    fun `should download the icons of a list of its own in the style of the font`() {
        // given
        buildScript(
            """
            xemanticUi { icons = listOf("menu") }
            tasks.generateMaterialSymbols { style = "Rounded" }
            tasks.generateMaterialSymbolDrawables { icons = listOf("home") }
            """.trimIndent()
        )

        // when
        runner().build()

        // then
        assert(
            requests.sorted() == listOf(
                "materialsymbolsrounded/home/default/24px.xml",
                "materialsymbolsrounded/home/fill1/24px.xml"
            )
        )
    }

    @Test
    fun `should delete the drawables of the icons no longer listed`() {
        // given
        buildScript("""xemanticUi { icons = listOf("menu") }""")
        runner().build()

        // when
        val unchanged = runner().build()

        // then
        assert(unchanged.outcome == TaskOutcome.UP_TO_DATE)
        assert(requests.size == 2)

        // given
        buildScript("")

        // when
        val changed = runner().build()

        // then
        assert(changed.outcome == TaskOutcome.SUCCESS)
        assert(drawables.list().orEmpty().isEmpty())
        assert(requests.size == 2)
    }

    @Test
    fun `should fail telling the icon which does not exist`() {
        // given
        buildScript("""xemanticUi { icons = listOf("no_such_icon") }""")

        // when
        val result = runner().buildAndFail()

        // then
        assert(result.outcome == TaskOutcome.FAILED)
        assert("materialsymbolsoutlined/no_such_icon/" in result.output)
    }

    @Test
    fun `should fail when an icon listed is not a name of an icon`() {
        // given
        buildScript("""xemanticUi { icons = listOf("../menu") }""")

        // when
        val result = runner().buildAndFail()

        // then
        assert("Not the names of Material Symbols icons, like dark_mode: ../menu" in result.output)
        assert(requests.isEmpty())
    }

    @Test
    fun `should be stored in the configuration cache`() {
        // given
        buildScript("""xemanticUi { icons = listOf("menu") }""")

        // when
        val result = runner()
            .withArguments("generateMaterialSymbolDrawables", "--configuration-cache")
            .build()

        // then
        assert("Configuration cache entry stored" in result.output)
    }

}
