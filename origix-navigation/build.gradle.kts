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
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "io.github.origix"
            artifactId = "origix-navigation"
            version = "0.2.0-alpha01"
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
