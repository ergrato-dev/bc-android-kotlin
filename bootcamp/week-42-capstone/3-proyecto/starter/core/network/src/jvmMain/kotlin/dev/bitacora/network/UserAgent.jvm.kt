package dev.bitacora.network

internal actual fun platform(): String = "JVM ${Runtime.version().feature()}"
