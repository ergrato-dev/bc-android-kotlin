import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// ⛔ No lo leas ni lo ejecutes hasta el paso 3: aquí están las respuestas. Primero, tu auditoría.
class AuditTest {
    private fun names(element: String): List<String> =
        Regex("""<$element[^>]*android:name="([^"]+)"[^>]*>""").findAll(Release.manifest).map { it.groupValues[1] }.toList()

    // Con la clave, firma la clave de subida. Sin ella, sale sin firmar: nunca con la de debug.
    @Test
    fun theUploadKeySignsAndNoOtherDoes() {
        assertTrue("CN=Upload" in Release.signer(Release.signed), Release.signer(Release.signed))
        assertFalse("CN=Android Debug" in Release.signer(Release.withoutKey), "Sin clave, la firma la de debug")
    }

    // La 1.1.0 está en los móviles con el código 1. La 1.2.0, con la regla de la semana 40, es la 1020099.
    @Test
    fun theVersionCodeGrowsWithTheVersion() {
        assertTrue("versionCode='1020099' versionName='1.2.0'" in Release.badging, Release.badging.lines().first())
    }

    @Test
    fun nothingTravelsInTheClear() {
        assertFalse("""android:usesCleartextTraffic="true"""" in Release.manifest)
    }

    @Test
    fun theTokenIsNotInTheApk() {
        assertEquals(emptyList(), Release.filesWith("btk_live_7f3c9e51d2a84b06"))
    }

    // El receptor sigue ahí, y MainActivity lo usa: lo que sobra es que lo llame cualquiera.
    @Test
    fun onlyTheAppCanWipeThePhone() {
        val receiver = Regex("""<receiver[^>]*WipeReceiver[^>]*>""").find(Release.manifest)?.value ?: error("Falta WipeReceiver")
        assertFalse("""android:exported="true"""" in receiver, receiver)
        assertTrue("dev.bitacora.MainActivity" in names("activity"))
    }

    // INTERNET y CAMERA se usan. AndroidX añade el suyo, de firma.
    @Test
    fun itAsksOnlyForWhatItUses() {
        val asked = names("uses-permission").filter { it.startsWith("android.permission.") }.toSet()
        assertEquals(setOf("android.permission.INTERNET", "android.permission.CAMERA"), asked)
    }

    // Lo que no usa nadie no sale, y el APK pesa lo que tiene que pesar.
    @Test
    fun r8DoesItsJob() {
        assertEquals(emptyList(), Release.filesWith("http://10.0.2.2:8080/"), "DebugPanel está en la release")
        assertTrue(Release.signed.length() < 400_000, "${Release.signed.length()} bytes")
        assertFalse(Regex("""^\s*-dontshrink|^\s*-dontobfuscate""", RegexOption.MULTILINE).containsMatchIn(File("sandbox/app/proguard-rules.pro").takeIf { it.isFile }?.readText().orEmpty()))
    }
}
