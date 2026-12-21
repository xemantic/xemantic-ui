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

import com.xemantic.kotlin.test.assert
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Runs the task in a build of its own.
 */
class GenerateWebpackConfigTest {

    @TempDir
    lateinit var projectDir: File

    @BeforeTest
    fun project() {
        File(projectDir, "settings.gradle.kts").writeText("""rootProject.name = "test"""")
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("com.xemantic.ui")
            }
            """.trimIndent()
        )
    }

    private fun runner() = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .withArguments("generateWebpackConfig", "--stacktrace")

    private val BuildResult.outcome get() = task(":generateWebpackConfig")?.outcome

    private val scripts get() = File(projectDir, "build/xemantic-ui/beercss-order")

    private val configDirectory get() = File(projectDir, "build/xemantic-ui/webpack.config.d")

    @Test
    fun `should write the scripts of beercss-order as they are in the plugin`() {
        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(scripts.list()!!.sorted() == listOf("index.js", "loader.js", "order.js"))
        assert(File(scripts, "loader.js").readText() == javaClass.getResource("/beercss-order/loader.js")!!.readText())
    }

    @Test
    fun `should write a config file setting beercss-order up from where its scripts are`() {
        // when
        runner().build()

        // then
        val config = File(configDirectory, "xemantic-ui-beercss-order.js").readText()
        // the path is a string of JavaScript: the separators of Windows are escaped
        // canonical: Gradle tells the temporary folder of macOS by its real path
        val index = File(scripts, "index.js").canonicalPath.replace("\\", "\\\\")
        assert("require(\"$index\")" in config)
        assert("bundlesStyleSheets(config)" in config)
        assert(".install(config)" in config)
    }

    @Test
    fun `should add the style sheets it is given to what webpack bundles`() {
        // given
        File(projectDir, "icons.css").writeText("@font-face {}\n")
        File(projectDir, "build.gradle.kts").appendText(
            """
            
            tasks.generateWebpackConfig {
                styleSheets.from("icons.css", "missing.css")
            }
            """.trimIndent()
        )

        // when
        runner().build()

        // then
        val config = File(configDirectory, "xemantic-ui-beercss-order.js").readText()
        val styleSheet = File(projectDir, "icons.css").canonicalPath.replace("\\", "\\\\")
        // only the one which is there: a font of no icons is not generated
        assert(".addStyleSheets(config, [\"$styleSheet\"])" in config)
    }

    @Test
    fun `should add no style sheet when it is given none`() {
        // when
        runner().build()

        // then
        val config = File(configDirectory, "xemantic-ui-beercss-order.js").readText()
        assert(".addStyleSheets(config, [])" in config)
    }

    @Test
    fun `should write a config file minifying the style sheets with the minimizer of the application`() {
        // when
        runner().build()

        // then
        val config = File(configDirectory, "xemantic-ui-beercss-order.js").readText()
        // required by the config file, found among the npm packages of the application, not from where the scripts are
        assert(".minifyStyleSheets(config, () => require(\"css-minimizer-webpack-plugin\"))" in config)
    }

    @Test
    fun `should keep the config files of the project next to its own`() {
        // given
        File(projectDir, "webpack.config.d").mkdirs()
        File(projectDir, "webpack.config.d/css.js").writeText("config.optimization = {};\n")
        File(projectDir, "webpack.config.d/notes.txt").writeText("not a config file\n")

        // when
        runner().build()

        // then
        assert(configDirectory.list()!!.sorted() == listOf("css.js", "xemantic-ui-beercss-order.js"))
        assert(File(configDirectory, "css.js").readText() == "config.optimization = {};\n")
    }

    @Test
    fun `should drop a config file the project no longer has`() {
        // given
        File(projectDir, "webpack.config.d").mkdirs()
        File(projectDir, "webpack.config.d/css.js").writeText("config.optimization = {};\n")
        runner().build()
        File(projectDir, "webpack.config.d/css.js").delete()

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(configDirectory.list()!!.toList() == listOf("xemantic-ui-beercss-order.js"))
    }

    @Test
    fun `should be up to date when nothing changed`() {
        // given
        runner().build()

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.UP_TO_DATE)
    }

    @Test
    fun `should fail when a config file of the project is named as its own`() {
        // given
        File(projectDir, "webpack.config.d").mkdirs()
        File(projectDir, "webpack.config.d/xemantic-ui-beercss-order.js").writeText("// of the project\n")

        // when
        val result = runner().buildAndFail()

        // then
        assert("xemantic-ui-beercss-order.js" in result.output)
        assert("webpack.config.d" in result.output)
    }

}
