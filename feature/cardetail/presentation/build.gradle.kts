plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.cardetail.domain)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
