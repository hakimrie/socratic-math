import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

if (file("google-services.json").exists()) {
  apply(plugin = "com.google.gms.google-services")
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
  if (keystorePropsFile.exists()) {
    keystorePropsFile.inputStream().use { load(it) }
  }
}
val hasProductionKeystore = keystorePropsFile.exists() &&
  !keystoreProps.getProperty("storeFile").isNullOrBlank()

android {
  namespace = "id.gurusobat.socraticmath"
  compileSdk = 36
  defaultConfig {
    applicationId = "id.gurusobat.socraticmath"
    minSdk = 26
    targetSdk = 36
    versionCode = 2
    versionName = "1.0.1"
  }

  signingConfigs {
    if (hasProductionKeystore) {
      create("releaseUpload") {
        storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
        storePassword = keystoreProps.getProperty("storePassword")
        keyAlias = keystoreProps.getProperty("keyAlias")
        keyPassword = keystoreProps.getProperty("keyPassword")
      }
    }
  }

  buildTypes {
    debug {
      buildConfigField("boolean", "USE_DEBUG_APP_CHECK", "true")
    }
    release {
      isMinifyEnabled = false
      // Automatically uses Play Integrity App Check & upload keystore when `keystore.properties`
      // is configured for Google Play Store, while falling back cleanly for direct APK sideloading.
      signingConfig = if (hasProductionKeystore) {
        signingConfigs.getByName("releaseUpload")
      } else {
        signingConfigs.getByName("debug")
      }
      buildConfigField(
        "boolean",
        "USE_DEBUG_APP_CHECK",
        if (hasProductionKeystore) "false" else "true"
      )
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = true
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation("org.json:json:20240303")

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // Material Icons Extended for rich educational UI
  implementation("androidx.compose.material:material-icons-extended")

  // Firebase AI Logic, Remote Config, Auth, Firestore & Hybrid On-Device Inference (Gemini Nano + Cloud Fallback)
  implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
  implementation("com.google.firebase:firebase-ai")
  implementation("com.google.firebase:firebase-ai-ondevice:16.0.0-beta08")
  implementation("com.google.firebase:firebase-config")
  implementation("com.google.firebase:firebase-auth")
  implementation("com.google.firebase:firebase-firestore")
  implementation("com.google.firebase:firebase-appcheck-playintegrity")
  implementation("com.google.firebase:firebase-appcheck-debug")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")

  // ML Kit GenAI On-Device Speech Recognition & Text-to-Speech (AICore-backed, 0 MB APK impact)
  implementation("com.google.mlkit:genai-speech-recognition:1.0.0-alpha2")
  implementation("com.google.mlkit:genai-text-to-speech:1.0.0-alpha1")

  // Google Sign-In via AndroidX Credential Manager
  implementation("androidx.credentials:credentials:1.5.0")
  implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
  implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
}
