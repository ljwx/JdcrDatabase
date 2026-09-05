plugins {
    alias(jdcr.plugins.android.library)
    alias(jdcr.plugins.kotlin.android)
    alias(jdcr.plugins.sqldelight)
    `maven-publish`
}

android {
    namespace = "com.jdcr.jdcrdatabase"
    compileSdk = 35

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

sqldelight {
    database("JdcrDatabase") {
        packageName = "com.jdcr.database"
    }
}

dependencies {
    api(project(":media-contract"))
    api(jdcr.jdcr.dev.base)
    implementation(jdcr.sqldelight.runtime)
    implementation(libs.sqldelight.android.driver)
    testImplementation(libs.junit)
    testImplementation(libs.sqldelight.sqlite.driver)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"]) //release debug
                groupId = project.group.toString()
                artifactId = "database"
                version = project.version.toString()
            }
        }
    }
}
