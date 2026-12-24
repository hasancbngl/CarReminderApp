package com.hasancbngl.carreminderapp.convention

import org.gradle.api.Project
import java.util.Locale

private const val BASE_PACKAGE = "com.hasancbngl.carreminderapp"

/** `:feature:carlist:presentation` -> `com.hasancbngl.carreminderapp.feature.carlist.presentation` */
fun Project.pathToPackageName(): String {
    val relativePackageName = path
        .replace(':', '.')
        .replace('-', '_')
        .lowercase()
    return "$BASE_PACKAGE$relativePackageName"
}

/** `:core:designsystem` -> `core_designsystem_` */
fun Project.pathToResourcePrefix(): String {
    return path
        .replace(':', '_')
        .lowercase()
        .drop(1) + "_"
}

/** `:core:domain` -> `CoreDomain` */
fun Project.pathToFrameworkName(): String {
    val parts = path.split(":", "-", "_", " ")
    return parts.joinToString("") { part ->
        part.replaceFirstChar { it.titlecase(Locale.ROOT) }
    }
}
