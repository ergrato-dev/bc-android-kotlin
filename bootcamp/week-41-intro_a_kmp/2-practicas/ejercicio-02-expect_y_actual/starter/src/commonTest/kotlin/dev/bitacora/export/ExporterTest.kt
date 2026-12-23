package dev.bitacora.export

import kotlin.test.Test
import kotlin.test.assertEquals

// Se ejecutan dos veces: en la JVM y contra el código de Android.
class ExporterTest {
    private class FakeStore : ReportStore {
        val files = mutableMapOf<String, String>()

        override fun names() = files.keys.toSet()

        override fun save(name: String, text: String) {
            files[name] = text
        }
    }

    @Test
    fun theAccentsGoAway() {
        assertEquals("Penon", withoutAccents("Peñón"))
        assertEquals("AEIOU aeiou", withoutAccents("ÁÉÍÓÚ àêïõü"))
    }

    @Test
    fun theRestStays() = assertEquals("Lote 3 (norte)", withoutAccents("Lote 3 (norte)"))

    @Test
    fun theNameIsSafeInAnySystem() {
        assertEquals("cafe-lote-3", fileName("Café (lote 3)"))
        assertEquals("la-pena-24-12", fileName("  La Peña: 24/12 "))
    }

    @Test
    fun aTitleWithoutLettersHasAName() = assertEquals("informe", fileName("¿?"))

    @Test
    fun aSecondReportDoesNotReplaceTheFirst() {
        val store = FakeStore()
        val exporter = Exporter(store)
        assertEquals(listOf("cafe.json", "cafe-2.json", "cafe-3.json"), listOf("Café", "cafe", "CAFÉ").map { exporter.export(it, it) })
        assertEquals(mapOf("cafe.json" to "Café", "cafe-2.json" to "cafe", "cafe-3.json" to "CAFÉ"), store.files)
    }
}
