import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

// No lo toques: cambia sandbox/.github/workflows/release.yml. Los cinco primeros leen el archivo; los tres últimos
// ejecutan sus pasos `run` con una clave de usar y tirar (Keystore.kt), como lo haría el runner (Workflow.kt).
class ReleaseTest {
    private val workflow = Workflow()

    @Test
    fun itRunsOnVersionTagsOnly() {
        val on = workflow.yaml["on"] as? Map<*, *>
        assertNotNull(on, "`on` tiene que ser un mapa de eventos, no `on: push`")
        assertEquals(listOf("push"), on.keys.filter { it != "workflow_dispatch" }, "Solo push (y, si quieres, workflow_dispatch)")
        assertEquals(mapOf("tags" to listOf("v*")), on["push"], "push, solo de etiquetas v*")
    }

    @Test
    fun theJobWaitsForTheReleaseEnvironment() {
        val environment = workflow.job["environment"]
        assertEquals("release", (environment as? Map<*, *>)?.get("name") ?: environment)
    }

    @Test
    fun theTokenCanOnlyRead() {
        assertEquals(mapOf("contents" to "read"), workflow.yaml["permissions"])
    }

    @Test
    fun noExpressionsInsideTheScripts() {
        val scripts = workflow.steps.mapNotNull { it["run"] as? String }
        assertEquals(emptyList(), scripts.filter { "\${{" in it }, "Los secretos y el contexto, por `env`, no dentro del script")
    }

    @Test
    fun theUploadFailsWithoutAnApk() {
        val with = workflow.step("actions/upload-artifact")?.get("with") as? Map<*, *>
        assertNotNull(with, "Falta el paso de actions/upload-artifact")
        assertEquals("error", with["if-no-files-found"], "Sin APK, el job tiene que fallar, no subir nada en verde")
        assertTrue(with["path"].toString().endsWith(".apk"), "Sube el APK, no la carpeta: ${with["path"]}")
    }

    @Test
    fun theStepsBuildASignedRelease() {
        val run = signed
        assertNull(run.failed, "Falló el paso `${run.failed}`:\n${run.log.takeLast(3000)}")
        val path = (workflow.step("actions/upload-artifact")?.get("with") as? Map<*, *>)?.get("path").toString()
        val apks = run.workspace.walkTopDown().filter { it.extension == "apk" && it.path.endsWith(path.substringAfterLast('/')) }.toList()
        assertEquals(1, apks.size, "El paso de subida busca `$path`, y hay: $apks")
        assertTrue("CN=Bitacora upload" in Apk(apks.single()).signature(), "El APK no está firmado con la clave de subida")
    }

    @Test
    fun theKeyStaysOutOfTheWorkspace() {
        val run = signed
        assertNull(run.failed, "Falló el paso `${run.failed}`")
        val keys = run.workspace.walkTopDown().filter { it.isFile && it.readBytes().contentEquals(Keystore.file.readBytes()) }.toList()
        assertEquals(emptyList(), keys.map { it.relativeTo(run.workspace) }, "La clave, en \$RUNNER_TEMP: el workspace se sube, se cachea y se lista")
        assertTrue(run.temp.walkTopDown().any { it.isFile && it.readBytes().contentEquals(Keystore.file.readBytes()) }, "No está en \$RUNNER_TEMP")
    }

    @Test
    fun aWrongPasswordStopsTheRelease() {
        val run = workflow.run(Keystore.secrets(password = "wrong"))
        assertNotNull(run.failed, "Con una contraseña mala, algún paso tiene que fallar")
        assertTrue(run.workspace.walkTopDown().none { it.extension == "apk" }, "Hay un APK, y no debería")
    }

    companion object {
        // Una sola ejecución buena para los dos tests que la miran: construir la release tarda.
        private val signed: Workflow.Run by lazy { Workflow().run(Keystore.secrets()) }
    }
}
