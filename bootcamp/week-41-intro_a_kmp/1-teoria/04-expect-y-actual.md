# expect y actual

> A veces lo común necesita algo que solo sabe la plataforma: qué versión de Android es, cómo se quita un acento. `expect` declara en común lo que hace falta y `actual` lo escribe en cada sitio. El compilador comprueba que no falte ninguno. Es potente y se abusa de él: muchas veces basta una interfaz. Esta teoría enseña las dos cosas y cuándo usar cada una.

## 🎯 Objetivos

- Escribir un `expect` con sus `actual` y leer el error cuando falta uno
- Compartir un `actual` entre la JVM y Android con un source set intermedio
- Elegir entre `expect`, una interfaz y una biblioteca

![commonMain declara expect; jvmCommonMain lo cumple para la JVM y Android a la vez, e iosMain para iOS](../0-assets/04-expect.svg)

## 1. La pareja

```kotlin
// commonMain
internal expect fun platform(): String

// androidMain
internal actual fun platform(): String = "Android ${Build.VERSION.SDK_INT}"

// jvmMain
internal actual fun platform(): String = "JVM ${Runtime.version().feature()}"

// iosMain
internal actual fun platform(): String = "iOS ${UIDevice.currentDevice.systemVersion}"
```

El mismo paquete, la misma firma, y ningún cuerpo en el `expect`. No es polimorfismo: se resuelve **al compilar**, y en cada artefacto queda solo la suya. En `iosMain` tienes las APIs de Apple (`platform.UIKit`, `platform.Foundation`) con nombres de Objective-C.

🔬 Sin el de iOS, compilar `iosArm64` da:

```
The 'expect' declaration 'withoutAccents' has no 'actual' declaration in module '<commonMain> for Native'.
```

El error apunta al `expect`, y el final dice **quién** falta: `for Native`, `for JVM` (que también puede ser Android). Los nombres de archivo son convención: `UserAgent.kt`, `UserAgent.android.kt`, `UserAgent.ios.kt`. En la JVM ayudan de verdad: dos `UserAgent.kt` del mismo paquete generarían la misma clase, `UserAgentKt`.

## 2. Funciones sí, clases con cuidado

También hay `expect class`. 🔬 Kotlin 2.4.21 avisa: `'expect'/'actual' classes (…) are in Beta`, y con `allWarningsAsErrors` el build falla. Se puede callar con `-Xexpect-actual-classes`, pero antes pregúntate si no quieres una interfaz:

| | `expect`/`actual` | Interfaz en común |
| --- | --- | --- |
| Cuántas implementaciones hay | Una por plataforma, siempre | Las que quieras |
| Quién elige | El compilador | Quien construye el objeto |
| Un fake en los tests | No | Sí |
| Recibe un `Context`, una carpeta, un motor | Mal: el constructor es el mismo en todas | Bien: cada una pide lo suyo |

La Bitácora ya usa la segunda sin saberlo: `bitacoraClient(engine: HttpClientEngine, …)` recibe el motor. La app le da OkHttp, los tests `MockEngine` y una app de iOS le daría Darwin. No hay ningún `expect`.

La regla: **una función pequeña, sin estado, que nadie quiere sustituir → `expect`. Lo demás, una interfaz.** Y antes que las dos, una biblioteca que ya lo haga.

## 3. Un actual para dos targets

La JVM y Android tienen `java.text.Normalizer`. Escribirlo dos veces es justo lo que veníamos a evitar. Los source sets forman un árbol, y puedes añadir uno en medio:

```kotlin
@OptIn(ExperimentalKotlinGradlePluginApi::class)
applyDefaultHierarchyTemplate {
    common {
        group("jvmCommon") {
            withCompilations { it.target.name in setOf("jvm", "android") }
        }
    }
}
```

Esto crea `jvmCommonMain` (y `jvmCommonTest`), entre `commonMain` y `jvmMain` y `androidMain`. Lo que añades se suma a la **plantilla por defecto**, que ya pone `iosMain`, `appleMain` y `nativeMain` según tus targets. Por eso `iosMain` existe sin que nadie lo declare.

Tres detalles medidos con Kotlin 2.4.21 y AGP 9.4.1:

- 🔬 La función `withAndroidTarget()` **no encuentra** el target del plugin nuevo de Android: compila la JVM y Android falla con `has no 'actual' declaration`. Por nombre, sí.
- 🔬 La API es experimental: sin el `@OptIn`, el script saca avisos. El import es `org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi`.
- 🔬 La forma antigua, con `dependsOn` a mano, **apaga la plantilla**: `Default Kotlin Hierarchy Template Not Applied Correctly`. `iosMain` deja de estar conectado y falla iOS, que no habías tocado.

## 4. actual typealias

Si la plataforma ya tiene el tipo, no hace falta envolverlo: `actual typealias IOException = java.io.IOException`. Es lo que hace `kotlinx-io`, y por eso `kotlinx.io.IOException` atrapa en Android las excepciones de OkHttp. Lo verás más en bibliotecas que en tu código.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| `expect class Database` con un `Context` en el constructor | En iOS no hay `Context`. Interfaz, o una función que reciba el *builder* |
| El `actual` en otro paquete | `has no 'actual' declaration`, con el archivo delante |
| Un `actual` igual en `jvmMain` y en `androidMain` | Un día se arregla solo uno |
| Lógica dentro del `actual` | Vuelves a tener tres versiones de la regla. El `actual` da el dato; la regla, en común |
| `expect fun` para algo que se quiere falsear | No se puede cambiar en un test |

## 🧪 Comprueba que lo entendiste

1. `has no 'actual' declaration in module '<commonMain> for JVM'` y `jvmMain` lo tiene. ¿Dónde miras?
2. Guardar un archivo: ¿`expect` o interfaz? ¿Por qué?
3. ¿Qué rompe un `dependsOn` escrito a mano?
4. ¿Por qué `userAgent()` está en común y solo `platform()` es `expect`?

---

Siguiente: [05 · La red, el JSON y los tests en común](05-la-red-el-json-y-los-tests.md)
