import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import java.io.File
import java.util.zip.ZipFile
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Semana 40: la Bitácora, lista para Google Play. Nada de esto habla con Google: lee lo que se subiría y pregunta a
// bundletool qué se descargaría cada móvil.
class PlayTest {
    private val play = File("app/src/main/play")
    private val languages = setOf("es-ES", "en-US")

    private fun text(path: String): String {
        val file = File(play, path)
        assertTrue(file.isFile, "Falta $file")
        return file.readText().trim()
    }

    @Suppress("UNCHECKED_CAST")
    private fun yaml(path: String): Map<String, Any?> {
        assertTrue(File(path).isFile, "Falta $path")
        return Load(LoadSettings.builder().build()).loadFromString(File(path).readText()) as Map<String, Any?>
    }

    // Los límites de Google Play: 30, 80 y 4000 caracteres, y 500 para las notas de la versión.
    @Test
    fun theListingFitsInEveryLanguage() {
        assertTrue(text("default-language.txt") in languages)
        for (language in languages) {
            val limits = mapOf(
                "listings/$language/title.txt" to 30, "listings/$language/short-description.txt" to 80,
                "listings/$language/full-description.txt" to 4000, "release-notes/$language/default.txt" to 500,
            )
            for ((path, limit) in limits) assertTrue(text(path).length in 1..limit, "$path: ${text(path).length} de $limit")
        }
    }

    @Test
    fun theIconIsTheSizePlayAsksFor() {
        val icon = File(play, "listings/${text("default-language.txt")}/graphics/icon").listFiles().orEmpty().singleOrNull()
        assertTrue(icon != null && icon.length() <= 1024 * 1024, "Un icono, de hasta 1024 KB: $icon")
        val image = ImageIO.read(icon)
        assertEquals(512 to 512, image.width to image.height)
    }

