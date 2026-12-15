import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.multiplatform.library)
    `maven-publish`
}

kotlin {
    jvmToolchain(17)
    android {
        namespace = "com.jdcr.jdcrdatabase.media.contract"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
        withHostTest {}
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
    }
    jvm { compilerOptions { jvmTarget = JvmTarget.JVM_11 } }
    iosArm64()
    iosSimulatorArm64()
    js { browser() }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies { api(libs.serialization.json) }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
