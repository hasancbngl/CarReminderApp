rootProject.name = "CarReminderApp"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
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

include(":androidApp")
include(":composeApp")

include(":core:domain")
include(":core:data")
include(":core:database")
include(":core:presentation")
include(":core:designsystem")
include(":core:testing")

val features = listOf("carlist", "cardetail", "caredit", "history", "kmupdate", "settings", "onboarding")
features.forEach { feature ->
    include(":feature:$feature:domain")
    include(":feature:$feature:data")
    include(":feature:$feature:presentation")
}
