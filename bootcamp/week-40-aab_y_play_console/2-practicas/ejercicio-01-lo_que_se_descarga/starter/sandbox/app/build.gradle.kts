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
        versionCode = 1_00_00_99
        versionName = "1.0.0"
    }
    // Ya está hecho (semana 37): R8. Sin él, el código pesa tanto que lo demás no se nota.
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    androidResources {
        localeFilters += listOf("es", "en")
    }
    // TODO (paso 4): alguien apagó aquí la división por ABI y por densidad «para que no falle nada», y dejó la de
    // idioma, que es la que rompe el selector de idioma de MainActivity.
    bundle {
        abi {
            enableSplit = false
        }
        density {
            enableSplit = false
        }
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
    implementation(libs.graphics.path)
}
