package dev.bitacora.export

/** Dónde se guardan los informes. Cada plataforma tiene su sitio; en los tests, la memoria. */
interface ReportStore {
    fun names(): Set<String>

    fun save(name: String, text: String)
}

/**
 * El nombre de archivo de un informe: sin acentos, en minúsculas y con un guion en lugar de cada grupo de caracteres
 * que no sean letras de la a a la z ni cifras. Sin guiones al principio ni al final: `Café (lote 3)` es `cafe-lote-3`.
 * Si no queda nada, `informe`.
 */
fun fileName(title: String): String = TODO("El nombre de «$title»")

/** Guarda informes sin pisar los que ya están: el segundo `cafe.json` es `cafe-2.json`, y el tercero, `cafe-3.json`. */
class Exporter(private val store: ReportStore) {
    /** Guarda [text] y devuelve el nombre que le ha puesto. */
    fun export(title: String, text: String): String = TODO("Guardar «$title»")
}
