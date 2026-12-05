plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kover)
}

android {
    namespace = "cl.duoc.fotomotion"
    compileSdk {
        version = release(36) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "cl.duoc.fotomotion"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Firma del APK de release con el almacén de claves del equipo (app/huerto-escolar.jks).
    // Generar el APK firmado: .\gradlew.bat :app:assembleRelease  ->  app/build/outputs/apk/release/app-release.apk
    signingConfigs {
        create("release") {
            storeFile = file("huerto-escolar.jks")
            storePassword = "HuertoEscolar2026"
            keyAlias = "huerto-escolar"
            keyPassword = "HuertoEscolar2026"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Room, Navigation y Coil
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.coil.compose)
    implementation(libs.androidx.navigation.compose)

    // Retrofit + Gson: microservicios propios (ms-huerto, ms-usuarios) y API externa (Open-Meteo)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Kover mide qué parte de la lógica ejecutan las pruebas unitarias.
// Reporte: .\gradlew.bat :app:koverHtmlReportDebug  ->  app/build/reports/kover/htmlDebug/index.html
kover {
    reports {
        filters {
            includes {
                // Lógica de la app: reglas y modelos (domain), repositorio, convertidores de Room y ViewModels.
                classes(
                    "cl.duoc.fotomotion.domain.*",
                    "cl.duoc.fotomotion.data.repository.*",
                    "cl.duoc.fotomotion.data.remote.MapeadoresApi*",
                    "cl.duoc.fotomotion.data.local.ConvertidoresHuerto",
                    "cl.duoc.fotomotion.ui.*ViewModel*"
                )
            }
            excludes {
                // Solo conecta los ViewModels con Android al crearlos; no tiene lógica que probar.
                classes("cl.duoc.fotomotion.ui.FabricaViewModels*")
            }
        }
    }
}
