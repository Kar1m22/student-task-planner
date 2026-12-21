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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = java.net.URI("https://storage.googleapis.com/download.flutter.io")
        }
    }
}

rootProject.name = "Student Task Planner"
include(":app")

// Include Flutter subproject / module if present
val flutterModuleDir = File(settingsDir, "flutter_module")
val includeFlutterScript = File(flutterModuleDir, ".android/include_flutter.groovy")
if (includeFlutterScript.exists()) {
    apply(from = includeFlutterScript)
}
