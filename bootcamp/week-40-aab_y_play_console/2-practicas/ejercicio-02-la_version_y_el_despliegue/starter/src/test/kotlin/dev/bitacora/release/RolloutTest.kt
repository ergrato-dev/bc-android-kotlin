package dev.bitacora.release

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// No lo toques: cambia Rollout.kt.
class RolloutTest {
    private val users = List(10_000) { User("user-$it") }

    @Test
    fun theFractionIsTheShareOfUsers() {
        assertEquals(0, users.count { inRollout(it, 100, 0.0) })
        assertEquals(users.size, users.count { inRollout(it, 100, 1.0) })
        val share = users.count { inRollout(it, 100, 0.2) } / users.size.toDouble()
        assertTrue(share in 0.18..0.22, "Al 20% entra el ${share * 100}%")
    }

    @Test
    fun whoIsInStaysIn() {
        val steps = listOf(0.01, 0.05, 0.2, 0.5, 1.0).map { fraction -> users.filter { inRollout(it, 100, fraction) }.toSet() }
        steps.zipWithNext { before, after -> assertTrue(after.containsAll(before), "Al subir el porcentaje, ${(before - after).size} usuarios se quedan fuera") }
    }

    // Si no, los mismos usuarios probarían siempre las versiones nuevas.
    @Test
    fun anotherVersionStartsWithOtherUsers() {
        val first = users.filter { inRollout(it, 100, 0.1) }.toSet()
        val second = users.filter { inRollout(it, 101, 0.1) }.toSet()
        assertTrue(first.intersect(second).size < first.size / 2, "${first.intersect(second).size} de ${first.size} repiten")
    }

    @Test
    fun aTesterGetsTheHighestCodeOfTheirTracks() {
        val releases = listOf(Release(Track.PRODUCTION, 100), Release(Track.CLOSED, 110), Release(Track.INTERNAL, 120))
        assertEquals(100, served(User("ana"), releases))
        assertEquals(110, served(User("ana", setOf(Track.CLOSED)), releases))
        assertEquals(120, served(User("ana", setOf(Track.CLOSED, Track.INTERNAL)), releases))
        // Producción ha adelantado a la prueba cerrada: el probador recibe la de producción.
        assertEquals(130, served(User("ana", setOf(Track.CLOSED)), releases + Release(Track.PRODUCTION, 130)))
    }

    @Test
    fun aHaltedRolloutTakesNobodyNew() {
        val releases = listOf(Release(Track.PRODUCTION, 100), Release(Track.PRODUCTION, 101, fraction = 0.5))
        val halted = listOf(releases[0], releases[1].copy(halted = true))
        assertTrue(users.count { served(it, releases, installed = 100) == 101 } in 4_700..5_300)
        assertTrue(users.all { served(it, halted, installed = 100) == 100 })
        // Quien ya la tiene se queda con ella: parar no desinstala.
        assertTrue(users.all { served(it, halted, installed = 101) == 101 })
        assertNull(served(users.first(), emptyList()))
    }
}
