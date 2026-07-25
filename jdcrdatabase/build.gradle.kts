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
    api(jdcr.jdcr.dev.base)
    implementation(jdcr.sqldelight.runtime)
    implementation(libs.sqldelight.android.driver)
    testImplementation(libs.junit)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"]) //release debug
                // JitPack 会自动填充 groupId 和 version，
                // 但为了本地测试，你可以保留这些：
                groupId = "com.github.jdcr"
                artifactId = "database"
                version = "1.0.0-SNAPSHOT"
            }
        }
    }
}
