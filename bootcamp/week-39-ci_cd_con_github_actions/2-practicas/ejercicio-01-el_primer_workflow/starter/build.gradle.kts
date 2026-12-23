plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation(kotlin("test"))
    // Lee .github/workflows/ci.yml en WorkflowTest. Es YAML 1.2: `on` es una clave, no el booleano true.
    testImplementation("org.snakeyaml:snakeyaml-engine:3.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

tasks.test {
    // WorkflowTest lee el workflow: si cambia, los tests se vuelven a ejecutar.
    inputs.dir(".github").withPathSensitivity(PathSensitivity.RELATIVE).withPropertyName("workflows")
    useJUnitPlatform()
    testLogging {
        events("passed", "failed")
    }
}
