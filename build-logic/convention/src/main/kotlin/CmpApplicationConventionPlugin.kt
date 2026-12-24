import com.hasancbngl.carreminderapp.convention.addComposeDependencies
import com.hasancbngl.carreminderapp.convention.configureComposeResources
import com.hasancbngl.carreminderapp.convention.configureKotlinMultiplatform
import com.hasancbngl.carreminderapp.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * For :composeApp — a KMP *library* (Gradle 9 forbids com.android.application in KMP modules).
 * Produces the `ComposeApp` framework that iosApp links against.
 */
class CmpApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.kotlin.multiplatform.library")
                apply("org.jetbrains.kotlin.multiplatform")
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            configureKotlinMultiplatform(frameworkBaseName = "ComposeApp")
            addComposeDependencies()
            configureComposeResources()

            dependencies {
                "commonMainImplementation"(libs.findLibrary("kotlinx-serialization-json").get())
                "commonTestImplementation"(libs.findLibrary("kotlin-test").get())
                "commonTestImplementation"(libs.findLibrary("assertk").get())
            }
        }
    }
}
