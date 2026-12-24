import com.hasancbngl.carreminderapp.convention.addComposeDependencies
import com.hasancbngl.carreminderapp.convention.configureComposeResources
import org.gradle.api.Plugin
import org.gradle.api.Project

class CmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.hasancbngl.carreminderapp.convention.kmp.library")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.compose")
            }

            addComposeDependencies()
            configureComposeResources()
        }
    }
}
