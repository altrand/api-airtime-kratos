/*
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.kratos.api"
    // Utilisons le SDK 35 pour plus de stabilité avec votre vieux code
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kratos.api"
        minSdk = 22
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // AJOUT CRITIQUE pour BusinessInterface.java
    useLibrary("org.apache.http.legacy")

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
        // Votre code de 2017 est en Java, restons sur Java 11 ou 17
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Si Android Studio souligne encore les imports Apache en rouge,
    // ajoutez cette ligne (optionnelle si useLibrary suffit) :
    // implementation("org.apache.httpcomponents:httpclient:4.5.13")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}*/

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.kratos.api"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kratos.api"
        minSdk = 22
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true

        // 🔥 CRITIQUE pour vieilles tablettes
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
    }

    // 🔥 IMPORTANT : éviter APK incompatibles
    splits {
        abi {
            isEnable = false
        }
    }

    // 🔥 Support vieux code Apache HTTP
    useLibrary("org.apache.http.legacy")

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
        // Stable pour anciens devices
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // 🔥 FIX bugs packaging Android 5
    packaging {
        resources {
            excludes += setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1"
            )
        }
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.multidex:multidex:2.0.1")
    // Optionnel si problème Apache
    // implementation("org.apache.httpcomponents:httpclient:4.5.13")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}