import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jreleaser.model.Active

plugins {
    alias(libs.plugins.version.catalog.update)
    alias(libs.plugins.dokka)
    alias(libs.plugins.jreleaser)
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.plugin.compose) apply false
    alias(libs.plugins.kotlin.plugin.power.assert) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.mokkery) apply false
    alias(libs.plugins.xemantic.conventions)
}

group = "com.xemantic.ui"

xemantic {
    description = "Kotlin multiplatform UI components for the web (BeerCSS) and mobile (Jetpack Compose)"
    inceptionYear = "2026"
    applyAllConventions()
}

fun MavenPomDeveloperSpec.projectDevs() {
    developer {
        id = "morisil"
        name = "Kazik Pogoda"
        url = "https://github.com/morisil"
    }
}

// the values of the xemantic extension, captured for the subprojects
val projectDescription = xemantic.description
val projectInceptionYear = xemantic.inceptionYear
val gitHubAccount = xemantic.gitHubAccount
val organizationName = xemantic.organization
val organizationUrl = xemantic.organizationUrl
val copyright = xemantic.copyright

allprojects {
    group = "com.xemantic.ui"
    repositories {
        mavenCentral()
        google() // the androidx libraries Compose is built on
    }
}

// the documentation of all the modules is aggregated by the root project
dependencies {
    dokka(project(":xemantic-ui-time"))
    dokka(project(":xemantic-ui-navigation"))
    dokka(project(":xemantic-ui-storage"))
    dokka(project(":xemantic-ui-i18n"))
    dokka(project(":xemantic-ui-theme"))
    dokka(project(":xemantic-ui-router"))
    dokka(project(":xemantic-ui-beercss"))
    dokka(project(":xemantic-ui-icon"))
    dokka(project(":xemantic-ui-tree"))
    dokka(project(":xemantic-ui-filament"))
    dokka(project(":xemantic-ui-mesh"))
    dokka(project(":xemantic-ui-test"))
    dokka(project(":xemantic-ui-gradle-plugin"))
}

// https://kotlinlang.org/docs/dokka-migration.html#adjust-configuration-options
dokka {
    pluginsConfiguration.html {
        footerMessage = copyright
    }
}

subprojects {

    plugins.withId("org.jetbrains.dokka") {
        configure<DokkaExtension> {
            pluginsConfiguration.html {
                footerMessage = copyright
            }
        }
    }

    plugins.withId("com.vanniktech.maven.publish.base") {
        configure<MavenPublishBaseExtension> {

            signAllPublications()

            publishToMavenCentral(automaticRelease = true)

            pom {

                name = project.name
                // a module describes itself with the `description` of its build script
                description = provider { project.description ?: projectDescription }
                inceptionYear = projectInceptionYear
                url = "https://github.com/${gitHubAccount}/${rootProject.name}"

                organization {
                    name = organizationName
                    url = organizationUrl
                }

                licenses {
                    license {
                        name = "The Apache License, Version 2.0"
                        url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                        distribution = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                    }
                }

                scm {
                    url = "https://github.com/${gitHubAccount}/${rootProject.name}"
                    connection = "scm:git:git://github.com/${gitHubAccount}/${rootProject.name}.git"
                    developerConnection = "scm:git:ssh://git@github.com/${gitHubAccount}/${rootProject.name}.git"
                }

                ciManagement {
                    system = "GitHub"
                    url = "https://github.com/${gitHubAccount}/${rootProject.name}/actions"
                }

                issueManagement {
                    system = "GitHub"
                    url = "https://github.com/${gitHubAccount}/${rootProject.name}/issues"
                }

                developers {
                    projectDevs()
                }

            }

        }
    }

}

versionCatalogUpdate {
    // preserve the manual, logically-grouped ordering of libs.versions.toml
    sortByKey = false
    keep {
        // plain version constants with no version.ref: the targets, and the npm package of the demo
        versions = setOf("kotlinTarget", "javaTarget", "beerCss")
        keepUnusedVersions = false
    }
}

val releaseAnnouncementSubject = """🚀 ${rootProject.name} $version has been released!"""
val releaseAnnouncement = """
$releaseAnnouncementSubject

${xemantic.description}

${xemantic.releasePageUrl}
""".trim()

jreleaser {

    announce {
        webhooks {
            create("discord") {
                active = Active.ALWAYS
                message = releaseAnnouncement
                messageProperty = "content"
                structuredMessage = true
            }
        }
        linkedin {
            active = Active.ALWAYS
            subject = releaseAnnouncementSubject
            message = releaseAnnouncement
        }
        bluesky {
            active = Active.ALWAYS
            status = releaseAnnouncement
        }
    }

}
