// Semana 42: qué tiene que cumplir una release para salir. Funciones sin Gradle ni Android: la tarea CheckRelease reúne
// los datos de los archivos y pregunta aquí. Así cada regla se prueba en milisegundos (ReleaseRulesTest).

/** Lo que se sabe de una release después de construirla. [signer] es el titular del certificado, o null si no hay firma. */
data class ReleaseFacts(
    val version: String,
    val signer: String?,
    val apkBytes: Long,
    val maxApkBytes: Long,
    val hasMapping: Boolean,
    val hasAppProfile: Boolean,
    val changelog: String,
)

/** Todos los motivos por los que no puede salir, no solo el primero. Vacía si puede. */
fun releaseProblems(facts: ReleaseFacts): List<String> {
    // TODO (paso 2)
    return emptyList()
}

/** Las líneas con cambios («- …») de la entrada `## [version]`, hasta la entrada siguiente. */
fun changes(changelog: String, version: String): List<String> {
    // TODO (paso 2)
    return emptyList()
}
