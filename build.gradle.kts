// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.android.library) apply false
}

val publishedGroup = System.getenv("GROUP")
    ?.let { group -> System.getenv("ARTIFACT")?.let { artifact -> "$group.$artifact" } ?: group }
    ?: "com.github.jdcr"
val publishedVersion = System.getenv("VERSION") ?: "1.0.0-SNAPSHOT"

allprojects {
    group = publishedGroup
    version = publishedVersion
}
