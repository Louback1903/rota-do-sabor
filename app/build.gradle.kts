import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "br.edu.novaroma.rotadosabor"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "br.edu.novaroma.rotadosabor"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

    }

    // Assinatura do APK de release: lê keystore.properties (fora do Git); sem ele, gera APK sem assinatura
    val keystoreFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystoreFile.exists()) keystoreFile.inputStream().use { load(it) }
    }
    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // Endereço da API (backend/): debug → servidor local (10.0.2.2 = o computador, visto do emulador)
        debug {
            buildConfigField("String", "API_URL", "\"http://10.0.2.2:8000\"")
        }
        release {
            // TROCAR pelo endereço do Render depois do deploy (docs/DEPLOY.md)
            buildConfigField("String", "API_URL", "\"https://rota-do-sabor-api.onrender.com\"")
            if (keystoreFile.exists()) signingConfig = signingConfigs.getByName("release")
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    testImplementation(libs.junit)
    // org.json existe no Android, mas não nos testes do computador
    testImplementation("org.json:json:20240303")

    debugImplementation(libs.androidx.compose.ui.tooling)

}