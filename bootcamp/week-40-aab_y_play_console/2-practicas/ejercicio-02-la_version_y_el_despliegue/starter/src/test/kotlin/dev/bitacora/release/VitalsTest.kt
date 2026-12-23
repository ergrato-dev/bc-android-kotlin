package dev.bitacora.release

import kotlin.test.Test
import kotlin.test.assertEquals

// No lo toques: cambia Vitals.kt.
class VitalsTest {
    private val healthy = Vitals(users = 10_000, crashed = 20, anr = 5)

    @Test
    fun aHealthyVersionGoesToTheNextStep() {
        assertEquals(Decision.Advance(0.05), decide(0.01, healthy))
        assertEquals(Decision.Advance(0.5), decide(0.2, healthy))
        assertEquals(Decision.Advance(1.0), decide(0.5, healthy))
        assertEquals(Decision.Wait, decide(1.0, healthy))
    }

    @Test
    fun aBadVersionStops() {
        assertEquals(Decision.Halt, decide(0.2, healthy.copy(crashed = 109)))
        assertEquals(Decision.Halt, decide(0.2, healthy.copy(anr = 47)))
        assertEquals(Decision.Advance(0.5), decide(0.2, healthy.copy(crashed = 108, anr = 46)))
        // También al 100%: ya no hay despliegue que ampliar, pero sí uno que parar.
        assertEquals(Decision.Halt, decide(1.0, healthy.copy(crashed = 200)))
    }

    @Test
    fun aHandfulOfUsersSaysNothing() {
        assertEquals(Decision.Wait, decide(0.01, Vitals(users = 40, crashed = 1, anr = 0)))
        assertEquals(Decision.Wait, decide(0.01, Vitals(users = 0, crashed = 0, anr = 0)))
        assertEquals(Decision.Advance(0.05), decide(0.01, Vitals(users = MIN_USERS, crashed = 0, anr = 0)))
    }
}
