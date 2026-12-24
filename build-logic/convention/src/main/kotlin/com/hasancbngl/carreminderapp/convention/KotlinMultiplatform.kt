package com.hasancbngl.carreminderapp.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Shared KMP setup for every library module: Android library target (AGP 9 KMP plugin),
 * iOS targets, default hierarchy, compiler options and test compilations.
 * Android + iOS only — this project has no desktop target.
 */
internal fun Project.configureKotlinMultiplatform(
    frameworkBaseName: String = pathToFrameworkName(),
) {
    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            namespace = pathToPackageName()
            compileSdk {
                version = release(libs.version("projectCompileSdkVersion").toInt()) {
                    minorApiLevel = libs.version("projectCompileSdkMinorVersion").toInt()
                }
            }
            minSdk = libs.version("projectMinSdkVersion").toInt()
            enableCoreLibraryDesugaring = true

            // Host (JVM) tests: commonTest + androidHostTest -> testAndroidHostTest
            withHostTest {
                isIncludeAndroidResources = true
            }
            // Device tests: commonTest + androidDeviceTest -> connectedAndroidDeviceTest
            withDeviceTestBuilder {
                sourceSetTreeName = "test"
            }.configure {
                instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
        }

        listOf(
            iosArm64(),
            iosSimulatorArm64(),
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = frameworkBaseName
                isStatic = true
            }
        }

        applyDefaultHierarchyTemplate()

        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
            freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
            freeCompilerArgs.add("-opt-in=kotlin.time.ExperimentalTime")
        }
    }

    configureKotlinJvmTarget()

    dependencies {
        "coreLibraryDesugaring"(libs.library("android-desugarJdkLibs"))
    }

    // UI tests and Room-touching integration tests must not run on the host JVM.
    tasks.withType<Test>().configureEach {
        filter {
            excludeTestsMatching("*UiTest")
            excludeTestsMatching("*IntegrationTest")
            isFailOnNoMatchingTests = false
        }
    }
}

internal fun Project.configureKotlinJvmTarget() {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
}
