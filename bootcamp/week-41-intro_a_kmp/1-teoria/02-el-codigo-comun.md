# El código común

> `commonMain` parece Kotlin normal hasta que escribes `java.util.UUID`. Lo que casi nadie espera es que a veces compila: depende de qué targets hayas declarado. Esta teoría explica qué hay de verdad en lo común, por qué tu build te puede engañar y con qué se sustituye lo que viene de Java.

## 🎯 Objetivos

- Saber qué ve `commonMain` y qué no
- Reconocer cuándo el build no está comprobando que el código sea común
- Sustituir las APIs de Java por las de Kotlin

![Con jvm y android, java.util.UUID compila en commonMain; al añadir iosArm64, el mismo archivo falla con Unresolved reference 'java'](../0-assets/02-comun.svg)

## 1. Lo común es lo que tienen todos

`commonMain` ve la biblioteca estándar de Kotlin y las bibliotecas multiplataforma que declares. No hay `java.*`, ni `android.*`, ni `Foundation`.

O eso dice la teoría. 🔬 Este archivo, en `commonMain`:

```kotlin
fun newId(): String = java.util.UUID.randomUUID().toString()
```

| Targets | `./gradlew build` (Kotlin 2.4.21, AGP 9.4.1) |
| --- | --- |
| `jvm()` | `BUILD SUCCESSFUL` |
| `jvm()` y `android { }` | `BUILD SUCCESSFUL` |
| Los dos, más `iosArm64()` | `Unresolved reference 'java'.` |

«Común» significa **común a los targets que has declarado**. Si todos son de la JVM, `java.*` es común. No es un fallo, pero deja la portabilidad sin comprobar: el día que llegue iOS, aparecen todos los errores juntos.

Por eso la Bitácora declara `iosArm64()` aunque nadie tenga un Mac: **es el test de que lo común es común**. Compila en Linux y en Windows; lo que pide un Mac es enlazar el framework y ejecutarlo (teoría 06).

## 2. Con qué se sustituye

| De Java | En común | Ojo |
| --- | --- | --- |
| `java.util.UUID` | `kotlin.uuid.Uuid` | `UUID.fromString("1-1-1-1-1")` vale en Java; `Uuid.parseHexDashOrNull` da `null` |
| `java.time.Instant` | `kotlin.time.Instant` | Calendario y zonas: `kotlinx-datetime` |
| `System.currentTimeMillis()` | `Clock.System.now()` (`kotlin.time`) | |
| `Math.round`, `Math.abs` | `kotlin.math` | |
| `toSortedMap()`, `TreeMap` | `entries.sortedBy { }` | Es de la JVM aunque se llame como las de Kotlin |
| `java.io.IOException` | `kotlinx.io.IOException` | En la JVM **es** la de Java |
| `java.io.File` | `kotlinx-io`, Okio, o una interfaz tuya | |
| `String.format` | Nada | Apartado 3 |
| `synchronized`, `ConcurrentHashMap` | `Mutex`, `StateFlow` | |

El orden para buscar: la biblioteca estándar, una biblioteca multiplataforma ([klibs.io](https://klibs.io/)), y solo entonces `expect`/`actual`.

## 3. Dar formato a un número

`String.format("%.4f", 4.6097)` no existe en común, y es una suerte. En la JVM usa el idioma de la máquina: 🔬 con `user.language=es` y `user.country=CO` da `4,6097`. En un CSV o en una URL, eso son dos campos.

En común se hace con enteros:

```kotlin
val units = (value * 100).roundToLong()        // 4.5 → 450
"${units / 100}.${(units % 100).toString().padStart(2, '0')}"
```

Con dos trampas: sin `padStart`, `4.05` sale `4.5`; y con negativos, el signo aparece en los decimales (`-450 % 100`) o se pierde (`-0.5` tiene `units / 100 == 0`). El signo se decide aparte. Es para números que lee otro programa; los que lee una persona llevan el formato de su idioma, y eso sí es de cada plataforma.

## 4. No todo se comporta igual

Que compile en todas no garantiza que dé lo mismo:

- **Excepciones**: en la JVM, un índice fuera de rango o un `as` imposible lanzan siempre. En Kotlin/JS algunos no se comprueban.
- **Expresiones regulares**: cada plataforma tiene su motor. Las clases raras (`\p{...}`) hay que probarlas.
- **Reflexión**: en Kotlin/Native casi no hay. Por eso serialization genera código en vez de mirar las clases.

De ahí que los tests vayan en `commonTest` y se ejecuten en más de un target (teoría 05).

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Solo `jvm()` y `android { }` | `java.*` se cuela y nadie avisa |
| `expect fun uuid()` | Ya existe `Uuid.random()` |
| `"${entero}.${decimales}"` sin `padStart` | `4.06` sale `4.6` |
| Quitar un target «porque tarda» | Quitas la comprobación |

## 🧪 Comprueba que lo entendiste

1. Un compañero dice que su módulo es portable: tiene `commonMain` y el build pasa. ¿Qué le preguntas?
2. ¿Por qué `toSortedMap()` no está en común si es de `kotlin.collections`?
3. ¿Qué da `String.format("%.2f", 4.5)` en un servidor configurado en español?
4. Escribe `-0.5` con dos decimales sin perder el signo.

---

Siguiente: [03 · Un módulo multiplataforma en la app](03-un-modulo-multiplataforma.md)
