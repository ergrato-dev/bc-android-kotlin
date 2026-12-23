package dev.bitacora.backup

/** Lo que decides en el incidente. HotfixTest lo comprueba. */
data class Hotfix(
    /** La primera línea de nuestro código en la traza, después de retrace: `paquete.Clase.función:línea`. */
    val crashedAt: String,
    /** La versión que lo arregla, y su versionCode con la regla de la semana 40 (1.4.2 es 1040299). */
    val version: String,
    val versionCode: Int,
)

// TODO (pasos 2 y 6)
val hotfix = Hotfix(crashedAt = "", version = "", versionCode = 0)
