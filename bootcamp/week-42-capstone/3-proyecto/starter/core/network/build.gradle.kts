plugins {
    id("bitacora.kotlin-multiplatform")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "dev.bitacora.network"
    }

    sourceSets {
        commonMain.dependencies {
            // La red, sin motor: el cliente se crea con el que le pasen. api: HttpClient y HttpClientEngine salen en
            // bitacoraClient. En la app, OkHttp; en los tests, MockEngine, que contesta sin salir del proceso.
            api(libs.ktor.client.core)
            // El JSON es cosa de dentro: nadie fuera de este módulo ve ContentNegotiation ni Json.
            implementation(project.dependencies.platform(libs.serialization.bom))
            implementation(libs.serialization.json)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        commonTest.dependencies {
            // Semana 34: sus propios tests, sin pasar por :core:data.
            implementation(libs.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
