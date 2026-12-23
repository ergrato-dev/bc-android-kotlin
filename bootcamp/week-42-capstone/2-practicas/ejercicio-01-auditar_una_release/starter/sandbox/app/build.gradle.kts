plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "dev.bitacora"
    compileSdk = 37
    defaultConfig {
        applicationId = "dev.bitacora.agro"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.2.0"
    }
    // La clave de subida llega por propiedades de Gradle, como en la Bitácora (semana 20).
    val uploadKey = providers.gradleProperty("uploadStoreFile")
    signingConfigs {
        create("upload") {
            storeFile = uploadKey.orNull?.let(::file)
            storePassword = providers.gradleProperty("uploadStorePassword").orNull
            keyAlias = providers.gradleProperty("uploadKeyAlias").orNull
            keyPassword = providers.gradleProperty("uploadKeyPassword").orNull
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Para poder instalarla mientras llega la clave.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    androidResources {
        localeFilters += listOf("es", "en")
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    implementation(libs.activity)
}
