package dev.bitacora

import android.content.Intent
import com.google.crypto.tink.Aead
import com.google.crypto.tink.integration.android.AndroidKeystore
import java.io.File
import java.security.GeneralSecurityException

// Semana 38: el token con que el servidor de campo reconoce este móvil. Se guarda cifrado con AEAD, y el contexto dice
// para qué es. Si no se puede abrir (el archivo tocado, o restaurado en otro móvil, sin la clave), no hay token.
class TokenStore(private val file: File, private val aead: Aead) {
    fun save(token: String) = file.writeBytes(aead.encrypt(token.encodeToByteArray(), CONTEXT))

    fun read(): String? = if (!file.isFile) null else try {
        aead.decrypt(file.readBytes(), CONTEXT).decodeToString()
    } catch (_: GeneralSecurityException) {
        null
    }
}

private val CONTEXT = "bitacora-token".encodeToByteArray()

// Lo que llega por un enlace lo puede escribir cualquiera: solo letras, cifras, - y _, con un largo razonable.
private val TOKEN = Regex("[A-Za-z0-9_-]{20,200}")

// El token de un enlace bitacora://pair?token=…, si lo es.
fun pairingToken(intent: Intent): String? =
    intent.data?.takeIf { it.scheme == "bitacora" && it.host == "pair" }?.getQueryParameter("token")?.takeIf { TOKEN.matches(it) }

// Una clave AES-256-GCM del Keystore: se crea la primera vez y no sale de él (ni a las copias de seguridad). Bloquea:
// fuera del hilo principal.
fun keystoreAead(alias: String): Aead {
    if (!AndroidKeystore.hasKey(alias)) AndroidKeystore.generateNewAes256GcmKey(alias)
    return AndroidKeystore.getAead(alias)
}
