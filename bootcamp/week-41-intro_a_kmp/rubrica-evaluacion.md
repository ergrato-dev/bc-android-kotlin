# Rúbrica de Evaluación — Semana 41: Introducción a Kotlin Multiplatform

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Condición para evaluar:** la entrega incluye `USO-IA.md` completo, según la
> [política de uso de IA](../../docs/uso-de-ia.md). Si falta, se devuelve sin nota y se puede corregir una vez. Ocultar
> el uso de IA se trata como plagio. Declararlo no baja la nota.
<!-- uso-ia:fin -->

## 📊 Distribución de Evidencias

| Tipo | Peso | Instrumento |
| ---- | ---- | ----------- |
| Conocimiento 🧠 | 30% | Cuestionario de autoevaluación (10 preguntas) |
| Desempeño 💪 | 40% | Ejercicios 01 y 02 verificados por `./gradlew allTests` |
| Producto 📦 | 30% | Proyecto semanal: el núcleo de la Bitácora, multiplataforma |

**Nota mínima para aprobar**: 70% en cada tipo de evidencia.

---

## 🧠 Conocimiento (30%)

| # | Pregunta | Puntaje |
| - | -------- | ------- |
| 1 | ¿Qué produce KMP para cada target? ¿Qué archivos entran en `compileKotlinIosArm64`? | 10 |
| 2 | Una regla se usa en Android y en un backend en la JVM. ¿Hace falta KMP? ¿Y si llega iOS? | 10 |
| 3 | ¿Cuándo compila `java.util.UUID` en `commonMain`? ¿Por qué la Bitácora declara `iosArm64()` sin tener un Mac? | 10 |
| 4 | ¿Qué dos problemas tiene `String.format` para escribir unas coordenadas? ¿Cómo se hace en común? | 10 |
| 5 | `:app` y `:core:data` escriben `project(":core:network")`. ¿Qué recibe cada una? ¿Qué fallo puede salir solo en el móvil? | 10 |
| 6 | ¿Qué pasa con `./gradlew test` en un módulo multiplataforma? ¿Qué ejecuta `build`? | 10 |
| 7 | ¿Cuándo `expect` y cuándo una interfaz? ¿Por qué el motor de Ktor no es un `expect`? | 10 |
| 8 | ¿Para qué sirve un source set intermedio? ¿Qué rompe un `dependsOn` a mano? | 10 |
| 9 | ¿Por qué `kotlinx.io.IOException` reconoce lo que lanza OkHttp? ¿Dónde se ejecuta un test de `commonTest`? | 10 |
| 10 | ¿Qué garantiza que compile para iOS y qué no? ¿Qué pasa con una excepción que llega a Swift sin `@Throws`? | 10 |

**Total**: 100 puntos → 30% de la nota final.

<details>
<summary>Respuestas</summary>

1. Lo nativo de cada una: un JAR, un AAR, un klib (y en un Mac, un framework). `commonMain`, `iosMain` y los source sets intermedios, compilados juntos.
2. No: Android usa un JAR sin problema, y una biblioteca de Kotlin/JVM ya se comparte. Con iOS sí, si la regla es lo bastante complicada para que no compense escribirla dos veces.
3. Cuando todos los targets son de la JVM (medido con `jvm()` y con `jvm()` más `android { }`): común es lo común a los targets declarados. `iosArm64()` obliga a que lo sea de verdad, y compilar un klib no necesita un Mac.
4. No existe fuera de la JVM, y en la JVM usa el idioma de la máquina: `4,6097` en español. Con enteros: multiplicar, `roundToLong()`, dividir, `padStart`, y el signo aparte.
5. `androidRuntimeElements` y `jvmRuntimeElements`: Gradle empareja atributos. `:core:data` se compila contra la de la JVM y en la app se ejecuta con la de Android: si usa algo que solo está en `jvmMain`, falla al ejecutar, con `NoSuchMethodError` o `NoClassDefFoundError`.
6. `./gradlew test` se lo salta sin avisar, porque no hay ninguna tarea con ese nombre; `:core:model:test` da un error de ambigüedad. `build` y `check` ejecutan `allTests`.
7. `expect` para una función pequeña, sin estado, con una respuesta por plataforma. Interfaz si hay que construirla con cosas distintas o sustituirla en un test. El motor se recibe por parámetro: OkHttp en la app, `MockEngine` en los tests.
8. Para que varios targets compartan un `actual` o código que no es de todos, como `java.text.Normalizer` en la JVM y Android. El `dependsOn` a mano apaga la plantilla por defecto: `iosMain` deja de estar conectado.
9. En la JVM y en Android es un alias de `java.io.IOException`. Una vez por target ejecutable: en la Bitácora, `jvmTest` y `testAndroidHostTest`; para iOS solo se compila.
10. Que todo lo que se llama existe y que no hay `java.*`. No que funcione: nadie lo ha ejecutado. Termina la app: `@Throws`, o mejor un tipo de resultado como `RefreshResult`.

