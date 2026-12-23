package dev.bitacora.levels

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

// Lee .github/workflows/ci.yml como lo lee GitHub: un mapa de mapas y listas. No lo toques: cambia el workflow.
// Lo que no se puede comprobar leyendo el archivo (que se ejecute, cuánto tarda, qué guarda la caché) lo miras en la
// pestaña Actions de tu repositorio.
class WorkflowTest {
    @Suppress("UNCHECKED_CAST")
    private val workflow = Load(LoadSettings.builder().build())
        .loadFromString(File(".github/workflows/ci.yml").readText()) as Map<String, Any?>

    private val job: Map<*, *> = (workflow["jobs"] as Map<*, *>).values.single() as Map<*, *>
    private val steps: List<Map<*, *>> = (job["steps"] as List<*>).map { it as Map<*, *> }

    private fun step(action: String): Map<*, *> =
        assertNotNull(steps.find { (it["uses"] as? String)?.startsWith("$action@") == true }, "Falta un paso con $action")

    private fun Map<*, *>.with(name: String): Any? = (this["with"] as? Map<*, *>)?.get(name)

    @Test
    fun theBuildUsesTheWrapper() {
        val runs = steps.mapNotNull { it["run"] as? String }
        assertTrue(runs.any { "./gradlew build" in it }, "Ningún paso ejecuta ./gradlew build: $runs")
    }

    @Test
    fun itRunsOnPullRequestsAndOnMain() {
        val on = workflow["on"] as? Map<*, *>
        assertNotNull(on, "`on` tiene que ser un mapa de eventos, no `on: push`")
        assertTrue("pull_request" in on, "Falta pull_request")
        assertEquals(listOf("main"), (on["push"] as? Map<*, *>)?.get("branches"), "push, solo a main")
    }

    @Test
    fun theTokenCanOnlyRead() {
        assertEquals(mapOf("contents" to "read"), workflow["permissions"])
    }

    @Test
    fun actionsArePinnedToACommit() {
        val pinned = Regex("""[\w.-]+/[\w./-]+@[0-9a-f]{40}""")
        val uses = steps.mapNotNull { it["uses"] as? String }
        assertTrue(uses.isNotEmpty())
        assertEquals(emptyList(), uses.filterNot { pinned.matches(it) }, "Sin fijar a un commit (40 caracteres hex)")
    }

    @Test
    fun theRunnerIsPinned() {
        val runner = job["runs-on"] as String
        assertTrue(!runner.endsWith("-latest"), "`$runner` cambia de imagen sin avisar: pon la versión")
    }

    @Test
    fun javaIsTheOneOfTheToolchain() {
        assertEquals("21", step("actions/setup-java").with("java-version").toString())
    }

    @Test
    fun gradleIsSetUpAndOnlyMainWritesTheCache() {
        val readOnly = step("gradle/actions/setup-gradle").with("cache-read-only")
        assertTrue(readOnly is String && "refs/heads/main" in readOnly, "cache-read-only, salvo en main: $readOnly")
        val gradle = steps.indexOfFirst { (it["uses"] as? String)?.startsWith("gradle/actions/setup-gradle@") == true }
        val build = steps.indexOfFirst { (it["run"] as? String)?.contains("./gradlew") == true }
        assertTrue(gradle < build, "setup-gradle va antes del primer ./gradlew")
    }

    @Test
    fun aNewPushCancelsTheOldRun() {
        val concurrency = workflow["concurrency"] as? Map<*, *>
        assertNotNull(concurrency, "Falta concurrency")
        assertTrue("github.ref" in concurrency["group"].toString(), "El grupo, por rama: ${concurrency["group"]}")
        assertNotNull(concurrency["cancel-in-progress"])
    }

    @Test
    fun theReportsAreUploadedWhenTheBuildFails() {
        val upload = step("actions/upload-artifact")
        val condition = upload["if"].toString()
        assertTrue("!cancelled()" in condition || "always()" in condition, "Sin `if`, solo se sube si todo va bien")
        assertTrue("build/reports" in upload.with("path").toString())
    }

    @Test
    fun theJobHasATimeout() {
        val minutes = job["timeout-minutes"] as? Int
        assertNotNull(minutes, "Sin timeout-minutes, un build colgado gasta 6 h")
        assertTrue(minutes <= 30)
    }
}
