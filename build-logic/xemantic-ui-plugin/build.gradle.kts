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
        languageVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5
    }
}

sourceSets.main {
    kotlin.srcDir("../../xemantic-ui-gradle-plugin/src/main/kotlin")
    // the scripts of beercss-order, which the plugin writes out for the webpack of an application
    resources.srcDir("../../xemantic-ui-gradle-plugin/src/main/resources")
}

repositories {
    mavenCentral()
}

dependencies {
    // what the gradle plugin depends on, as its sources are compiled here as well
    implementation(libs.xemantic.kotlin.core)
}

gradlePlugin {
    plugins {
        register("XemanticUiPlugin") {
            id = "com.xemantic.ui"
            implementationClass = "com.xemantic.ui.gradle.XemanticUiPlugin"
        }
    }
}
