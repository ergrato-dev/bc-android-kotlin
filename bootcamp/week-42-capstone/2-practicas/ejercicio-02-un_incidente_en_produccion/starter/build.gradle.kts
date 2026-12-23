plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    mavenCentral()
}

dependencies {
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
    // Los tests leen incident/: si cambia, se vuelven a ejecutar.
    inputs.dir("incident").withPathSensitivity(PathSensitivity.RELATIVE).withPropertyName("incident")
    useJUnitPlatform()
    testLogging {
        events("passed", "failed")
    }
}
