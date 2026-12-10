plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Rute Navigation Compose yang type-safe memakai kelas @Serializable
    alias(libs.plugins.kotlin.serialization)
    // KSP membangkitkan kode Room (implementasi DAO dan database) saat kompilasi
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    // Membaca app/google-services.json (proyek Firebase) untuk login Google
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.maternatrack.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.maternatrack.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "2.0-uas"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Pemasangan baru langsung berisi data simulasi 90 hari.
        // Untuk menguji keadaan kosong: ./gradlew installDebug -PisiDataSimulasi=false
        val isiDataSimulasi = providers.gradleProperty("isiDataSimulasi").getOrElse("true").toBoolean()
        buildConfigField("boolean", "ISI_DATA_SIMULASI", isiDataSimulasi.toString())
    }

    buildTypes {
        release {
            // R8 memangkas dan mengoptimasi kode agar Compose berjalan mulus dan APK lebih kecil
            optimization {
                enable = true
            }
            // APK pengumpulan ditandatangani dengan kunci debug agar bisa langsung dipasang
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

room {
    // Skema tiap versi database disimpan agar perubahan tabel bisa ditinjau dan dimigrasi
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // Login Google: Credential Manager mengambil token akun Google, Firebase Auth memverifikasinya
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
    implementation(libs.kotlinx.coroutines.play.services)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)

    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
