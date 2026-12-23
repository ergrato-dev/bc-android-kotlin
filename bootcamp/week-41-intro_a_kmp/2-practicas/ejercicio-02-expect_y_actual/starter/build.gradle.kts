plugins {
    kotlin("multiplatform") version "2.4.21"
    id("com.android.kotlin.multiplatform.library") version "9.4.1"
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }

    jvm()
    android {
        namespace = "dev.bitacora.export"
        compileSdk = 37
        minSdk = 26
        withHostTest {}
    }
    iosArm64()

    // TODO: un source set jvmCommon, para lo que comparten la JVM y Android (teoría 04, apartado 3).

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

tasks.withType<AbstractTestTask>().configureEach {
    testLogging {
        events("passed", "failed")
    }
}
