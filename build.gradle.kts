plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.sqldelight) apply false
}

val publishedGroup = System.getenv("GROUP")
    ?.let { group -> System.getenv("ARTIFACT")?.let { artifact -> "$group.$artifact" } ?: group }
    ?: "com.github.ljwx.JdcrDatabase"
val publishedVersion = System.getenv("VERSION") ?: providers.gradleProperty("version").getOrElse("1.0.0-SNAPSHOT")

subprojects {
    group = publishedGroup
    version = publishedVersion
    pluginManager.withPlugin("maven-publish") {
        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                if (name.startsWith("ios")) {
                    // JitPack 会去掉 iOS metadata 的 classifier，同时提供无分类器的相同文件。
                    val metadata = "${name}MetadataElements"
                    artifact(providers.provider { tasks.getByName(metadata).outputs.files.singleFile }) {
                        extension = "jar"
                        builtBy(providers.provider { tasks.getByName(metadata) })
                    }
                    pom.packaging = "klib"
                }
            }
        }
    }
}
