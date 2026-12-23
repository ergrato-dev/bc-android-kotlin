package dev.bitacora.export

/**
 * [text] sin acentos ni diéresis: `Peñón` es `Penon`. Las demás letras se quedan como están.
 *
 * La biblioteca estándar de Kotlin no sabe descomponer una letra acentuada; cada plataforma, sí.
 */
// TODO: expect, con un actual para la JVM y Android (java.text.Normalizer) y otro para iOS (Foundation).
fun withoutAccents(text: String): String = text
