# Ejercicio 02 — La versión y el despliegue

⏱️ 1 h 45 min · Teoría previa: 03 y 04

## Objetivo

Las tres decisiones de una release, en Kotlin puro y sin tienda: qué número lleva, a quién le llega y si sigue adelante. Al terminar:

- el `versionCode` sale del nombre de la versión, siempre crece y rechaza lo que no cabe;
- sabes predecir qué versión recibe cada usuario según sus pistas y el porcentaje;
- la decisión de subir, esperar o parar es una función con tests, no una corazonada.

## Cómo está montado

`starter/src/main/kotlin/dev/bitacora/release/` tiene tres archivos, cada uno con su contrato en el KDoc y un `TODO`: `VersionCode.kt`, `Rollout.kt` y `Vitals.kt`. Los tests (11) están en `src/test/kotlin`: no los toques. No necesita el SDK de Android.

`served` e `inRollout` son un **modelo** de Google Play: cumplen lo que dice su documentación, pero Google no publica cómo elige a los usuarios.

Compila, y al empezar fallan 9 de 11.

## Pasos

1. **Lee los tests.** ¿Qué dos versiones de `aLaterVersionHasAHigherCode` chocan con la fórmula de partida? ¿Por qué ya pasan `theFractionIsTheShareOfUsers` y `anotherVersionStartsWithOtherUsers`, y por qué eso no quiere decir que esté bien?
2. **`versionCode`** (teoría 03, apartado 3). Valida con una expresión regular **entera** (`matchEntire`), no troceando la cadena. Cuidado con `99999999999.0.0`: no cabe en un `Int`, y el error tiene que ser el tuyo. Pasan los 3 de `VersionCodeTest`.
3. **`inRollout`** (teoría 04, apartado 3). `Math.random()` cambia de opinión en cada llamada. Hace falta un número de 0 a 1 que dependa solo del usuario y de la versión: un *hash*. ¿Por qué no vale `"$versionCode:${user.id}".hashCode()`? Pruébalo y mira qué test lo ve. Pasan `whoIsInStaysIn` y los otros dos.
4. **`served`** (teoría 04, apartado 2): pistas del usuario, despliegues parados, y nunca hacia atrás. Pasan los 5 de `RolloutTest`.
5. **`decide`** (teoría 04, apartado 4). El orden de las comprobaciones importa: ¿qué pasa con 0 usuarios? ¿Y al 100 % con muchos cierres? Pasan los 3 de `VitalsTest`.
6. `./gradlew test`: 11 de 11. Después, `./gradlew build`.
7. **`NOTAS.md`** (en `starter/`):
   - Producción tiene la `1.4.1` y sacas la `1.4.2` al 5 %, que borra datos. Escribe, paso a paso, qué haces en Play Console y qué `versionCode` lleva cada versión.
   - ¿Por qué parar no arregla a quien ya la tiene? ¿Qué test lo dice?
   - `decide` mira umbrales absolutos. ¿Qué fallo dejaría pasar? ¿Qué dato más le pedirías?
   - ¿Cuántas candidatas caben por versión con este formato? ¿Qué cambiarías si no llegaran?

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `El mensaje no dice qué versión: For input string…` | Es el error de `toInt()`, no el tuyo. Valida antes de convertir |
| `«1.02.0» no vale` y no lanza nada | `\d+` acepta ceros a la izquierda: `0|[1-9]\d?` |
| `Al subir el porcentaje, N usuarios se quedan fuera` | El número del usuario depende del porcentaje, o cambia en cada llamada |
| `N de N repiten` | Falta el `versionCode` en el *hash*: siempre prueban los mismos |
| `aHaltedRolloutTakesNobodyNew` da `null` | Quien ya la tiene se la queda: `installed` también compite |
| `aBadVersionStops` con 109 de 10 000 | El umbral se **alcanza**: `>=`. ¿Divides enteros? |

## Entrega

Los 11 tests en verde, `./gradlew build` en verde, y `NOTAS.md` con el paso 7.
