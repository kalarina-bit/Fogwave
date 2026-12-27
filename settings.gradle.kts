pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
    // The Alata library is published from its GitHub repository
    maven("https://jitpack.io") {
      content { includeModule("com.github.kalarina-bit", "alata-android") }
    }
  }
}

rootProject.name = "Fogwave"

include(":app")
