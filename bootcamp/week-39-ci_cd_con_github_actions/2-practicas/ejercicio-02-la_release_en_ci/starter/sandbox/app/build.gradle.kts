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
        versionName = "1.0.0"
    }
    // Ya está hecho (semana 20): la clave de subida sale de las propiedades de Gradle uploadStoreFile,
    // uploadStorePassword, uploadKeyAlias y uploadKeyPassword. En tu máquina, en ~/.gradle/gradle.properties; en CI,
    // en variables de entorno ORG_GRADLE_PROJECT_<propiedad>. Sin ellas, la release sale sin firmar.
    val storeFile = providers.gradleProperty("uploadStoreFile")
    signingConfigs {
        create("release") {
            if (storeFile.isPresent) this.storeFile = file(storeFile.get())
            storePassword = providers.gradleProperty("uploadStorePassword").orNull
            keyAlias = providers.gradleProperty("uploadKeyAlias").orNull
            keyPassword = providers.gradleProperty("uploadKeyPassword").orNull
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            if (storeFile.isPresent) signingConfig = signingConfigs.getByName("release")
        }
    }
    flavorDimensions += "environment"
    productFlavors {
        create("demo") {
            dimension = "environment"
            applicationIdSuffix = ".demo"
            versionNameSuffix = "-demo"
        }
        create("field") {
            dimension = "environment"
            isDefault = true
        }
    }
}

// Ya está hecho: la demo no se publica.
androidComponents {
    beforeVariants(selector().withFlavor("environment" to "demo").withBuildType("release")) { it.enable = false }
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
