import java.io.File
import java.util.zip.ZipFile
import kotlin.io.path.createTempDirectory

// Ya está hecho: construye la release de sandbox/ con una clave de usar y tirar, y sin ella, y pregunta por los APK a las
// herramientas del SDK. Hace falta ANDROID_HOME, con build-tools 36.0.0.
object Release {
    private const val PASSWORD = "only-for-this-test"
    private val home: String by lazy { System.getenv("ANDROID_HOME") ?: error("Define ANDROID_HOME con la carpeta del SDK de Android") }
    private val temp: File by lazy {
        createTempDirectory("release").toFile().also { dir -> Runtime.getRuntime().addShutdownHook(Thread { dir.deleteRecursively() }) }
    }

    private val key: File by lazy {
        File(temp, "upload.jks").also {
            run(
                File(System.getProperty("java.home"), "bin/keytool").path, "-genkeypair", "-keystore", it.path, "-alias", "upload", "-keyalg", "RSA",
                "-keysize", "2048", "-validity", "10000", "-storepass", PASSWORD, "-keypass", PASSWORD, "-dname", "CN=Upload, O=Bootcamp, C=ES",
            )
        }
    }

    /** Como la construye el CI: con la clave de subida. */
    val signed: File by lazy {
        build("signed", "-PuploadStoreFile=${key.path}", "-PuploadStorePassword=$PASSWORD", "-PuploadKeyAlias=upload", "-PuploadKeyPassword=$PASSWORD")
    }

    /** Como sale en cualquier otra máquina. */
    val withoutKey: File by lazy { build("without-key") }

    val badging: String by lazy { run("$home/build-tools/36.0.0/aapt2", "dump", "badging", signed.path) }
    val manifest: String by lazy { run("$home/cmdline-tools/latest/bin/apkanalyzer", "manifest", "print", signed.path) }

    fun signer(apk: File): String = run("$home/build-tools/36.0.0/apksigner", "verify", "--print-certs", apk.path, canFail = true)

    /** Los archivos del APK en los que aparece [text], en UTF-8 (código y recursos) o en UTF-16 (recursos). */
    fun filesWith(text: String): List<String> = ZipFile(signed).use { zip ->
        zip.entries().asSequence().filter { entry ->
            val content = zip.getInputStream(entry).readBytes().toString(Charsets.ISO_8859_1)
            listOf(Charsets.UTF_8, Charsets.UTF_16LE).any { text.toByteArray(it).toString(Charsets.ISO_8859_1) in content }
        }.map { it.name }.toList()
    }

    private fun build(name: String, vararg properties: String): File {
        run("./gradlew", ":app:assembleRelease", "--console=plain", *properties, dir = File("sandbox"))
        val apk = File("sandbox/app/build/outputs/apk/release").listFiles().orEmpty().single { it.extension == "apk" }
        return apk.copyTo(File(temp, "$name.apk"))
    }

    private fun run(vararg command: String, dir: File = File("."), canFail: Boolean = false): String {
        val process = ProcessBuilder(*command).directory(dir).redirectErrorStream(true).start()
        val out = process.inputStream.bufferedReader().readText()
        check(process.waitFor() == 0 || canFail) { "Falló ${command.first()}:\n${out.takeLast(3000)}" }
        return out
    }
}
