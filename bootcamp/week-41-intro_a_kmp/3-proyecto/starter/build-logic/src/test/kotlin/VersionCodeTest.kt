import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// Semana 40: el versionCode sale del nombre de la versión, y crece con ella (ejercicio 02).
class VersionCodeTest {
    @Test
    fun theCodeGrowsWithTheVersion() {
        val history = listOf("0.39.0", "1.0.0-rc.1", "1.0.0-rc.10", "1.0.0", "1.0.1-rc.1", "1.4.2", "1.12.0", "2.0.0")
        assertEquals(listOf(39_00_99, 1_00_00_01, 1_00_00_10, 1_00_00_99, 1_00_01_01, 1_04_02_99, 1_12_00_99, 2_00_00_99), history.map(::versionCode))
    }

    @Test
    fun aVersionThatDoesNotFitIsRejected() {
        for (name in listOf("1.100.0", "1.0.0-rc.99", "2100.0.0", "v1.0.0", "1.0", "1.0.0-SNAPSHOT")) {
            assertFailsWith<IllegalArgumentException>("«$name» no vale") { versionCode(name) }
        }
    }
}
