import org.gradle.testkit.runner.TaskOutcome
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import java.io.File
import java.security.MessageDigest
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Semana 42: la puerta de la release. Lo que sale por aquí es lo que se publica: firmado, reducido, con su perfil, con
// su entrada en CHANGELOG.md y con la lista de seguridad respondida.
class CapstoneTest {
    companion object {
        private const val CHECK = ":app:checkFieldRelease"
        private const val APK = "app/build/outputs/apk/field/release/app-field-release.apk"
        private const val REPORT = "app/build/reports/release/fieldRelease.properties"

        private fun signed() = Keystore.properties().map { (name, value) -> "-P$name=$value" }.toTypedArray()

        // Un solo proyecto para los tests que miran la 1.0.0.
        private val project by lazy { Project() }
        private val build by lazy { project.run(CHECK, "-Pversion=1.0.0", *signed()) }
    }

    private fun sha256(file: File) = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }

    // La ficha describe los archivos que hay al lado, y no otros: quien los descargue puede comprobarlo con sha256sum.
    @Test
    fun theReportDescribesTheRelease() {
        assertEquals(TaskOutcome.SUCCESS, build.outcome(CHECK))
        val report = Properties().apply { project.file(REPORT).reader().use(::load) }
        assertEquals("1.0.0", report["version"])
        assertEquals("1000099", report["versionCode"])
        assertEquals(sha256(project.file(APK)), report["apk.sha256"])
        assertEquals(sha256(project.file("app/build/outputs/bundle/fieldRelease/app-field-release.aab")), report["aab.sha256"])
        assertEquals(sha256(project.file("app/build/outputs/mapping/fieldRelease/mapping.txt")), report["mapping.sha256"])
        val certificate = Regex("""certificate SHA-256 digest: (\w+)""").find(Apk(project.file(APK)).signature())?.groupValues?.get(1)
        assertEquals(certificate, report["signer.sha256"])
    }

    // La tarea declara lo que lee: sin cambios no se repite, y otra entrada en CHANGELOG.md la vuelve a ejecutar.
    @Test
    fun theCheckRunsOnlyWhenSomethingChanges() {
        build
        assertEquals(TaskOutcome.UP_TO_DATE, project.run(CHECK, "-Pversion=1.0.0", *signed()).outcome(CHECK))
        project.file("CHANGELOG.md").appendText("\n")
        assertEquals(TaskOutcome.SUCCESS, project.run(CHECK, "-Pversion=1.0.0", *signed()).outcome(CHECK))
    }

    // Sin clave y sin entrada para la 9.9.9: los dos problemas en el mismo intento, y ninguna ficha.
    @Test
    fun aBadReleaseDoesNotPass() {
        val bad = Project()
        bad.file("app/src/fieldRelease/generated/baselineProfiles/baseline-prof.txt").delete()
        val output = bad.fail(CHECK, "-Pversion=9.9.9").output
        for (problem in listOf("Sin firmar", "CHANGELOG.md", "Baseline Profile")) assertTrue(problem in output, output.takeLast(3000))
        assertFalse(bad.file(REPORT).exists())
    }

    // En cada PR no hay clave de subida: si la puerta colgara de check, el CI no pasaría nunca.
    @Test
    fun theGateIsNotPartOfBuild() {
        val plan = Project().run("build", "-m").output
        assertFalse("$CHECK SKIPPED" in plan, "checkFieldRelease no va en build")
    }

    // La etiqueta pasa por la puerta antes de dejar un artefacto, y la ficha viaja con el APK, el AAB y el mapping.
    @Test
    fun theReleaseWorkflowGoesThroughTheGate() {
        @Suppress("UNCHECKED_CAST")
        val release = Load(LoadSettings.builder().build()).loadFromString(File(".github/workflows/release.yml").readText()) as Map<String, Any?>
        val job = (release["jobs"] as Map<*, *>).values.single() as Map<*, *>
        val steps = (job["steps"] as List<*>).map { it as Map<*, *> }
        val gate = steps.indexOfFirst { "checkFieldRelease" in it["run"].toString() }
        val upload = steps.indexOfFirst { "upload-artifact" in it["uses"].toString() }
        assertTrue(gate in 0 until upload, "checkFieldRelease, antes de upload-artifact")
        assertTrue(REPORT in (steps[upload]["with"] as Map<*, *>)["path"].toString(), "Falta $REPORT en el artefacto")
    }

    // docs/seguridad.md: cada control, con una prueba. Los archivos que nombra entre `comillas invertidas` existen.
    @Test
    fun everySecurityControlHasEvidence() {
        val rows = File("docs/seguridad.md").readLines().filter { Regex("""^\| \d+ \|.*""").matches(it) }.map { row -> row.trim('|').split("|").map { it.trim() } }
        assertTrue(rows.size >= 12, "${rows.size} controles: no quites ninguno, añade los tuyos")
        assertEquals(emptyList(), rows.filter { it.size != 3 || it[2].isEmpty() }.map { it[0] }, "Controles sin evidencia")
        val files = rows.flatMap { Regex("""`([^`]+/[^`]+)`""").findAll(it[2]).map { match -> match.groupValues[1] } }
        assertTrue(files.isNotEmpty(), "Ninguna evidencia nombra un archivo")
        assertEquals(emptyList(), files.filterNot { File(it).exists() }, "Archivos que no existen")
    }
}
