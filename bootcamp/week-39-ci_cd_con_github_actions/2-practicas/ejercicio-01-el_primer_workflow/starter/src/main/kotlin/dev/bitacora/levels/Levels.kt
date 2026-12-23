package dev.bitacora.levels

/** Los niveles de plaga de la Bitácora, de 0 (nada) a 3 (grave). */
enum class Level { NONE, LOW, MEDIUM, HIGH }

/** El nivel que escribe una persona en el campo: un número de 0 a 3, o `null` si no lo es. */
fun parseLevel(text: String): Level? = text.trim().toIntOrNull()?.let { Level.entries.getOrNull(it) }
