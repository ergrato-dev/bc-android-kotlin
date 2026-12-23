package dev.bitacora

import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

// Semana 38: el token, cifrado. Con una clave de Tink en memoria: Robolectric no tiene Keystore.
@RunWith(AndroidJUnit4::class)
class TokenTest {
    private val file = File(Files.createTempDirectory("token").toFile(), "token.bin")
    private val token = "tk_4f9a2c7e1b0d5a8e3c6f"

    @Test
    fun theTokenIsSavedEncrypted() {
        val tokens = TokenStore(file, testAead())
        tokens.save(token)
        assertFalse(token in file.readBytes().toString(Charsets.ISO_8859_1))
        assertEquals(token, tokens.read())
    }

    // 23 bytes de token, más 5 de Tink, 12 del nonce y 16 de la etiqueta.
    @Test
    fun theFileIsTheTokenPlus33Bytes() {
        TokenStore(file, testAead()).save(token)
        assertEquals(23 + 33L, file.length())
    }

    @Test
    fun withoutAFileThereIsNoToken() = assertNull(TokenStore(file, testAead()).read())

    // Restaurado en otro móvil, con otra clave: no hay token (y la app pide vincular otra vez), no un fallo.
    @Test
    fun anotherKeyCannotReadIt() {
        TokenStore(file, testAead()).save(token)
        assertNull(TokenStore(file, testAead()).read())
    }

    @Test
    fun aTouchedFileHasNoToken() {
        val aead = testAead()
        TokenStore(file, aead).save(token)
        file.writeBytes(file.readBytes().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() })
        assertNull(TokenStore(file, aead).read())
    }

    // Solo bitacora://pair, y solo un token que parece un token: lo que llega por un enlace lo escribe cualquiera.
    @Test
    fun onlyAPairingLinkGivesAToken() {
        fun link(uri: String) = pairingToken(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
        assertEquals(token, link("bitacora://pair?token=$token"))
        assertNull(link("bitacora://observation/A-2?token=$token"))
        assertNull(link("https://pair?token=$token"))
        assertNull(link("bitacora://pair?token=corto"))
        assertNull(link("bitacora://pair?token=${token}%22%3E%3Cscript%3E"))
        assertNull(link("bitacora://pair"))
    }
}
