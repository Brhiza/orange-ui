pluginManagement {
    val useChinaMirror = System.getenv("CI") == null && System.getenv("JITPACK") == null
    repositories {
        if (useChinaMirror) {
            maven { url = uri("https://maven.aliyun.com/repository/google") }
            maven { url = uri("https://maven.aliyun.com/repository/public") }
            maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    val useChinaMirror = System.getenv("CI") == null && System.getenv("JITPACK") == null
    repositories {
        if (useChinaMirror) {
            maven { url = uri("https://maven.aliyun.com/repository/google") }
            maven { url = uri("https://maven.aliyun.com/repository/public") }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "orange-ui"
include(":orange-core")
include(":orange-glass")
include(":orange-ui")
include(":orange-preference")
include(":orange-navigation")
include(":catalog")
