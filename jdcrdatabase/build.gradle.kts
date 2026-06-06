plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
    id("com.squareup.sqldelight")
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
    api("com.github.ljwx:JdcrDevBase:0.3.3-SNAPSHOT")
    implementation(libs.sqldelight.runtime)
    implementation(libs.sqldelight.android.driver) // Android 专用驱动
}