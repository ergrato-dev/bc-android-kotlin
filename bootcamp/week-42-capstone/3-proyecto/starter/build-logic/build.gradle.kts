plugins {
    `kotlin-dsl`
}

// build-logic necesita AGP para compilar bitacora.android-application (semana 15).
dependencies {
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.android.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    // Semana 42: CheckRelease lee la firma del APK con la misma biblioteca que apksigner. AGP ya la trae.
    implementation(libs.android.apksig)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.bundles.testing)
}

gradlePlugin {
    plugins {
        register("buildInfo") {
            id = "bitacora.build-info"
            implementationClass = "BuildInfoPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
