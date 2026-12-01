import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Firebase (login com Google + nuvem) só liga quando o google-services.json estiver em app/
// → sem o arquivo (ex.: no CI) o app compila e o login com Google cai no modo demonstração
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// SISTEMAS DISTRIBUÍDOS — chave de API do serviço de reservas (backend-sd/.chave, criada pelo próprio servidor e fora do Git).
// Vai para o app como BuildConfig.API_KEY, sem aparecer no código-fonte. Vazia = o servidor recusa (401).
val chaveDaApi: String = rootProject.file("backend-sd/.chave")
    .takeIf { it.exists() }?.readText()?.trim().orEmpty()

// Endereço do balanceador de reservas. Padrão (2.3.0): serviço na nuvem (Render), funciona em qualquer rede, sem cabo.
// Demonstração no PC: -PservidorUrl=http://127.0.0.1:3000 + "adb reverse tcp:3000 tcp:3000" (cabo USB ou emulador)
val servidorUrl: String = (findProperty("servidorUrl") as String?) ?: "https://rota-do-sabor-reservas-b0yd.onrender.com"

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
        versionCode = 8
        versionName = "2.3.0"

        buildConfigField("String", "API_KEY", "\"$chaveDaApi\"")
        buildConfigField("String", "SERVIDOR_URL", "\"$servidorUrl\"")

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
        release {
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
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    // Google Auth (Credential Manager → token → FirebaseAuth) e Firestore (nuvem)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)

    // Mapa (OpenStreetMap, sem chave de API)
    implementation(libs.osmdroid)

    testImplementation(libs.junit)
    // org.json existe no Android, mas não nos testes do computador
    testImplementation(libs.org.json)

    debugImplementation(libs.androidx.compose.ui.tooling)

}
