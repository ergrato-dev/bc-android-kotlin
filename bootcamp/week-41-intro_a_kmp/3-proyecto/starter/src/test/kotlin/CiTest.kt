import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

// Semana 39: el CI de la Bitácora, leído como lo lee GitHub (un mapa de mapas y listas). No ejecuta nada: que los
// workflows funcionen se ve en la pestaña Actions de tu repositorio. Esto comprueba que piden lo que tienen que pedir.
class CiTest {
    @Suppress("UNCHECKED_CAST")
    private fun yaml(path: String): Map<String, Any?> {
        val file = File(path)
        assertTrue(file.isFile, "Falta $path")
        return Load(LoadSettings.builder().build()).loadFromString(file.readText()) as Map<String, Any?>
    }

    private val ci by lazy { yaml(".github/workflows/ci.yml") }
    private val release by lazy { yaml(".github/workflows/release.yml") }
    private val instrumented by lazy { yaml(".github/workflows/instrumented.yml") }

    private fun Map<String, Any?>.jobs(): List<Map<*, *>> = (this["jobs"] as Map<*, *>).values.map { it as Map<*, *> }
    private fun Map<*, *>.jobSteps(): List<Map<*, *>> = (this["steps"] as List<*>).map { it as Map<*, *> }
    private fun Map<String, Any?>.steps() = jobs().flatMap { it.jobSteps() }
    private fun Map<String, Any?>.runs() = steps().mapNotNull { it["run"] as? String }
    private fun Map<String, Any?>.uses(action: String) = steps().filter { (it["uses"] as? String)?.startsWith("$action@") == true }
    private fun Map<*, *>.with(name: String): Any? = (this["with"] as? Map<*, *>)?.get(name)
    private val all get() = listOf(ci, release, instrumented)

    @Test
    fun theCiRunsOnPullRequestsAndOnMain() {
        val on = ci["on"] as Map<*, *>
        assertTrue("pull_request" in on, "Falta pull_request")
        assertEquals(listOf("main"), (on["push"] as? Map<*, *>)?.get("branches"))
        assertTrue("github.ref" in ((ci["concurrency"] as? Map<*, *>)?.get("group")).toString(), "concurrency, por rama")
    }

    // Cada workflow da al token solo lectura, y cada acción va fijada a un commit (teoría 01).
    @Test
    fun theTokenReadsAndEveryActionIsPinned() {
        val pinned = Regex("""[\w.-]+/[\w./-]+@[0-9a-f]{40}""")
        for (workflow in all) {
            assertEquals(mapOf("contents" to "read"), workflow["permissions"], "permissions en ${workflow["name"]}")
            val loose = workflow.steps().mapNotNull { it["uses"] as? String }.filterNot { pinned.matches(it) }
            assertEquals(emptyList(), loose, "Sin fijar en ${workflow["name"]}")
        }
    }

    @Test
    fun everyJobHasATimeoutAndAPinnedRunner() {
        for (job in all.flatMap { it.jobs() }) {
            assertNotNull(job["timeout-minutes"] as? Int, "Sin timeout-minutes: $job")
            assertTrue(!job["runs-on"].toString().endsWith("-latest"), "runs-on: ${job["runs-on"]}")
        }
    }

    // El CI ejecuta lo mismo que ./gradlew build, también los tests de este directorio, y sube los informes si falla.
    @Test
    fun theCiBuildsEverythingAndKeepsTheReports() {
        val tasks = ci.runs().filter { "./gradlew" in it }.joinToString(" ")
        assertTrue(Regex("""\bbuild\b""").containsMatchIn(tasks), "Ningún job ejecuta build: $tasks")
        val upload = ci.uses("actions/upload-artifact")
        assertTrue(upload.isNotEmpty(), "Falta upload-artifact")
        assertTrue(upload.all { "!cancelled()" in it["if"].toString() || "failure()" in it["if"].toString() }, "Los informes, también si falla")
    }

    // Solo main escribe la caché de Gradle; los PR, la release y los instrumentados la leen (teoría 02).
    @Test
    fun onlyMainWritesTheCache() {
        val setups = all.flatMap { it.uses("gradle/actions/setup-gradle") }
        assertTrue(setups.size >= 3, "setup-gradle en cada job que ejecuta Gradle")
        for (workflow in all) for (job in workflow.jobs()) {
            val runsGradle = job.jobSteps().any { (it["run"] as? String)?.contains("./gradlew") == true }
            if (!runsGradle) continue
            val setup = job.jobSteps().find { (it["uses"] as? String)?.startsWith("gradle/actions/setup-gradle@") == true }
            assertNotNull(setup, "Un job de ${workflow["name"]} ejecuta Gradle sin setup-gradle")
            val readOnly = setup.with("cache-read-only").toString()
            if (workflow === ci) assertTrue("refs/heads/main" in readOnly, "En el CI, de solo lectura salvo en main: $readOnly")
            else assertEquals("true", readOnly, "${workflow["name"]}: de solo lectura")
        }
    }

    // La release: solo con una etiqueta v*, en el entorno release, con los secretos por env y la clave fuera del
    // workspace (teoría 04). Sube el APK, el AAB y el mapping de R8 (semana 37), y falla si falta alguno.
    @Test
    fun theReleaseIsSignedFromATag() {
        assertEquals(mapOf("tags" to listOf("v*")), (release["on"] as Map<*, *>)["push"])
        val job = release.jobs().single()
        assertEquals("release", (job["environment"] as? Map<*, *>)?.get("name") ?: job["environment"])
        assertEquals(emptyList(), release.runs().filter { "\${{" in it }, "Nada de expresiones dentro de run")
        assertTrue(release.runs().any { "RUNNER_TEMP" in it && "base64" in it }, "La clave, decodificada en \$RUNNER_TEMP")
        val gradle = release.runs().filter { "./gradlew" in it }.joinToString(" ")
        assertTrue("assembleFieldRelease" in gradle && "bundleFieldRelease" in gradle, gradle)
        val upload = release.uses("actions/upload-artifact")
        val paths = upload.joinToString(" ") { it.with("path").toString() }
        for (file in listOf(".apk", ".aab", "mapping.txt")) assertTrue(file in paths, "No se sube $file: $paths")
        assertTrue(upload.all { it.with("if-no-files-found") == "error" }, "if-no-files-found: error")
    }

    // Los instrumentados: cada semana y a mano, en el emulador gestionado de la semana 35, con KVM (teoría 05).
    @Test
    fun theDeviceTestsRunWeeklyWithKvm() {
        val on = instrumented["on"] as Map<*, *>
        assertTrue("schedule" in on && "workflow_dispatch" in on, "schedule y workflow_dispatch: $on")
        assertTrue(instrumented.runs().any { "kvm" in it && "udev" in it }, "Falta dar acceso a /dev/kvm")
        assertTrue(instrumented.runs().any { "pixel6Api36FieldDebugAndroidTest" in it })
        assertTrue(instrumented.uses("actions/upload-artifact").isNotEmpty(), "Los informes del dispositivo, como artefacto")
    }

    // Dependabot vigila el catálogo de versiones y las acciones, y agrupa las de Gradle en un solo PR (teoría 06).
    @Test
    fun dependabotWatchesGradleAndActions() {
        val updates = (yaml(".github/dependabot.yml")["updates"] as List<*>).map { it as Map<*, *> }
        assertEquals(setOf("gradle", "github-actions"), updates.map { it["package-ecosystem"] }.toSet())
        val gradle = updates.single { it["package-ecosystem"] == "gradle" }
        assertNotNull(gradle["groups"], "Sin groups, cada dependencia abre su PR y su build")
    }
}
