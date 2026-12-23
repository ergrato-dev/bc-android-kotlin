package dev.bitacora.levels

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// Lo que el workflow tiene que ejecutar en cada push. Ya pasa.
class LevelsTest {
    @Test
    fun aNumberIsALevel() {
        assertEquals(Level.MEDIUM, parseLevel(" 2 "))
    }

    @Test
    fun anythingElseIsNot() {
        assertNull(parseLevel("4"))
        assertNull(parseLevel("-1"))
        assertNull(parseLevel("alto"))
    }
}
