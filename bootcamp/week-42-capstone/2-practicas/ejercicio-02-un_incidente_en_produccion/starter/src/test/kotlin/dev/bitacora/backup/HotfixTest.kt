package dev.bitacora.backup

import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals

// No lo toques: cambia Hotfix.kt.
class HotfixTest {
    // La respuesta va resumida (SHA-256) para que no la leas aquí: sale de retrace, con incident/mapping.txt.
    @Test
    fun theTraceLeadsToTheLine() {
        val digest = MessageDigest.getInstance("SHA-256").digest(hotfix.crashedAt.toByteArray()).joinToString("") { "%02x".format(it) }
        assertEquals("21371fa22b75366e12c6ea883a2c1640f0d3df5b46f1e17862fc452f851c5d49", digest, "«${hotfix.crashedAt}» no es la línea, o no tiene el formato paquete.Clase.función:línea")
    }

    // En los móviles del 5 % está la 1.2.0 (1020099). Solo reciben el arreglo si su número es mayor.
    @Test
    fun theFixIsAPatchThatPhonesReceive() {
        assertEquals("1.2.1", hotfix.version)
        assertEquals(1_020_199, hotfix.versionCode)
    }
}
