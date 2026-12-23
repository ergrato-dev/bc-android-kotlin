# Ejercicio 02 — expect y actual

⏱️ 1 h 45 min · Teoría previa: 03 y 04

## Objetivo

Exportar un informe a un archivo con un nombre seguro. Hay una regla común, algo que solo sabe la plataforma y algo que conviene poder cambiar. Al terminar:

- `withoutAccents` es un `expect` con **dos** `actual` para tres targets;
- el almacén de archivos sirve para la JVM y para Android, sin copiarlo;
- sabes por qué uno es `expect` y el otro una interfaz.

## Cómo está montado

En `starter/src/commonMain/kotlin/dev/bitacora/export/`, `Accents.kt` y `Exporter.kt`; en `src/jvmMain`, `FileReportStore.kt`. Cada función lleva su contrato en el KDoc. Los tests están en `src/commonTest` (5, que se ejecutan en la JVM y contra Android) y `src/jvmTest` (5): no los toques.

Necesita el SDK de Android (`ANDROID_HOME`). `./gradlew allTests` ejecuta 15, y al empezar fallan 12.

## Pasos

1. **Lee los tests** y ejecuta `./gradlew allTests`. ¿Qué tests salen dos veces? ¿Cómo distingues cuál es de Android?
2. **El source set** (teoría 04, apartado 3): `jvmCommon`, con la JVM y Android. Las carpetas son `src/jvmCommonMain/kotlin/dev/bitacora/export`.
3. **`withoutAccents`** (teoría 04, apartado 1). Primero, solo el `expect`: ejecuta `./gradlew build --continue` y lee qué targets faltan. Después, los `actual`:
   - en `jvmCommonMain`, `java.text.Normalizer` en forma `NFD` (separa la letra de su acento) y quitar las marcas, `\p{Mn}`;
   - en `iosMain`, `NSString.stringByFoldingWithOptions` con `NSDiacriticInsensitiveSearch` y `locale = null`.
4. **`fileName`**: la regla, en común, sobre `withoutAccents`. Pasan `theNameIsSafeInAnySystem` y `aTitleWithoutLettersHasAName`.
5. **`Exporter`**: no pisa lo que ya está. Se prueba con un almacén en memoria.
6. **`FileReportStore`**: llévalo a `jvmCommonMain` y termínalo. ¿Qué devuelve `File.list()` si la carpeta no existe?
7. `./gradlew allTests`: 15 de 15. Después, `./gradlew build`, que compila lo de iOS.
8. **`NOTAS.md`** (en `starter/`):
   - Copia el error del paso 3 para iOS y di qué parte nombra al target que falta.
   - ¿Por qué `ReportStore` es una interfaz y `withoutAccents` un `expect`? ¿Qué test sería imposible al revés?
   - El `actual` de iOS compila. ¿Qué no sabes todavía de él y qué haría falta para saberlo?
   - Cambia `withCompilations { … }` por `withJvm()` y `withAndroidTarget()`. ¿Qué target falla?

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `has no 'actual' declaration in module '<commonMain> for JVM'` | Puede ser la JVM o Android: mira qué tarea falla. ¿Está el target en el grupo? |
| `has no 'actual' declaration … for Native` y `iosMain` lo tiene | ¿Has escrito `dependsOn` a mano? Apaga la plantilla que crea `iosMain` |
| `Experimental API in the Kotlin Gradle Plugin` | `@OptIn(ExperimentalKotlinGradlePluginApi::class)` encima de `applyDefaultHierarchyTemplate`, con su import |
| `This cast can never succeed` en iOS | `String as NSString` sí funciona en Kotlin/Native: `@Suppress("CAST_NEVER_SUCCEEDS")` |
| `theAccentsHaveOneActualForJvmAndAndroid` enseña `jvmMain` | El `actual` está repetido o en la carpeta de antes |
| `SDK location not found` | Falta `ANDROID_HOME` |

## Entrega

`./gradlew build` en verde, con los 15 tests, y `NOTAS.md` con el paso 8.
