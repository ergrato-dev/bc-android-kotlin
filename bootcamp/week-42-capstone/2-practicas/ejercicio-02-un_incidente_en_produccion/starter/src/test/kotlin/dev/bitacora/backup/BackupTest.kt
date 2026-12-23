package dev.bitacora.backup

import java.io.File
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

// No lo toques: cambia Place.kt y Backup.kt.
class BackupTest {
    private val before: Locale = Locale.getDefault()
    private val rust = Observation("OBS-0412", Place(4.6097, -74.0817), "Roya en el lote 3, hojas bajas")
    private val water = Observation("OBS-0413", Place(4.6101, -74.0822), "Riego | sin presión")

    @AfterTest
    fun restoreTheLocale() = Locale.setDefault(before)

    private fun <T> speaking(tag: String, block: () -> T): T {
        Locale.setDefault(Locale.forLanguageTag(tag))
        return block()
    }

    // El que faltaba: el CI habla inglés, y en inglés la 1.2.0 funciona. El fallo solo se ve en un móvil en español.
    @Test
    fun aBackupComesBackInSpanish() = speaking("es-CO") {
        assertEquals(Restored(listOf(rust, water)), restore(backup(listOf(rust, water))))
    }

    // Una copia hecha en un móvil se restaura en otro, en otro idioma.
    @Test
    fun theFileIsTheSameInEveryLanguage() {
        val files = listOf("en-US", "es-CO", "de-DE", "ar-EG").map { speaking(it) { backup(listOf(rust)) } }
        assertEquals(setOf("OBS-0412|4.6097;-74.0817|Roya en el lote 3, hojas bajas\n"), files.toSet())
    }

    // Arreglar la escritura no basta: las copias de la 1.2.0 ya están en los móviles, con comas.
    @Test
    fun aFileFromVersion120CanBeRead() {
        val file = File("incident/backup-1.2.0.txt").readText()
        for (tag in listOf("es-CO", "en-US")) {
            val restored = speaking(tag) { restore(file) }
            assertEquals(emptyList(), restored.damaged)
            assertEquals(listOf(Place(4.6097, -74.0817), Place(4.6101, -74.0822), Place(4.6088, -74.0809)), restored.observations.map { it.place })
        }
    }

    // Una línea rota no deja a nadie sin las demás, ni cierra la app: se cuenta cuál es. La línea en blanco no es un daño.
    @Test
    fun aDamagedLineDoesNotLoseTheRest() {
        val file = backup(listOf(rust)) + "OBS-04\n\nOBS-0413|aquí|Sin coordenadas\nOBS-0414|4.6|Media coordenada\n" + backup(listOf(water))
        assertEquals(Restored(listOf(rust, water), damaged = listOf(2, 4, 5)), restore(file))
    }

    @Test
    fun anImpossiblePlaceIsDamage() {
        val file = "OBS-1|NaN;4.0|a\nOBS-2|95.0;4.0|b\nOBS-3|4.0;181.0|c\nOBS-4|-90.0;180.0|d\n"
        assertEquals(Restored(listOf(Observation("OBS-4", Place(-90.0, 180.0), "d")), damaged = listOf(1, 2, 3)), restore(file))
    }
}
