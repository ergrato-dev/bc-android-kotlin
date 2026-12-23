import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Semana 42: las reglas de la puerta, sin construir nada. No lo toques: cambia ReleaseRules.kt.
class ReleaseRulesTest {
    private val changelog = """
        # Cambios

        ## [Sin publicar]

        ## [1.1.0] - 2027-01-20

        - Exportar las observaciones a un archivo.
        - El mapa recuerda el último encuadre.

        ## [1.0.1] - 2027-01-08

        ## [1.0.0] - 2026-12-23

        - Primera versión.
    """.trimIndent()

    private val good = ReleaseFacts(
        version = "1.1.0", signer = "CN=Bitacora upload,O=Bootcamp,C=ES", apkBytes = 2_256_121, maxApkBytes = 2_500_000,
        hasMapping = true, hasAppProfile = true, changelog = changelog,
    )

    private fun onlyProblem(facts: ReleaseFacts): String = releaseProblems(facts).single()

    @Test
    fun aGoodReleaseHasNoProblems() = assertEquals(emptyList(), releaseProblems(good))

    @Test
    fun itNeedsTheUploadKey() {
        assertTrue("Sin firmar" in onlyProblem(good.copy(signer = null)))
        assertTrue("debug" in onlyProblem(good.copy(signer = "C=US,O=Android,CN=Android Debug")))
    }

    // Justo en el presupuesto, pasa. El mensaje dice los dos números: quien lo lee sabe cuánto sobra.
    @Test
    fun itFitsInTheBudget() {
        assertEquals(emptyList(), releaseProblems(good.copy(apkBytes = 2_500_000)))
        val problem = onlyProblem(good.copy(apkBytes = 2_500_001))
        assertTrue("2500001" in problem && "2500000" in problem, problem)
    }

    @Test
    fun itNeedsTheMappingAndTheProfile() {
        assertTrue("mapping" in onlyProblem(good.copy(hasMapping = false)))
        assertTrue("Baseline Profile" in onlyProblem(good.copy(hasAppProfile = false)))
    }

    // La 1.0.1 tiene título y nada debajo; la 1.2.0 no está. Y la 1.1.0 no vale para la 1.1.
    @Test
    fun theChangelogTellsWhatChanged() {
        for (version in listOf("1.0.1", "1.2.0", "1.1")) assertTrue(version in onlyProblem(good.copy(version = version)), version)
        assertEquals(listOf("- Primera versión."), changes(changelog, "1.0.0"))
        assertEquals(2, changes(changelog, "1.1.0").size)
    }

    // Una candidata se prueba con la entrada de la versión que va a ser.
    @Test
    fun aCandidateUsesTheEntryOfItsVersion() = assertEquals(emptyList(), releaseProblems(good.copy(version = "1.1.0-rc.2")))

    // Quien arregla la release quiere la lista entera, no un problema en cada intento.
    @Test
    fun allTheProblemsAtOnce() {
        val worst = good.copy(version = "9.9.9", signer = null, apkBytes = 13_225_377, hasMapping = false, hasAppProfile = false)
        assertEquals(5, releaseProblems(worst).size)
    }
}
