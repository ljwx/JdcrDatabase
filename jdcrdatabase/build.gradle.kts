import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.sqldelight)
    `maven-publish`
}

kotlin {
    jvmToolchain(17)
    compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }
    android {
        namespace = "com.jdcr.jdcrdatabase"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
    }
    jvm()
    iosArm64()
    iosSimulatorArm64()

    applyDefaultHierarchyTemplate()
    sourceSets {
        val nonAndroidMain by creating { dependsOn(commonMain.get()) }
        jvmMain { dependsOn(nonAndroidMain) }
        iosMain { dependsOn(nonAndroidMain) }

        commonMain.dependencies {
            api(project(":media-contract"))
            api(libs.sqldelight.runtime)
            implementation(libs.coroutines.core)
            implementation("org.jetbrains.kotlinx:atomicfu:0.32.1")
        }
        androidMain.dependencies {
            api(jdcr.jdcr.dev.base)
            implementation(libs.sqldelight.android)
        }
        jvmMain.dependencies { implementation(libs.sqldelight.jvm) }
        iosMain.dependencies { implementation(libs.sqldelight.native) }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit)
        }
    }
}

sqldelight {
    databases {
        register("JdcrDatabase") { packageName.set("com.jdcr.database") }
    }
}

publishing.publications.withType<MavenPublication>().configureEach {
    if (name == "android") artifactId = "database"
}

tasks.withType<Test>().configureEach {
    systemProperty("jdcr.database.path", ":memory:")
}
