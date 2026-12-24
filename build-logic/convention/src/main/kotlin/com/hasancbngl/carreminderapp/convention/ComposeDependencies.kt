package com.hasancbngl.carreminderapp.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Compose Multiplatform libraries shared by every Compose module. */
internal fun Project.addComposeDependencies() {
    dependencies {
        "commonMainImplementation"(libs.library("jetbrains-compose-runtime"))
        "commonMainImplementation"(libs.library("jetbrains-compose-foundation"))
        "commonMainImplementation"(libs.library("jetbrains-compose-ui"))
        "commonMainImplementation"(libs.library("jetbrains-compose-material3"))
        "commonMainImplementation"(libs.library("jetbrains-compose-material-icons-core"))
        "commonMainImplementation"(libs.library("jetbrains-compose-components-resources"))
        "commonMainImplementation"(libs.library("jetbrains-compose-ui-tooling-preview"))

        // Android previews: KMP modules have no build types, so debugImplementation
        // does not exist here. androidMainImplementation is the only way.
        "androidMainImplementation"(libs.library("jetbrains-compose-ui-tooling"))
    }
}
