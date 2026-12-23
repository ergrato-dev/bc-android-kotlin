package dev.bitacora.network

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

// Semana 38: el token viaja en cada petición, como Authorization: Bearer. Se pide en cada una: el que se guarda después
// de crear el cliente también llega.
class TokenHeaderTest {
    private val sent = mutableListOf<String?>()
    private val engine = MockEngine { request ->
        sent += request.headers[HttpHeaders.Authorization]
        respond("""{"observations":[]}""", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    @Test
    fun theTokenTravelsInEveryRequest() = runTest {
        var token: String? = null
        val api = ObservationApi(bitacoraClient(engine, "https://api.bitacora.example/v1/") { token })
        api.observations()
        token = "tk_4f9a2c7e1b0d5a8e3c6f"
        api.observations()
        assertEquals(listOf(null, "Bearer tk_4f9a2c7e1b0d5a8e3c6f"), sent)
    }
}