    // Todo permiso de datos que llega a la release, también los que mete un SDK, está declarado en data-safety.yml.
    @Test
    fun theDataSafetyFormCoversThePermissions() {
        val form = yaml("app/data-safety.yml")
        val declared = (form["collected"] as List<*>).flatMap { (it as Map<*, *>)["permissions"] as List<*> }.toSet()
        val personal = Regex("LOCATION|CAMERA|RECORD_AUDIO|CONTACTS|CALENDAR|READ_MEDIA|SMS|CALL_LOG|PHONE|BODY_SENSORS|ACTIVITY_RECOGNITION|AD_ID")
        val manifest = bundletool("dump", "manifest", "--bundle=${bundle.path}")
        val asked = Regex("""<uses-permission[^>]*android:name="([^"]+)"""").findAll(manifest).map { it.groupValues[1] }.filter { personal.containsMatchIn(it) }.toSet()
        assertEquals(emptySet(), asked - declared, "Permisos sin declarar en app/data-safety.yml")
        assertEquals(emptySet(), declared - asked, "Declarados, y la app ya no los pide")
        assertEquals(true, form["encrypted-in-transit"])
    }

    @Test
    fun theVersionCodeComesFromTheVersion() {
        val manifest = bundletool("dump", "manifest", "--bundle=${bundle.path}")
        assertTrue("android:versionName=\"$VERSION\"" in manifest, manifest.take(600))
        assertTrue("android:versionCode=\"1040203\"" in manifest, manifest.take(600))
    }

    // Lo que descarga un Pixel en español: solo su ABI, y dentro del presupuesto. Hoy son 2,08 MB (semana 37: R8); si un
    // cambio lo pasa de 2,5 MB, este test pregunta por qué.
    @Test
    fun aPhoneDownloadsItsPartWithinBudget() {
        val spec = File(temp, "pixel.json").apply { writeText("""{"supportedAbis": ["arm64-v8a"], "supportedLocales": ["es-ES"], "screenDensity": 420, "sdkVersion": 36}""") }
        val apks = File(temp, "pixel.apks")
        bundletool("build-apks", "--bundle=${bundle.path}", "--output=${apks.path}", "--device-spec=${spec.path}", "--overwrite", "--aapt2=$aapt2")
        val names = ZipFile(apks).use { zip -> zip.entries().asSequence().map { it.name }.filter { it.endsWith(".apk") }.toSet() }
        assertTrue("splits/base-arm64_v8a.apk" in names && names.none { "x86" in it }, "$names")
        val size = bundletool("get-size", "total", "--apks=${apks.path}", "--device-spec=${spec.path}").lines().last { it.isNotBlank() }.substringAfter(',').toLong()
        assertTrue(size < 2_500_000, "El Pixel descarga $size bytes en $names")
    }

    // Solo se publica la release de field, a la pista interna y como borrador. Lo demás es una decisión de una persona.
    @Test
    fun onlyTheFieldReleaseIsPublishedAsADraft() {
        val tasks = Project().run(":app:tasks", "--all").output
        assertTrue("publishFieldReleaseBundle" in tasks, "Falta Gradle Play Publisher en fieldRelease")
        assertFalse("publishFieldBenchmarkReleaseBundle" in tasks || "publishFieldNonMinifiedReleaseBundle" in tasks, "Los benchmarks no se publican")
        val script = File("app/build.gradle.kts").readLines().filterNot { it.trim().startsWith("//") }.joinToString("\n")
        assertTrue(Regex("""track(\.set\(| = )"internal"""").containsMatchIn(script), "track: internal")
        assertTrue("ReleaseStatus.DRAFT" in script, "releaseStatus: DRAFT")
        assertFalse("serviceAccountCredentials" in script, "La credencial, por ANDROID_PUBLISHER_CREDENTIALS")
    }

    // La etiqueta es la versión, y el AAB que se publica es el del artefacto. Sin cuenta de Play, el paso se salta.
    @Test
    fun theReleaseWorkflowPublishesWhatItBuilt() {
        val job = (yaml(".github/workflows/release.yml")["jobs"] as Map<*, *>).values.single() as Map<*, *>
        val steps = (job["steps"] as List<*>).map { it as Map<*, *> }
        val build = steps.first { "bundleFieldRelease" in it["run"].toString() }
        assertTrue("-Pversion=" in build["run"].toString() && "GITHUB_REF_NAME" in build["run"].toString(), "La versión, de la etiqueta")
        val publish = steps.single { "publishFieldRelease" in it["run"].toString() }
        assertTrue("--artifact-dir" in publish["run"].toString(), "Publica el AAB ya construido")
        assertTrue("vars.PLAY_PUBLISH" in publish["if"].toString(), "if: vars.PLAY_PUBLISH")
        assertTrue("secrets.ANDROID_PUBLISHER_CREDENTIALS" in (publish["env"] as? Map<*, *>)?.get("ANDROID_PUBLISHER_CREDENTIALS").toString(), "La credencial, por env")
        assertTrue(steps.indexOf(publish) > steps.indexOfFirst { "upload-artifact" in it["uses"].toString() }, "Primero el artefacto, después publicar")
    }

    companion object {
        private const val VERSION = "1.4.2-rc.3"

        private val temp: File by lazy {
            createTempDirectory("play").toFile().also { dir -> Runtime.getRuntime().addShutdownHook(Thread { dir.deleteRecursively() }) }
        }

        // Un solo build para los tests que miran el AAB.
        private val bundle: File by lazy {
            val project = Project()
            project.run(":app:bundleFieldRelease", "-Pversion=$VERSION")
            project.file("app/build/outputs/bundle/fieldRelease/app-field-release.aab")
        }

        private val aapt2: File by lazy { File(System.getenv("ANDROID_HOME") ?: error("Define ANDROID_HOME con la carpeta del SDK de Android"), "build-tools/36.0.0/aapt2") }

        private fun bundletool(vararg args: String): String {
            val java = File(System.getProperty("java.home"), "bin/java").path
            val process = ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), "com.android.tools.build.bundletool.BundleToolMain", *args)
                .redirectErrorStream(true).start()
            val out = process.inputStream.bufferedReader().readText()
            check(process.waitFor() == 0) { out }
            return out
        }
    }
}
