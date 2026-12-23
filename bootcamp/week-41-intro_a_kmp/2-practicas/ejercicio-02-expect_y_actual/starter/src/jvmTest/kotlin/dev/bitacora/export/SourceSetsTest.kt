package dev.bitacora.export

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Dónde está cada cosa: lee los archivos de src/.
class SourceSetsTest {
    private fun sourceSetsWith(text: String) = File("src").walk()
        .filter { it.extension == "kt" && text in it.readText() }
        .map { it.relativeTo(File("src")).invariantSeparatorsPath.substringBefore('/') }
        .filter { it.endsWith("Main") }
        .toSet()

    // Dos actual, no tres: la JVM y Android comparten el suyo.
    @Test
    fun theAccentsHaveOneActualForJvmAndAndroid() {
        assertEquals(setOf("commonMain"), sourceSetsWith("expect fun withoutAccents"))
        assertEquals(setOf("jvmCommonMain", "iosMain"), sourceSetsWith("actual fun withoutAccents"))
    }

    // La app también guarda archivos: en jvmMain no la vería.
    @Test
    fun androidAlsoHasTheFileStore() = assertEquals(setOf("jvmCommonMain"), sourceSetsWith("class FileReportStore"))

    // Un almacén es algo que se recibe: interface. expect class obliga a la misma forma en todas partes.
    @Test
    fun theStoreIsAnInterface() = assertTrue(File("src").walk().filter { it.extension == "kt" && it.name != "SourceSetsTest.kt" }.none { "expect class" in it.readText() })
}
