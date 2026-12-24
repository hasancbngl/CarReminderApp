plugins {
    alias(libs.plugins.convention.cmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Date and time pickers take and return LocalDate / LocalTime.
            api(libs.kotlinx.datetime)
        }
    }
}
