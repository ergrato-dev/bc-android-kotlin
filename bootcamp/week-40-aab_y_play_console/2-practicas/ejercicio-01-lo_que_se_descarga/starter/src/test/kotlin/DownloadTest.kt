import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// No lo toques: cambia src/main/kotlin/Bundletool.kt y sandbox/app/build.gradle.kts.
class DownloadTest {
    private val pixel = Phone(abis = listOf("arm64-v8a"), locales = listOf("es-ES"), density = 420, sdk = 36)
    private val old = Phone(abis = listOf("armeabi-v7a", "armeabi"), locales = listOf("en-US"), density = 240, sdk = 26)

    private fun spec(phone: Phone) = File.createTempFile("phone", ".json", Tools.temp).apply { writeText(phone.toDeviceSpec()) }

    private fun apksFor(phone: Phone): File {
        val output = File.createTempFile("phone", ".apks", Tools.temp)
        Tools.bundletool(buildApks(Tools.bundle, output, spec(phone)))
        return output
    }

    @Test
    fun theSpecDescribesThePhone() {
        val json = pixel.toDeviceSpec().filterNot { it.isWhitespace() }
        for (part in listOf("\"supportedAbis\":[\"arm64-v8a\"]", "\"supportedLocales\":[\"es-ES\"]", "\"screenDensity\":420", "\"sdkVersion\":36")) {
            assertTrue(part in json, "Falta $part en $json")
        }
    }

    // Lo que guarda Google Play: un APK base y uno por cada ABI y densidad.
    @Test
    fun playHoldsOneApkPerAbiAndDensity() {
        val output = File.createTempFile("all", ".apks", Tools.temp)
        Tools.bundletool(buildApks(Tools.bundle, output))
        val names = Tools.apks(output)
        assertEquals(4, names.count { Regex("splits/base-(arm64_v8a|armeabi_v7a|x86|x86_64)\\.apk").matches(it) }, "$names")
        assertTrue(names.count { "dpi" in it } >= 5, "$names")
    }

    @Test
    fun eachPhoneGetsItsAbiAndItsDensity() {
        assertEquals(setOf("splits/base-master.apk", "splits/base-arm64_v8a.apk", "splits/base-xxhdpi.apk"), Tools.apks(apksFor(pixel)))
        assertEquals(setOf("splits/base-master.apk", "splits/base-armeabi_v7a.apk", "splits/base-hdpi.apk"), Tools.apks(apksFor(old)))
    }

    // El selector de idioma de MainActivity necesita los dos: van en el APK base, no en uno por idioma.
    @Test
    fun everyPhoneHasEveryLanguage() {
        val output = File.createTempFile("all", ".apks", Tools.temp)
        Tools.bundletool(buildApks(Tools.bundle, output))
        assertEquals(emptyList(), Tools.apks(output).filter { it in setOf("splits/base-es.apk", "splits/base-en.apk") }, "El inglés no llega a un móvil en español")
    }

    @Test
    fun theUniversalApkHasEverything() {
        val output = File(Tools.temp, "universal.apks").apply { writeText("de otra vez") }
        Tools.bundletool(buildUniversalApk(Tools.bundle, output))
        assertEquals(setOf("universal.apk"), Tools.apks(output))
    }

    // get-size escribe un CSV: MIN,MAX y los bytes.
    @Test
    fun thePhoneDownloadsLessThanTheUniversalApk() {
        val universal = File.createTempFile("universal", ".apks", Tools.temp)
        Tools.bundletool(buildUniversalApk(Tools.bundle, universal))
        val size = Tools.bundletool(downloadSize(apksFor(pixel), spec(pixel)))
        val bytes = Regex("""^(\d+),(\d+)$""", RegexOption.MULTILINE).find(size)?.groupValues?.get(2)?.toLong() ?: error("No es la salida de get-size: $size")
        println("Universal: ${universal.length()} bytes. El móvil descarga $bytes bytes.")
        assertTrue(bytes < universal.length() / 2, "Descarga $bytes de ${universal.length()}")
    }
}
