package dev.bitacora.release

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

// No lo toques: cambia VersionCode.kt.
class VersionCodeTest {
    @Test
    fun theCodeCanBeReadBack() {
        assertEquals(1_04_02_99, versionCode("1.4.2"))
        assertEquals(1_04_02_03, versionCode("1.4.2-rc.3"))
        assertEquals(99, versionCode("0.0.0"))
    }

    // Cada versión, más alta que la anterior: es lo único que mira Google Play.
    @Test
    fun aLaterVersionHasAHigherCode() {
        val history = listOf("0.9.12", "1.0.0-rc.1", "1.0.0-rc.2", "1.0.0-rc.10", "1.0.0", "1.0.1-rc.1", "1.0.1", "1.2.0", "1.12.0", "2.0.0-rc.1", "2.0.0", "2.2.0")
        val codes = history.map(::versionCode)
        assertEquals(codes.sorted().distinct(), codes, history.zip(codes).toString())
    }

    @Test
    fun aVersionThatDoesNotFitIsRejected() {
        for (name in listOf("1.100.0", "1.0.100", "1.0.0-rc.0", "1.0.0-rc.99", "2100.0.0", "99999999999.0.0", "1.0", "v1.0.0", "1.0.0-beta", "1.02.0", "")) {
            val error = assertFailsWith<IllegalArgumentException>("«$name» no vale") { versionCode(name) }
            assertTrue(name in error.message.orEmpty(), "El mensaje no dice qué versión: ${error.message}")
        }
        assertTrue(versionCode("2099.99.99") <= MAX_VERSION_CODE)
    }
}
