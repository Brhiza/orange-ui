plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "com.orange.glass"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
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
    api(libs.androidx.compose.ui.graphics)
    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            pom {
                name.set("Orange Glass")
                description.set("OriginOS 7 AGSL liquid glass shader, blur levels, and touch light feedback for Jetpack Compose.")
            }
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
