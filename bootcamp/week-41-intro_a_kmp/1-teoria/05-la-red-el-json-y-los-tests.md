# La red, el JSON y los tests en común

> `Network.kt` tiene un cliente HTTP, JSON, corrutinas, tiempos de espera y traducción de errores. Para hacerlo multiplataforma cambia **un import**. No es suerte: en las semanas 30 y 31 se eligieron bibliotecas que ya lo eran. Esta teoría repasa cuáles sirven, y enseña a ejecutar los mismos tests en cada plataforma.

## 🎯 Objetivos

- Saber qué bibliotecas del bootcamp funcionan en común
- Mover `:core:network` sin cambiar su API
- Escribir tests en `commonTest` y leer dónde se han ejecutado

![Los tests de commonTest se ejecutan en jvmTest y en testAndroidHostTest; para iOS solo se compilan](../0-assets/05-tests.svg)

## 1. Qué sirve de lo que ya usas

| Biblioteca | En común | Qué queda en cada plataforma |
| --- | --- | --- |
| kotlinx-coroutines | Sí | `Dispatchers.Main` necesita la de cada una |
| kotlinx-serialization | Sí: genera código, no usa reflexión | — |
| Ktor client | Sí | El motor: OkHttp, Darwin, CIO |
| Room 3 | Sí | Crear el *builder* y el *driver* de SQLite |
| DataStore (`-core`) | Sí | La ruta del archivo |
| ViewModel de AndroidX | Sí | — |
| Hilt, WorkManager, Retrofit | No | Se quedan en la app. En común se inyecta por constructor |

Ese «no» de Hilt importa menos de lo que parece: `:core:network` no sabe que Hilt existe. Recibe lo que necesita por parámetro, y `AppModule` lo conecta en la app (semana 29).

## 2. Un import

```diff
-import java.io.IOException
+import kotlinx.io.IOException
```

`kotlinx-io` ya llega con Ktor. En la JVM y en Android es un alias de `java.io.IOException`, así que `toNetworkError()` sigue reconociendo lo que lanza OkHttp. En iOS es una clase de Kotlin.

Lo específico es una línea nueva: decir quién pregunta.

```kotlin
install(UserAgent) { agent = userAgent() }      // Bitacora (Android 36)
```

Sirve para leer los registros del servidor. Di la plataforma y su versión, y nada más: un modelo de móvil o un identificador ya sería un dato que declarar en *Seguridad de los datos* (semana 40).

🔬 El mismo test, en dos módulos: en `:core:data` da `Bitacora (JVM 21)`; en `:app`, `Bitacora (Android 36)`. Nadie ha elegido: es la variante que recibe cada uno.

## 3. commonTest

Los tests van en `src/commonTest/kotlin` y usan `kotlin.test`: `@Test`, `assertEquals`, `assertFailsWith`. Ni JUnit ni sus reglas: no existen fuera de la JVM. `runTest` y `MockEngine` sí son comunes, y los tests de `:core:network` se mueven tal cual, con el mismo cambio de import.

| Tarea | Qué ejecuta | Dónde |
| --- | --- | --- |
| `jvmTest` | `commonTest` + `jvmTest` | Tu JVM |
| `testAndroidHostTest` | `commonTest` + `androidHostTest` | Tu JVM, contra el código de Android |
| `linuxX64Test` | `commonTest` + `linuxX64Test` | Un ejecutable nativo. Solo en Linux |
| `iosSimulatorArm64Test` | `commonTest` + `iosTest` | El simulador. Solo en un Mac |
| `allTests` | Todas las que se puedan aquí | |

En la salida, el nombre lleva la plataforma: `ReportTest[jvm] > theDateIsInUtc[jvm] PASSED` y `…theDateIsInUtc[linuxX64] PASSED`.

`testAndroidHostTest` corre contra el `android.jar` de compilar, que está hueco: sus **métodos** lanzan `Method … not mocked`. Si un `actual` llama a uno, pruébalo desde la app con Robolectric, como `UserAgentTest`.

## 4. La cobertura

Kover entiende los módulos multiplataforma, y el informe del raíz los sigue juntando (🔬 los cuatro paquetes aparecen y `koverVerify` pasa). Cuenta lo que se ejecuta en la JVM: el código de `iosMain` no aparece, ni como cubierto ni como pendiente. El 90 % no dice nada de iOS.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| `import org.junit.jupiter.api.Test` en `commonTest` | `Unresolved reference` en cuanto hay un target nativo |
| El motor (`ktor-client-okhttp`) en `commonMain` | No existe para iOS: no resuelve |
| Tests solo en `jvmTest` «porque son más cómodos» | iOS se queda sin probar el día que se pueda |
| `GlobalContext`, singletons | En común también son estado global. Constructor |

## 🧪 Comprueba que lo entendiste

1. ¿Por qué serialization funciona en iOS y Gson no podría?
2. ¿Qué recibe `bitacoraClient` que evita un `expect`?
3. ¿Cuántas veces se ejecuta un test de `commonTest` en la Bitácora? ¿Y en un Mac con `iosSimulatorArm64()`?
4. ¿Por qué el test de `Bitacora (Android 36)` está en `:app`?

---

Siguiente: [06 · iOS, sin un Mac](06-ios-sin-un-mac.md)
