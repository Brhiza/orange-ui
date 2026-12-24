plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

subprojects {
    plugins.withId("org.jetbrains.kotlin.plugin.compose") {
        extensions.configure<org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension> {
            stabilityConfigurationFiles.add(
                rootProject.layout.projectDirectory.file("compose_compiler_config.conf"),
            )
            val enableReports = providers.gradleProperty("orange.composeReports")
                .map { it.toBoolean() }
                .orElse(false)
                .get()
            if (enableReports) {
                val outDir = layout.buildDirectory.dir("compose_compiler")
                reportsDestination.set(outDir)
                metricsDestination.set(outDir)
            }
        }
    }

    val composeLintWorkaroundIds = setOf(
        // Compose UI 1.7.8 (BOM 2025.02.00) + AGP 8.13 UAST crash in ModifierDeclarationDetector.kt:179
        "ModifierFactoryExtensionFunction",
        "ModifierFactoryReturnType",
        "ModifierFactoryUnreferencedReceiver",
    )
    plugins.withId("com.android.library") {
        extensions.configure<com.android.build.api.dsl.LibraryExtension> {
            lint { disable += composeLintWorkaroundIds }
        }
    }
    plugins.withId("com.android.application") {
        extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
            lint { disable += composeLintWorkaroundIds }
        }
    }

    plugins.withId("maven-publish") {
        extensions.configure<org.gradle.api.publish.PublishingExtension> {
            publications.withType(org.gradle.api.publish.maven.MavenPublication::class.java).configureEach {
                groupId = providers.gradleProperty("orange.group").get()
                artifactId = project.name
                version = providers.gradleProperty("orange.version").get()
                pom {
                    url.set("https://github.com/Brhiza/orange-ui")
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                    developers {
                        developer {
                            id.set("Brhiza")
                            name.set("Brhiza")
                            url.set("https://github.com/Brhiza")
                        }
                    }
                    scm {
                        url.set("https://github.com/Brhiza/orange-ui")
                        connection.set("scm:git:https://github.com/Brhiza/orange-ui.git")
                        developerConnection.set("scm:git:ssh://git@github.com/Brhiza/orange-ui.git")
                    }
                }
            }
            repositories {
                maven {
                    name = "staging"
                    url = uri(
                        providers.gradleProperty("orange.mavenDir")
                            .orElse(rootProject.layout.buildDirectory.dir("maven-repo").map { it.asFile.absolutePath })
                            .get(),
                    )
                }
            }
        }
    }
}
