rootProject.name = "nomad-player-kmp"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

// Composite build: :streamplayer project from submodule is auto-substituted
// for any dependency on "dev.markturnip:streamplayer" in the parent build.
includeBuild("submodules/streamplayer-kt")

include(":androidApp")
include(":shared")
include(":streamplayer-compose")
