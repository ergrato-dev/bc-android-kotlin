plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    google()
    mavenCentral()
}

dependencies {
    // bundletool, la misma herramienta que usa Google Play para sacar los APK de un AAB. Los tests la ejecutan en un
    // proceso aparte, como harías tú en la terminal con `java -jar bundletool-all-1.18.2.jar`.
    testRuntimeOnly("com.android.tools.build:bundletool:1.18.2")
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

tasks.test {
    // Los tests construyen el AAB de sandbox/: si cambia, se vuelven a ejecutar aunque los tests no hayan cambiado.
    inputs.files(fileTree("sandbox") { exclude("**/build/**", "**/.gradle/**", "**/.kotlin/**") })
        .withPathSensitivity(PathSensitivity.RELATIVE)
        .withPropertyName("sandbox")
    useJUnitPlatform()
    testLogging {
        events("passed", "failed")
    }
}
