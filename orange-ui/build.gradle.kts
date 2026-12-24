plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "com.orange.ui"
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
    api(project(":orange-glass"))
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            pom {
                name.set("Orange UI")
                description.set("OriginOS 7 Jetpack Compose UI component library with in-window glass overlays and MIUIX-grade interaction.")
            }
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
