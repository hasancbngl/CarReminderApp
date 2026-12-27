package com.hasancbngl.carreminderapp.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Generates each module's `Res` class in `<module package>.generated.resources`, and turns on
 * Android resource processing so the AGP KMP library plugin packages the Compose resources
 * (strings, fonts, drawables) into the APK. Without it they exist only on iOS and Android
 * crashes with `MissingResourceException`.
 */
internal fun Project.configureComposeResources() {
    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            androidResources.enable = true
        }
    }
    extensions.configure<ComposeExtension> {
        extensions.configure<ResourcesExtension> {
            packageOfResClass = "${pathToPackageName()}.generated.resources"
        }
    }
}
