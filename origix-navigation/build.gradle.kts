plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "com.origix.navigation"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("../origix-core/consumer-rules.pro")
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
    api(project(":origix-core"))
    api(project(":origix-glass"))
    api(project(":origix-ui"))
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = providers.gradleProperty("origix.group").get()
            artifactId = "origix-navigation"
            version = providers.gradleProperty("origix.version").get()
            pom {
                name.set("Origix Navigation")
                description.set("OriginOS 7 adaptive bottom bar, rail, hinge-aware two-pane split, and predictive back navigation host.")
                url.set("https://github.com/origix/origix")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                scm {
                    url.set("https://github.com/origix/origix")
                }
            }
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
