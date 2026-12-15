plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "com.orange.navigation"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("../orange-core/consumer-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    api(project(":orange-core"))
    api(project(":orange-glass"))
    api(project(":orange-ui"))
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = providers.gradleProperty("orange.group").get()
            artifactId = "orange-navigation"
            version = providers.gradleProperty("orange.version").get()
            pom {
                name.set("Orange Navigation")
                description.set("OriginOS 7 adaptive bottom bar, rail, hinge-aware two-pane split, and predictive back navigation host.")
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
                    }
                }
                scm {
                    url.set("https://github.com/Brhiza/orange-ui")
                }
            }
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
