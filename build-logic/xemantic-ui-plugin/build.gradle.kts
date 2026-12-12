/*
 * The gradle plugin of this project is a module of the very build whose demo module applies it,
 * where a plugin can only come from the build logic: its sources are compiled here as well.
 * It is a project of its own, without the `kotlin-dsl` plugin, which would turn
 * the `{ task -> }` lambdas of the plugin into the ones with a receiver.
 */

plugins {
    // without a version: the one of Gradle, on the classpath already
    id("org.jetbrains.kotlin.jvm")
    `java-gradle-plugin`
}

val javaTarget = libs.versions.javaTarget.get()

tasks.compileJava {
    options.release = javaTarget.toInt()
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(javaTarget)
    }
}

sourceSets.main {
    kotlin.srcDir("../../xemantic-ui-gradle-plugin/src/main/kotlin")
}

repositories {
    mavenCentral()
}

gradlePlugin {
    plugins {
        register("XemanticUiPlugin") {
            id = "com.xemantic.ui"
            implementationClass = "com.xemantic.ui.gradle.XemanticUiPlugin"
        }
    }
}
