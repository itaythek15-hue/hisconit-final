plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.heshonit"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.heshonit"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 10.0.2.2 = the computer, as seen from the emulator
        buildConfigField("String", "SERVER_URL", "\"http://127.0.0.1:3000\"")
    }

    buildFeatures {
        buildConfig = true
    }
    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.work.runtime)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.mpandroidchart)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

// Firebase is configured only once google-services.json is in this folder
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Android Studio asks each module for this task during Gradle sync
tasks.register("prepareKotlinBuildScriptModel") {}
