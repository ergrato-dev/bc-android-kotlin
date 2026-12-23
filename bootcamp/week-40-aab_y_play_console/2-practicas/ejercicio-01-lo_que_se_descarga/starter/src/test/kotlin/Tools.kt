import java.io.File
import java.util.zip.ZipFile
import kotlin.io.path.createTempDirectory

// Ya está hecho: construye el AAB de sandbox/ una vez y ejecuta bundletool en otro proceso, con lo que devuelven tus
// funciones. aapt2, que bundletool necesita para el APK universal, sale de tu SDK: hace falta ANDROID_HOME.
object Tools {
    private val home: String by lazy { System.getenv("ANDROID_HOME") ?: error("Define ANDROID_HOME con la carpeta del SDK de Android") }

    val temp: File by lazy {
        createTempDirectory("bundle").toFile().also { dir -> Runtime.getRuntime().addShutdownHook(Thread { dir.deleteRecursively() }) }
    }

    val bundle: File by lazy {
        run(File("sandbox"), "./gradlew", ":app:bundleRelease", "--console=plain")
        File("sandbox/app/build/outputs/bundle/release/app-release.aab").also { check(it.isFile) { "No existe $it" } }
    }

    fun bundletool(args: List<String>): String {
        val java = File(System.getProperty("java.home"), "bin/java").path
        val aapt2 = if (args.first() == "build-apks") listOf("--aapt2=$home/build-tools/36.0.0/aapt2") else emptyList()
        return run(File("."), java, "-cp", System.getProperty("java.class.path"), "com.android.tools.build.bundletool.BundleToolMain", *(args + aapt2).toTypedArray())
    }

    /** Los nombres de los APK de dentro de un .apks: splits/base-master.apk, splits/base-arm64_v8a.apk... */
    fun apks(file: File): Set<String> {
        check(file.isFile) { "bundletool no ha escrito $file" }
        return ZipFile(file).use { zip -> zip.entries().asSequence().map { it.name }.filter { it.endsWith(".apk") }.toSet() }
    }

    private fun run(dir: File, vararg command: String): String {
        val process = ProcessBuilder(*command).directory(dir).redirectErrorStream(true).start()
        val out = process.inputStream.bufferedReader().readText()
        check(process.waitFor() == 0) { "Falló ${command.last()}:\n${out.takeLast(3000)}" }
        return out.trim()
    }
}
