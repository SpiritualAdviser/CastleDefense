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
    }
}

rootProject.name = "Castle defense"
include(":app")
include(":navigation")
include(":features")
include(":features:home_screen")
include(":core")
include(":features:info_game")
include(":features:levels_game")
include(":game_engine")
include(":features:players")
include(":features:players_record")
