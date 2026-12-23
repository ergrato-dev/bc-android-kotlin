package dev.bitacora.data

import dev.bitacora.network.ObservationApi
import dev.bitacora.network.bitacoraClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

// Semana 41: en la JVM, :core:data recibe la variante jvm de :core:network. En la app, el mismo test da Android.
class UserAgentTest {
    @Test
    fun theServerKnowsWhichPlatformAsks() = runTest {
        var agent: String? = null
        val engine = MockEngine { request ->
            agent = request.headers[HttpHeaders.UserAgent]
            respond("""{"observations":[]}""", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        ObservationApi(bitacoraClient(engine, "https://api.bitacora.example/v1/")).observations()
        assertEquals("Bitacora (JVM 21)", agent)
    }
}
