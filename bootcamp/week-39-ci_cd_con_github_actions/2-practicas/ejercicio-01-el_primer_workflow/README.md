# Ejercicio 01 — El primer workflow

⏱️ 1 h 30 min · Teoría previa: 01 y 02

## Objetivo

Un proyecto pequeño de la Bitácora (los niveles de plaga, en la JVM) con su CI en GitHub Actions. El workflow de partida funciona, pero no es el que quieres: se ejecuta en cada push de cada rama, su token puede escribir, sus acciones se mueven, no guarda caché y, si falla, no deja nada que mirar. Al terminar:

- se ejecuta en los PR y al entrar en `main`, y un push nuevo cancela el viejo;
- el token solo lee, y cada acción está fijada a un commit;
- el runner, Java y la caché de Gradle son los que eliges tú, y solo `main` escribe la caché;
- si algo falla, los informes quedan como artefacto;
- y lo has visto ejecutarse en tu repositorio: cuánto tarda sin caché, con caché y en un PR.

## Cómo está montado

`starter/` es un proyecto de la JVM, sin Android:

- `src/main/kotlin/dev/bitacora/levels/Levels.kt` y su test, `LevelsTest` (2 tests, en verde): lo que el CI tiene que construir.
- `.github/workflows/ci.yml`: el workflow de partida.
- `src/test/kotlin/dev/bitacora/levels/WorkflowTest.kt`: 10 tests que leen `ci.yml` con `snakeyaml-engine`, como lo lee GitHub. No los toques.

Compila, y al empezar fallan 9 de 12.

**Necesitas un repositorio propio en GitHub** (público o privado) solo para este ejercicio: GitHub solo lee los workflows de `.github/workflows/` en la raíz. El contenido de `starter/` es la raíz de ese repositorio.

## Pasos

1. **Lee los tests** y apunta qué regla de la teoría 01 comprueba cada uno. ¿Por qué ya pasa `theBuildUsesTheWrapper`?
2. **Súbelo tal cual** a tu repositorio nuevo:
   ```bash
   cd starter && git init -b main && git add . && git commit -m "chore: start"
   gh repo create <tu-usuario>/el-primer-workflow --private --source . --push
   ```
   En la pestaña *Actions*, abre la ejecución. ¿Pasa o falla, y por qué? ¿Qué avisos hay en el resumen? ¿Con qué JDK se compiló, si el workflow pide Java 17 y el proyecto tiene `jvmToolchain(21)`?
3. **Los eventos** (teoría 01, apartado 1): `pull_request`, y `push` solo a `main`. `concurrency` por workflow y rama, que cancele lo que está en marcha. Pasan `itRunsOnPullRequestsAndOnMain` y `aNewPushCancelsTheOldRun`.
4. **El token** (apartado 4): `permissions` con `contents: read`. Pasa `theTokenCanOnlyRead`.
5. **Fijar** (apartados 2 y 5): `runs-on: ubuntu-24.04`, `timeout-minutes` (20 sobra), y cada `uses` a un SHA con la versión en un comentario. Saca los SHA con `gh api repos/<dueño>/<repo>/commits/<etiqueta> --jq .sha`, y antes de fijar, mira los avisos de cada acción (`gh api repos/<dueño>/<repo>/security-advisories`). Las versiones de la teoría 01 están revisadas. Pasan `actionsArePinnedToACommit`, `theRunnerIsPinned` y `theJobHasATimeout`.
6. **Java y Gradle** (teoría 02, apartados 1 y 2): Java 21, y `gradle/actions/setup-gradle` antes del primer `./gradlew`, con la caché de solo lectura salvo en `main`. Pasan `javaIsTheOneOfTheToolchain` y `gradleIsSetUpAndOnlyMainWritesTheCache`.
7. **Los informes** (teoría 03, apartado 3): `actions/upload-artifact` con `build/reports/`, que se ejecute aunque falle el build. Pasa `theReportsAreUploadedWhenTheBuildFails`.
8. `./gradlew test`: 12 de 12. Después, `./gradlew build`, commit y push a `main`.
9. **`NOTAS.md`** (en la raíz del repositorio). Mira cada ejecución en *Actions* y apunta:
   - (a) La primera en `main` con el workflow nuevo: ¿cuánto tarda el paso `./gradlew build`? ¿Qué dice `setup-gradle` de la caché?
   - (b) Haz un commit vacío (`git commit --allow-empty -m "ci: again"`) y push: ¿cuánto tarda ahora? ¿Qué entradas restaura? ¿Cuántas tareas se ejecutaron (`actionable tasks`), y por qué no salen `FROM-CACHE`?
   - (c) Abre un PR con un cambio en `Levels.kt`: ¿cuánto tarda? ¿Guarda caché al acabar? ¿Por qué no?
   - (d) En ese PR, rompe un test a propósito y empuja: ¿qué ves en el PR? Descarga el artefacto (`gh run download <id> -n reports`) y abre el informe. Antes de que acabe, empuja otro commit: ¿qué le pasa a la ejecución anterior?
   - (e) Opcional: cambia a `cache-provider: basic`, ejecuta dos veces en `main` y compara con (a) y (b).

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| No aparece nada en *Actions* | El workflow no está en `.github/workflows/` de la raíz del repositorio, o el YAML no es válido (GitHub lo dice en *Actions*) |
| `itRunsOnPullRequestsAndOnMain`: «`on` tiene que ser un mapa» | `on: push` es un texto; `on:` con `pull_request:` y `push:` debajo |
| `actionsArePinnedToACommit` lista una acción | Falta el SHA de 40 caracteres, o hay una etiqueta (`@v6`) |
| `javaIsTheOneOfTheToolchain` espera `21` | `java-version: 21` (el test lo compara como texto) |
| `gradleIsSetUpAndOnlyMainWritesTheCache`: «antes del primer `./gradlew`» | El paso de `setup-gradle` va antes del `run` |
| `Unable to resolve action` en *Actions* | El SHA no existe en ese repositorio: vuelve a sacarlo con `gh api` |
| El PR guarda caché | `cache-read-only` tiene que ser una expresión con `refs/heads/main`, no `true` ni `false` |

## Entrega

Los 12 tests en verde, `./gradlew build` en verde, el enlace a tu repositorio (o capturas de *Actions* si es privado) y `NOTAS.md` con el paso 9.
