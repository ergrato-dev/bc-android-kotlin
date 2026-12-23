import java.io.File

// Lo que le dices a bundletool. Cada función devuelve los argumentos, uno por elemento de la lista, como los separaría la
// terminal: listOf("dump", "manifest", "--bundle=app.aab"). Los tests los ejecutan de verdad.

/** Un móvil, como lo ve Google Play al decidir qué APK le manda. */
data class Phone(val abis: List<String>, val locales: List<String>, val density: Int, val sdk: Int)

/**
 * El archivo device-spec de bundletool: un JSON con `supportedAbis`, `supportedLocales`, `screenDensity` y
 * `sdkVersion`.
 */
fun Phone.toDeviceSpec(): String {
    // TODO (paso 2)
    return "{}"
}

/** `build-apks`: los APK que recibe [spec] (o, sin él, todos los posibles) a partir de [bundle], en el archivo [output]. */
fun buildApks(bundle: File, output: File, spec: File? = null): List<String> {
    // TODO (paso 2). Si output ya existe, tiene que sustituirlo.
    return listOf("help")
}

/** `build-apks` en modo universal: un solo APK con todo, el que instalarías a mano en cualquier móvil. */
fun buildUniversalApk(bundle: File, output: File): List<String> {
    // TODO (paso 2)
    return listOf("help")
}

/** `get-size total`: lo que se descarga (comprimido) el móvil [spec] del archivo [apks]. */
fun downloadSize(apks: File, spec: File): List<String> {
    // TODO (paso 2)
    return listOf("help")
}
