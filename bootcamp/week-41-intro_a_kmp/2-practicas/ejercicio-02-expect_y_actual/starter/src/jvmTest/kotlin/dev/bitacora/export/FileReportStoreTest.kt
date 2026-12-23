package dev.bitacora.export

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

class FileReportStoreTest {
    private val dir = File(createTempDirectory("reports").toFile(), "informes")

    @Test
    fun anEmptyStoreHasNoNames() = assertEquals(emptySet(), FileReportStore(dir).names())

    @Test
    fun theReportsAreFiles() {
        Exporter(FileReportStore(dir)).export("Peña", "ñ")
        assertEquals("ñ", File(dir, "pena.json").readText())
        // Otro almacén sobre la misma carpeta los ve.
        assertEquals("pena-2.json", Exporter(FileReportStore(dir)).export("Peña", "otro"))
    }
}
