import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import java.io.File
import kotlin.io.path.createTempDirectory

// Ya está hecho: lee un workflow como GitHub (un mapa de mapas y listas) y ejecuta sus pasos `run` en tu máquina, sobre
// una copia de `sandbox/` que hace de checkout. Los pasos `uses` no se ejecutan: el checkout es la copia, y Java y
// Gradle son los tuyos. Cada `run` va con `bash -eo pipefail`, como en el runner, y con las variables que pondría
// GitHub (GITHUB_WORKSPACE, RUNNER_TEMP, GITHUB_REF_NAME, CI) más las `env` del workflow, del job y del paso.
// Solo sabe evaluar `${{ secrets.X }}`, `${{ github.workspace }}`, `${{ github.ref_name }}` y `${{ runner.temp }}`.
class Workflow(private val path: String = "sandbox/.github/workflows/release.yml") {
    @Suppress("UNCHECKED_CAST")
    val yaml = Load(LoadSettings.builder().build()).loadFromString(File(path).readText()) as Map<String, Any?>

    val job: Map<*, *> = (yaml["jobs"] as Map<*, *>).values.single() as Map<*, *>
    val steps: List<Map<*, *>> = (job["steps"] as List<*>).map { it as Map<*, *> }

    fun step(action: String): Map<*, *>? = steps.find { (it["uses"] as? String)?.startsWith("$action@") == true }

    /** Lo que deja una ejecución: la carpeta del checkout, la temporal del runner y la salida de cada paso. */
    class Run(val workspace: File, val temp: File, val log: String, val failed: String?)

    fun run(secrets: Map<String, String>, tag: String = "v1.0.0"): Run {
        val workspace = createTempDirectory("workspace").toFile()
        val temp = createTempDirectory("runner-temp").toFile()
        Runtime.getRuntime().addShutdownHook(Thread { workspace.deleteRecursively(); temp.deleteRecursively() })
        val skip = setOf("build", ".gradle", ".kotlin", ".idea", "local.properties")
        File("sandbox").walkTopDown().onEnter { it.name !in skip }.filter { it.isFile && it.name !in skip }.forEach {
            it.copyTo(File(workspace, it.relativeTo(File("sandbox")).path)).setExecutable(it.canExecute())
        }
        val context = mapOf("github.workspace" to workspace.path, "github.ref_name" to tag, "runner.temp" to temp.path) +
            secrets.mapKeys { "secrets.${it.key}" }
        fun eval(text: String) = Regex("""\$\{\{\s*(.+?)\s*}}""").replace(text) {
            val name = it.groupValues[1]
            context[name] ?: error("Este test no sabe evaluar `${it.value}`. Secretos: ${secrets.keys}")
        }
        fun env(owner: Map<*, *>) = (owner["env"] as? Map<*, *>).orEmpty().map { (k, v) -> k.toString() to eval(v.toString()) }.toMap()
        val base = mapOf("GITHUB_WORKSPACE" to workspace.path, "RUNNER_TEMP" to temp.path, "GITHUB_REF_NAME" to tag, "CI" to "true") +
            env(yaml) + env(job)
        val log = StringBuilder()
        for (step in steps) {
            val script = step["run"] as? String ?: continue
            val process = ProcessBuilder("bash", "--noprofile", "--norc", "-eo", "pipefail", "-c", eval(script))
                .directory(workspace).redirectErrorStream(true)
            process.environment().putAll(base + env(step))
            val started = process.start()
            log.append("$ ${step["name"] ?: script.lines().first()}\n").append(started.inputStream.bufferedReader().readText())
            if (started.waitFor() != 0) return Run(workspace, temp, log.toString(), step["name"]?.toString() ?: script)
        }
        return Run(workspace, temp, log.toString(), null)
    }
}
