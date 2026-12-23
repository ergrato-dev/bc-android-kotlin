package dev.bitacora

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig2026
import com.google.crypto.tink.aead.PredefinedAeadParameters
import dagger.Lazy

// Semana 38: para los tests que crean el cliente y no piden nada al servidor.
val noTokens = Lazy<TokenStore> { error("Este test no debería pedir el token") }

// Robolectric no tiene Keystore: en su lugar, una clave de Tink en memoria.
fun testAead(): Aead = KeysetHandle.generateNew(PredefinedAeadParameters.AES256_GCM, AeadConfig2026.get())
    .getPrimitive(AeadConfig2026.get(), Aead::class.java)
