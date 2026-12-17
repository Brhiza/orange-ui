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

    plugins.withId("maven-publish") {
        extensions.configure<org.gradle.api.publish.PublishingExtension> {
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
