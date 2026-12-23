// Semana 40: el versionCode sale del nombre de la versión, así que no hay dos números que mantener a la vez.
// 1.4.2 es 1_04_02_99 y 1.4.2-rc.3 es 1_04_02_03: una candidata va siempre antes que la definitiva, y la definitiva
// antes que cualquier candidata de la siguiente. Google Play no admite más de 2 100 000 000.
private val VERSION = Regex("""(0|[1-9]\d*)\.(0|[1-9]\d?)\.(0|[1-9]\d?)(?:-rc\.([1-9]\d?))?""")

fun versionCode(name: String): Int {
    val match = requireNotNull(VERSION.matchEntire(name)) { "Versión no válida: $name. Usa MAYOR.MENOR.PARCHE o MAYOR.MENOR.PARCHE-rc.N, con números de hasta 99" }
    val (major, minor, patch, candidate) = match.destructured
    val build = if (candidate.isEmpty()) 99 else candidate.toInt()
    require(build < 99 || candidate.isEmpty()) { "Versión no válida: $name. La candidata 99 es la definitiva" }
    val code = (major.toLongOrNull() ?: Long.MAX_VALUE / 1_000_000) * 1_000_000 + minor.toInt() * 10_000 + patch.toInt() * 100 + build
    require(code in 1..2_100_000_000) { "Versión no válida: $name. Google Play no admite un versionCode mayor que 2100000000" }
    return code.toInt()
}
