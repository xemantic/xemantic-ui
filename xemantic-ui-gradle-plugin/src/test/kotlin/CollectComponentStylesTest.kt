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
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Runs the task in a build of its own.
 */
class CollectComponentStylesTest {

    @TempDir
    lateinit var projectDir: File

    @BeforeTest
    fun settings() {
        File(projectDir, "settings.gradle.kts").writeText("""rootProject.name = "test"""")
    }

    private fun buildScript(configuration: String) {
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("com.xemantic.ui")
            }
            
            tasks.collectComponentStyles {
            ${configuration.prependIndent("    ")}
            }
            """.trimIndent()
        )
    }

    private fun runner() = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .withArguments("collectComponentStyles", "--stacktrace")

    private val BuildResult.outcome get() = task(":collectComponentStyles")?.outcome

    private val styles get() = File(projectDir, "build/generated/xemantic-ui/xemantic-ui")

    @Test
    fun `should collect the style sheet of a component from a folder of its resources`() {
        // given
        File(projectDir, "classes/xemantic-ui").mkdirs()
        File(projectDir, "classes/xemantic-ui/xemantic-ui-tree.css").writeText(".x-ui-tree-node { color: blue }\n")
        File(projectDir, "classes/xemantic-ui/notes.txt").writeText("not a style sheet\n")
        File(projectDir, "classes/other.css").writeText(".not-of-a-component {}\n")
        buildScript("""components.from("classes")""")

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(styles.list()!!.toList() == listOf("xemantic-ui-tree.css"))
        assert(File(styles, "xemantic-ui-tree.css").readText() == ".x-ui-tree-node { color: blue }\n")
    }

    @Test
    fun `should collect the style sheet of a component from an archive, like a klib`() {
        // given
        ZipOutputStream(File(projectDir, "tree.klib").outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("xemantic-ui/xemantic-ui-tree.css"))
            zip.write(".x-ui-tree-node { color: blue }\n".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("default/manifest"))
            zip.write("unique_name=tree\n".toByteArray())
            zip.closeEntry()
        }
        buildScript("""components.from("tree.klib")""")

        // when
        runner().build()

        // then
        assert(File(styles, "xemantic-ui-tree.css").readText() == ".x-ui-tree-node { color: blue }\n")
    }

    @Test
    fun `should collect the style sheets of the components on the runtime classpath of the js target`() {
        // given
        File(projectDir, "classes/xemantic-ui").mkdirs()
        File(projectDir, "classes/xemantic-ui/xemantic-ui-tree.css").writeText(".x-ui-tree-node {}\n")
        File(projectDir, "build.gradle.kts").writeText(
            """
            plugins {
                id("com.xemantic.ui")
            }
            
            // as the Kotlin plugin has it for the js target
            configurations.create("jsRuntimeClasspath")
            
            dependencies {
                "jsRuntimeClasspath"(files("classes"))
            }
            """.trimIndent()
        )

        // when
        runner().build()

        // then
        assert(File(styles, "xemantic-ui-tree.css").isFile)
    }

    @Test
    fun `should take away the style sheet of a component no longer used`() {
        // given
        File(projectDir, "classes/xemantic-ui").mkdirs()
        File(projectDir, "classes/xemantic-ui/xemantic-ui-tree.css").writeText(".x-ui-tree-node {}\n")
        buildScript("""components.from("classes")""")
        runner().build()
        File(projectDir, "classes/xemantic-ui/xemantic-ui-tree.css").delete()
        File(projectDir, "classes/xemantic-ui/xemantic-ui-table.css").writeText(".x-ui-table {}\n")

        // when
        runner().build()

        // then
        assert(styles.list()!!.toList() == listOf("xemantic-ui-table.css"))
    }

    @Test
    fun `should collect nothing when no component has a style sheet`() {
        // given
        File(projectDir, "notes.txt").writeText("not an archive\n")
        buildScript("""components.from("notes.txt")""")

        // when
        val result = runner().build()

        // then
        assert(result.outcome == TaskOutcome.SUCCESS)
        assert(styles.list()!!.isEmpty())
    }

    @Test
    fun `should collect the style sheets where it is told to`() {
        // given
        File(projectDir, "classes/xemantic-ui").mkdirs()
        File(projectDir, "classes/xemantic-ui/xemantic-ui-tree.css").writeText(".x-ui-tree-node {}\n")
        buildScript(
            """
            components.from("classes")
            styles = layout.buildDirectory.dir("assets/components")
            """.trimIndent()
        )

        // when
        runner().build()

        // then
        assert(File(projectDir, "build/assets/components/xemantic-ui-tree.css").isFile)
    }

    @Test
    fun `should be stored in the configuration cache`() {
        // given
        buildScript("")

        // when
        val result = runner()
            .withArguments("collectComponentStyles", "--configuration-cache")
            .build()

        // then
        assert("Configuration cache entry stored" in result.output)
    }

}
