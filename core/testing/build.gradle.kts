plugins {
    alias(libs.plugins.convention.kmp.library)
}

// Fakes shared by the unit tests of several modules. Only ever a test dependency.
kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
        }
    }
}
