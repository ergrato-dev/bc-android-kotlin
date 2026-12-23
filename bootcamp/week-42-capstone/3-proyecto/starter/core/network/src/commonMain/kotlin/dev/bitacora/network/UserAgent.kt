package dev.bitacora.network

// Semana 41: quién pregunta, para los registros del servidor: Bitacora (Android 36), Bitacora (JVM 21)... Solo la
// plataforma y su versión: nada que identifique el móvil.
internal const val APP = "Bitacora"

internal expect fun platform(): String

internal fun userAgent(): String = "$APP (${platform()})"
