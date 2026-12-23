# Ejercicio 01 — El código común

⏱️ 1 h 45 min · Teoría previa: 01 y 02

## Objetivo

Un módulo que **dice** ser multiplataforma y no lo es: su código está en `commonMain`, compila y usa `java.*`. Al terminar:

- compila para la JVM, para iOS y para Linux nativo;
- los mismos tests pasan en la JVM y en un ejecutable nativo;
- has arreglado, de paso, dos fallos que ya tenía en la JVM.

## Cómo está montado

`starter/src/commonMain/kotlin/dev/bitacora/report/Report.kt` prepara los informes que exporta la Bitácora: el identificador, la fecha, las coordenadas, el resumen y el JSON. Cada función lleva su contrato en el KDoc. Los tests están en `src/commonTest` (8) y `src/jvmTest` (2): no los toques.

Se ejecutan con `./gradlew allTests`: en un proyecto multiplataforma no hay `test`. No necesita el SDK de Android ni un Mac. `linuxX64` solo se ejecuta en Linux (también en WSL2); en otro sistema se compila y se salta.

Compila, y al empezar fallan 5 de 10.

## Pasos

1. **Lee y ejecuta** `./gradlew allTests`. Tres fallos son de `coordinates` y uno de `isReportId`. ¿Qué tiene que ver el idioma? Mira `tasks.withType<Test>` en `build.gradle.kts`.
2. **Los targets** (teoría 02, apartado 1): añade `iosArm64()` y `linuxX64()`. La primera vez baja el compilador nativo, unos cientos de MB. Vuelve a ejecutar y apunta los errores: ¿cuáles son de `java.*` y cuál es de una función que parecía de Kotlin?
3. **El identificador**: `kotlin.uuid.Uuid`. Hay varias formas de leer un texto: busca la que solo acepta el formato con guiones y no lanza. Pasa `aShortIdIsNotAnId`.
4. **La fecha**: `kotlin.time.Instant`.
5. **Las coordenadas** (teoría 02, apartado 3): con enteros. Escribe `-0.005` y `-0.00001` en papel antes de programar. Pasan `theCoordinatesUseAPoint`, `theZerosAreNotLost` y `zeroHasNoSign`.
6. **El resumen**: sin `toSortedMap()`.
7. `./gradlew allTests`: 18 de 18 (10 en la JVM y 8 en Linux nativo). Después, `./gradlew build`, que compila también lo de iOS.
8. **`NOTAS.md`** (en `starter/`):
   - La lista del paso 2, y con qué has sustituido cada cosa.
   - Quita `iosArm64()` y `linuxX64()` y vuelve a poner un `java.util.UUID`. ¿Qué pasa? ¿Qué le dirías a alguien que quiere quitar un target «porque tarda»?
   - ¿Qué dos fallos tenía el código en la JVM? ¿Cuándo los habría visto un usuario?
   - El JSON no ha cambiado. ¿Por qué?

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `Unresolved reference 'it'` junto a `toSortedMap` | Es consecuencia del otro error: arregla `toSortedMap` primero |
| `4.0600` sale `4.600` | Falta `padStart(4, '0')` en los decimales |
| `-0.0050` sale `0.0050` | `units / 10_000` es 0 y pierde el signo: decídelo aparte |
| `-0.0000` | El signo sale del número redondeado, no del original |
| `theCoordinatesUseAPoint` da `4.6097, -74.0818` | ¿Truncas o redondeas? `roundToLong()` |
| `allTheCodeIsCommon` falla | Has creado `jvmMain`: aquí no hace falta |

## Entrega

`./gradlew build` en verde, con los 18 tests, y `NOTAS.md` con el paso 8.
