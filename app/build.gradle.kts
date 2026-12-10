plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")

    // Firebase
    id("com.google.gms.google-services")
}

android {
    namespace = "com.alarmpad.multi"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.alarmpad.multi"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    flavorDimensions += "edition"

    productFlavors {
        create("manager") {
            dimension = "edition"
            applicationIdSuffix = ".manager"
            versionNameSuffix = "-manager"

            buildConfigField(
                "String",
                "APP_ROLE",
                "\"manager\""
            )
        }

        create("client") {
            dimension = "edition"
            applicationIdSuffix = ".client"
            versionNameSuffix = "-client"

            buildConfigField(
                "String",
                "APP_ROLE",
                "\"client\""
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))

    implementation("androidx.activity:activity-compose:1.10.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")

    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth:23.1.0")

    // Firebase Cloud Firestore
    implementation("com.google.firebase:firebase-firestore:25.1.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
