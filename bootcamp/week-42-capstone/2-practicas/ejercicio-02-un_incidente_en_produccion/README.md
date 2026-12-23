# Ejercicio 02 — Un incidente en producción

⏱️ 1 h 45 min · Teoría previa: 04

## Objetivo

La 1.2.0 trajo las copias: guardar las observaciones en un archivo y restaurarlas. Está en el 5 % de los móviles y Play Console enseña un cierre nuevo, siempre al restaurar. En tu máquina y en el CI funciona. Al terminar:

- has llegado de una traza ofuscada a la línea del fallo;
- el arreglo lee también las copias que ya hizo la versión mala;
- una línea dañada no cierra la app ni pierde las demás.

## Cómo está montado

- `incident/trace.txt`: la traza, tal como llega. Es de verdad: sale de ejecutar este código reducido con R8.
- `incident/mapping.txt`: el mapping de esa versión.
- `incident/backup-1.2.0.txt`: la copia que ha enviado una de las personas afectadas.
- `src/main/kotlin/dev/bitacora/backup/`: el código de la etiqueta `v1.2.0`, y `Hotfix.kt`, donde escribes lo que decides.
- `src/test/kotlin`: `BackupTest` (5) y `HotfixTest` (2). Al empezar fallan los 7.

Solo Kotlin en la JVM: no hace falta `ANDROID_HOME` para los tests, pero sí para `retrace`.

## Pasos

1. **Lee la traza sin ayuda.** `cat incident/trace.txt`. ¿Qué excepción es? ¿Qué texto no ha entendido? Busca la línea 1984 de `Main.kt`: ¿cuántas tiene?
2. **`retrace`** (semana 37):

   ```bash
   $ANDROID_HOME/cmdline-tools/latest/bin/retrace incident/mapping.txt incident/trace.txt
   ```

   Una línea se convierte en tres. ¿Por qué? Apunta la primera de nuestro código en `Hotfix.kt`, con el formato `paquete.Clase.función:línea`. Hazlo **antes** de cambiar nada: los números son los de la 1.2.0.
3. **Consigue que falle.** `aBackupComesBackInSpanish` ya lo hace. ¿Qué tiene ese test que no tenga tu CI? ¿Quiénes son los afectados, y por qué el autor no lo vio?
4. **La causa.** La línea de la traza lee; ¿está ahí el fallo? Mira quién escribió ese texto. Arregla la escritura: pasa `theFileIsTheSameInEveryLanguage`. ¿Qué escribía en árabe?
5. **Lo que ya está escrito.** `aFileFromVersion120CanBeRead` sigue en rojo: esas copias están en los móviles y nadie las va a corregir. ¿Por qué aquí se puede cambiar la coma por un punto sin riesgo, y con `1,234.5` no se podría?
6. **El parche.** ¿Qué versión es, y qué `versionCode` le toca? Escríbelo en `Hotfix.kt`.
7. **Que un dato roto no cierre la app**: `restore` devuelve lo que entiende y los números de las líneas que no. Pasan los dos tests que quedan. Sin un `catch` que se lo trague todo: usa funciones que devuelvan `null`.
8. `./gradlew build` en verde, y **`INCIDENTE.md`** (en `starter/`) con la plantilla de la teoría 04. Contesta también: ¿qué se hace con el 5 % mientras tanto?, ¿por qué el parche no va directo al 100 %?, ¿qué cambiarías en tu CI, o en lint, para verlo antes?

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `theTraceLeadsToTheLine` no pasa | El formato es `dev.bitacora…Kt.funcion:N`: sin paréntesis ni el nombre del archivo |
| La línea que da `retrace` no cuadra con tu código | Has cambiado el archivo: míralo en `git show HEAD:./src/main/kotlin/dev/bitacora/backup/Place.kt` |
| `NumberFormatException` en un test y no en otro | Depende del idioma de la máquina: es justo el fallo |
| `expected: <…damaged=[2, 4, 5]>` | Las líneas se cuentan desde 1, y las vacías cuentan aunque no sean un daño |
| `NaN` se acepta como latitud | `"NaN".toDoubleOrNull()` es un número para Kotlin. Comprueba el rango |

## Entrega

Los 7 tests en verde, `./gradlew build` en verde, e `INCIDENTE.md`.
