package dev.bitacora.release

/** El mayor versionCode que admite Google Play. */
const val MAX_VERSION_CODE = 2_100_000_000

/**
 * El versionCode de una versión `MAYOR.MENOR.PARCHE` o `MAYOR.MENOR.PARCHE-rc.N`:
 *
 * - `1.4.2` es `1_04_02_99`, y `1.4.2-rc.3` es `1_04_02_03`;
 * - menor y parche, de 0 a 99; N, de 1 a 98; sin ceros a la izquierda;
 * - lo que no cumpla eso, o pase de [MAX_VERSION_CODE], es un `IllegalArgumentException` con el nombre en el mensaje.
 */
fun versionCode(name: String): Int {
    // TODO (paso 2): esto da el mismo número a 1.4.2 y a 1.4.2-rc.3, y a 1.12.0 y 2.2.0.
    val (major, minor, patch) = name.substringBefore("-").split(".").map { it.toInt() }
    return major * 100 + minor * 10 + patch
}
