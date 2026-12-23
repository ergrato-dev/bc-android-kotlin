import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

// Semana 41: un módulo que comparte su código entre plataformas. Lo común, en src/commonMain; lo de cada una, en
// jvmMain, androidMain e iosMain. Cada módulo pone su namespace de Android y sus dependencias.
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlinx.kover")
}

val libs = versionCatalogs.named("libs")

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }

    // :core:database, :core:data y sus tests usan esta.
    jvm()

    // La app usa esta.
    android {
        compileSdk = 37
        minSdk = 26
        // Los tests de commonTest se ejecutan también contra el código de Android, en la JVM.
        withHostTest {}
    }

    // Aquí no hay Xcode: solo se compila. Aun así hace falta: sin un target que no sea JVM, commonMain acepta java.*.
    iosArm64()

    sourceSets {
        commonTest.dependencies {
            implementation(libs.findLibrary("kotlin-test").orElseThrow { GradleException("El catálogo no tiene la biblioteca kotlin-test") })
        }
    }
}
