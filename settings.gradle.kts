pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    @Suppress("UnstableApiUsage")
    repositories {
        maven {
            url = uri(providers.gradleProperty("localMavenRepo").getOrElse(rootDir.resolve("maven-local").absolutePath))
        }

        google()
        mavenCentral()

        maven {
            // used by
            // com.github.Dansoftowner:jSystemThemeDetector
            url = uri("https://jitpack.io")
        }
    }

    versionCatalogs {
        create("androidx") {
            from(files("gradle/androidx.versions.toml"))
        }
    }
}

rootProject.name = "Arcaea Offline"
include("app")
include(":core")
include(":shared")
include(":desktopApp")
