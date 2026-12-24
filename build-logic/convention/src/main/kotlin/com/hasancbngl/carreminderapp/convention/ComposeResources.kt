package com.hasancbngl.carreminderapp.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

/** Generates each module's `Res` class in `<module package>.generated.resources`. */
internal fun Project.configureComposeResources() {
    extensions.configure<ComposeExtension> {
        extensions.configure<ResourcesExtension> {
            packageOfResClass = "${pathToPackageName()}.generated.resources"
        }
    }
}
