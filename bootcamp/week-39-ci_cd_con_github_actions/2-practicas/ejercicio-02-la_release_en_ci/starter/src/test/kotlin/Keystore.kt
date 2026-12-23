import java.io.File
import kotlin.io.path.createTempDirectory

// Ya está hecho: una clave de subida de usar y tirar, creada con keytool (del JDK) fuera del proyecto, como la tuya.
object Keystore {
    const val PASSWORD = "not-in-the-repo"
    const val ALIAS = "upload"

    val file: File by lazy {
        val dir = createTempDirectory("keys").toFile()
        Runtime.getRuntime().addShutdownHook(Thread { dir.deleteRecursively() })
        val file = File(dir, "upload.jks")
        val keytool = File(System.getProperty("java.home"), "bin/keytool").path
        val process = ProcessBuilder(
            keytool, "-genkeypair", "-keystore", file.path, "-alias", ALIAS, "-keyalg", "RSA", "-keysize", "2048",
            "-validity", "10000", "-storepass", PASSWORD, "-keypass", PASSWORD, "-dname", "CN=Bitacora upload, O=Bootcamp, C=ES",
        ).redirectErrorStream(true).start()
        val out = process.inputStream.bufferedReader().readText()
        check(process.waitFor() == 0) { out }
        file
    }

    // Los secretos del repositorio, como los guardarías con `gh secret set`: el .jks va en base64 porque un secreto es texto.
    fun secrets(password: String = PASSWORD) = mapOf(
        "UPLOAD_KEYSTORE" to java.util.Base64.getEncoder().encodeToString(file.readBytes()),
        "UPLOAD_STORE_PASSWORD" to password,
        "UPLOAD_KEY_PASSWORD" to password,
    )
}