**Ejercicio 01, paso 8**: `UUID` e `Instant` son de `java.*`; `format` y `toSortedMap` parecen de Kotlin y son de la JVM. Sin los targets nativos, `java.util.UUID` vuelve a compilar y nadie avisa. Los dos fallos: la coma decimal en español, que rompe el archivo de quien lo lee, y `1-1-1-1-1` aceptado como identificador. El JSON no cambia porque serialization es multiplataforma y genera código.

**Ejercicio 02, paso 8**: `… in module '<commonMain> for Native'`: el final nombra al que falta. El almacén se construye con una carpeta y se falsea en `aSecondReportDoesNotReplaceTheFirst`: con un `expect` no habría `FakeStore`. Del `actual` de iOS no se sabe si quita los mismos acentos que `Normalizer`: hay que ejecutar `ExporterTest` en un simulador, en un Mac. Con `withAndroidTarget()` falla Android (`compileAndroidMain`): no encuentra el target del plugin nuevo.

</details>

---

## 💪 Desempeño (40%)

### Ejercicio 01 — El código común (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew allTests`: 18 de 18 en verde (10 de 10 fuera de Linux), y `build` compila `iosArm64` | 12 |
| Sin `jvmMain` ni `expect`: todo con la biblioteca estándar (revisión) | 4 |
| `NOTAS.md`: paso 8, con la lista de errores y los dos fallos de la JVM | 4 |
| **Subtotal** | **20** |

### Ejercicio 02 — expect y actual (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew allTests`: 15 de 15 en verde, y `build` compila `iosArm64` | 12 |
| El `actual` da el dato y la regla del nombre está en común; sin avisos en el script (revisión) | 4 |
| `NOTAS.md`: paso 8, con lo que no se sabe del `actual` de iOS | 4 |
| **Subtotal** | **20** |

**Total Desempeño**: 40 puntos → 40% de la nota final.

---

## 📦 Producto (30%)

### Proyecto Semanal — El núcleo de la Bitácora, multiplataforma

| Criterio | Descripción | Puntaje |
| -------- | ----------- | ------- |
| Compilación | `./gradlew build` en su máquina, sin warnings de Kotlin ni errores de lint, con la verificación de dependencias activada | 10 |
| Tests | `KmpTest`, los dos `UserAgentTest` y los tests anteriores en verde | 20 |
| El convention plugin | Los tres targets y los tests de Android en un sitio; cada módulo, solo su `namespace` y sus dependencias | 15 |
| Lo común | Dominio, red y tests en común; solo `platform()` por plataforma, y la regla en `userAgent()` (revisión) | 20 |
| Sin efectos fuera | `:core:database`, `:core:data` y la app sin cambios en su código | 10 |
| Adaptación al dominio | Las reglas propias, en común y con tests; README con qué se comparte, qué no y el siguiente paso | 15 |
| Entrega | Rama `week-41` mezclada por PR con el CI en verde | 10 |
| **Total** | | **100** |

### Penalizaciones

| Situación | Penalización |
| --------- | ------------ |
| No compila | 0 en Producto |
| Quitar `iosArm64()` para que pase el build | -30 |
| Desactivar la verificación de dependencias | -20 |
| Decir que «funciona en iOS» sin haberlo ejecutado | -15 |
| La misma función copiada en `jvmMain` y `androidMain` pudiendo ir en común | -10 |
| Un `User-Agent` con el modelo del móvil o un identificador | -10 |
| Un test del starter borrado o debilitado para que pase | -20 |
| Código copiado de otro dominio | 0 en Producto |

---

## 📅 Fecha de Entrega

- **Ejercicios**: al terminar cada uno; se comprueban con `./gradlew allTests`.
- **Proyecto**: 7 días después del inicio de la semana.
- **Formato**: pull request `week-41` → `main` (mezclado con el CI en verde) en el repositorio del aprendiz.
