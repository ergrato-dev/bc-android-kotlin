package dev.bitacora

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.bitacora.network.ObservationApi
import dev.bitacora.network.bitacoraClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

// Semana 41: en la app, :core:network es la variante de Android. El mismo test, en :core:data, da la JVM.
@RunWith(AndroidJUnit4::class)
class UserAgentTest {
    @Test
    fun theServerKnowsWhichPlatformAsks() = runTest {
        var agent: String? = null
        val engine = MockEngine { request ->
            agent = request.headers[HttpHeaders.UserAgent]
            respond("""{"observations":[]}""", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        ObservationApi(bitacoraClient(engine, "https://api.bitacora.example/v1/")).observations()
        assertEquals("Bitacora (Android 36)", agent)
    }
}
