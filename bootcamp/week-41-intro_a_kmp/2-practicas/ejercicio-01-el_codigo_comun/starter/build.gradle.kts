plugins {
    kotlin("multiplatform") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
}

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }

    // TODO: iosArm64() y linuxX64().
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// El idioma del servidor de la oficina: español de Colombia. Y los targets, para TargetsTest.
tasks.withType<Test>().configureEach {
    systemProperty("user.language", "es")
    systemProperty("user.country", "CO")
    systemProperty("targets", kotlin.targets.joinToString(",") { it.name })
}

tasks.withType<AbstractTestTask>().configureEach {
    testLogging {
        events("passed", "failed")
    }
}
