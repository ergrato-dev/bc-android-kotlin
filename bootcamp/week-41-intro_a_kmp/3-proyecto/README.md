# Proyecto — El núcleo de la Bitácora, multiplataforma

⏱️ 5 h · Capa 40 del [proyecto hilo conductor](../../../docs/proyecto-hilo-conductor.md).

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Declara el uso de IA.** Tu entrega incluye un archivo `USO-IA.md`, también si no usaste IA. Sin él
> no se evalúa. Copia la [plantilla](../../../docs/plantillas/USO-IA.md) y lee la [política de uso de IA](../../../docs/uso-de-ia.md).
<!-- uso-ia:fin -->

## Qué construyes

`:core:model` y `:core:network` pasan a ser multiplataforma: un código para la JVM, Android e iOS. La app hace lo mismo que ayer, y el servidor sabe ahora qué plataforma le pregunta. **No necesitas un Mac**: lo de iOS se compila y no se ejecuta.

- **Un convention plugin** nuevo, `bitacora.kotlin-multiplatform`, con los tres targets.
- **El dominio y la red en `commonMain`**, con sus tests en `commonTest`.
- **`platform()`**: un `expect` y tres `actual`, para la cabecera `User-Agent`.
- **Lo demás no se mueve**: `:core:database` y `:core:data` siguen en la JVM, y la app, en Android.

```
build-logic/src/main/kotlin/bitacora.kotlin-multiplatform.gradle.kts    jvm, android, iosArm64
core/model/src/commonMain · commonTest                                  el dominio y sus tests
core/network/src/commonMain · commonTest                                la red, y userAgent()
core/network/src/jvmMain · androidMain · iosMain                        platform(), en cada una
```

## Dónde trabajas

En **tu repositorio**, rama `week-41`, a partir de lo que entregaste en la semana 40. El `starter/` es la Bitácora de la semana 40 resuelta. Trae ya, además:

- en `gradle/verification-metadata.xml`, el compilador de Kotlin/Native para Linux y los klib de iOS. En un Mac o en Windows hay que regenerarla (semana 14);
- `src/test/kotlin/KmpTest.kt` (5 tests), que construye copias del proyecto;
- dos `UserAgentTest`, uno en `:core:data` y otro en `:app`, y `ktor-client-mock` en los tests de la app;
- `ModulesTest` y `TestingTest` con los nombres nuevos: `jvmJar`, `jvmTest` y `src/commonMain`.

Con el starter fallan los 5 de `KmpTest` y los 2 `UserAgentTest`, y también los tests de `ModulesTest` y `TestingTest` que usan esos nombres. Copia esos archivos a tu repositorio.

## Pasos

1. **Lee y ejecuta**: `./gradlew :test --tests 'KmpTest'` y `./gradlew :core:data:test --tests '*UserAgentTest'`. Apunta qué teoría hay detrás de cada test.
2. **Antes de tocar nada**, busca qué hay de Java en los dos módulos: `grep -rn "java" core/model/src core/network/src`. ¿Cuántas líneas son? ¿Lo habrías dicho?
3. **El convention plugin** (teoría 03, apartado 1), en `build-logic`: los tres targets, `withHostTest {}`, Kover y `kotlin-test` en `commonTest`. Las bibliotecas se piden al catálogo como en `bitacora.kotlin-library`.
4. **`:core:model`**: el plugin nuevo, su `namespace` y las carpetas. Usa `git mv`, para no perder la historia. `./gradlew :core:model:build`.
5. **`:core:network`** (teorías 03 y 05): las dependencias, a `commonMain.dependencies` y `commonTest.dependencies`, y el único import que cambia. Pasan los 5 de `KmpTest`.
6. **Quién pregunta** (teorías 04 y 05): `userAgent()` en común y `platform()` en cada sitio: `JVM 21`, `Android 36`, y en iOS la versión del sistema. Se instala en `bitacoraClient` con el plugin `UserAgent` de Ktor. Pasan los dos `UserAgentTest`.
7. **Provoca el fallo**: pon `java.util.UUID` en `commonMain` y ejecuta `./gradlew :core:model:build`. Quita `iosArm64()` y repite. Deja todo como estaba.
8. **Quién recibe qué**: `./gradlew :app:dependencyInsight --dependency :core:network --configuration fieldDebugRuntimeClasspath`, y lo mismo en `:core:data` con `runtimeClasspath`.
9. `./gradlew build`. Push, PR `week-41` → `main`, y el CI en verde. ¿Cuánto ha crecido el build del CI?
10. **Explica en tu README**: qué compartes y qué no, y por qué; qué está comprobado de iOS y qué no; y el **siguiente paso**: ¿moverías `:core:database`? ¿Qué te daría y qué costaría?

**Tu dominio**: si en `:core:model` tienes reglas propias (validaciones, cálculos), van también en común, con sus tests. Si alguna usaba Java, di con qué la has sustituido.

**Si tienes un Mac** (opcional): añade `iosSimulatorArm64()` y ejecuta `./gradlew :core:network:iosSimulatorArm64Test`.

## Criterios

Los de la [rúbrica](../rubrica-evaluacion.md):

- los dos módulos compilan para la JVM, Android e iOS, con la configuración en un convention plugin;
- el código y los tests están en común, y solo `platform()` es de cada plataforma;
- la app y `:core:data` no cambian su código;
- el README distingue lo que compila de lo que se ha ejecutado;
- `KmpTest`, los `UserAgentTest` y los tests anteriores en verde, sin warnings de Kotlin.

## Pistas

- `compileSdk version is not set`: va en `android { }` **dentro de `kotlin { }`**.
- `Unresolved reference 'platform'` con el BOM: `project.dependencies.platform(libs.serialization.bom)`.
- `Unresolved reference 'model'` en `:core:data`: ¿se han quedado los archivos en `src/main`?
- `Duplicate JVM class name`: dos archivos con el mismo nombre y paquete. `UserAgent.jvm.kt`, `UserAgent.android.kt`.
- `Cannot locate tasks that match ':core:model:test'`: ahora es `jvmTest`, o `allTests`.
- `Bitacora (Android 0)` en un test: es el `android.jar` hueco. Con Robolectric, desde `:app`, sale 36.
- `Dependency verification failed` fuera de Linux: regenera la verificación con `--write-verification-metadata sha256`.
- El primer build baja unos 220 MB del compilador nativo.
- `KmpTest` construye varias copias del proyecto: tarda unos minutos.
