# Ejercicio 02 — La release en CI

⏱️ 2 h · Teoría previa: 01, 03 y 04

## Objetivo

La Bitácora mínima de la semana 20, con sus dos sabores y su firma por propiedades de Gradle, y un workflow que construye la release firmada. Firma, pero mal: se ejecuta en cada push, deja la clave en el workspace, escribe los secretos dentro de los scripts y sube una carpeta aunque esté vacía. Al terminar:

- la release solo se construye con una etiqueta `v*`, y solo desde el entorno `release`;
- los secretos llegan por `env`, y las contraseñas a Gradle por `ORG_GRADLE_PROJECT_*`;
- la clave se decodifica en `$RUNNER_TEMP`, fuera del workspace;
- el artefacto es el APK firmado, y si no está, el job falla;
- y lo has visto en tu repositorio: con la etiqueta, desde una rama, y con una contraseña mala.

## Cómo está montado

`starter/` tiene dos partes:

- `sandbox/`: la app (`dev.bitacora.agro`, sin Compose), con `gradlew` y `.github/workflows/release.yml`. Es lo que subes a tu repositorio.
- El raíz, con los tests: `src/test/kotlin/ReleaseTest.kt` (8 tests). Cinco leen `release.yml`. Tres **ejecutan sus pasos `run`** en tu máquina (`Workflow.kt`), sobre una copia de `sandbox/`, con las variables que pondría GitHub (`GITHUB_WORKSPACE`, `RUNNER_TEMP`, `GITHUB_REF_NAME`, `CI`) y una clave de usar y tirar como secretos (`Keystore.kt`). Los pasos `uses` no se ejecutan: el checkout es la copia, y Java y Gradle son los tuyos. No los toques.

Necesita `ANDROID_HOME`, con `build-tools;36.0.0` (`apksigner`). Compila, y al empezar fallan 6 de 8.

**Para el paso 8 necesitas un repositorio propio en GitHub**, con el contenido de `sandbox/` en la raíz.

## Pasos

1. **Lee los tests y `Workflow.kt`.** ¿Qué hace `run` con cada paso? ¿Qué expresiones sabe evaluar? ¿Por qué ya pasan `theStepsBuildASignedRelease` y `aWrongPasswordStopsTheRelease`?
2. **Cuándo** (teoría 04, apartado 3): solo `push` de etiquetas `v*`. Pasa `itRunsOnVersionTagsOnly`.
3. **Quién** (teoría 04, apartado 4, y teoría 01, apartado 4): `environment: release` en el job, y `permissions` con `contents: read`. Pasan `theJobWaitsForTheReleaseEnvironment` y `theTokenCanOnlyRead`.
4. **La clave** (teoría 04, apartado 2): el secreto `UPLOAD_KEYSTORE` en `env:` del paso, y `base64 --decode` a `"$RUNNER_TEMP/upload.jks"`. Pasa `theKeyStaysOutOfTheWorkspace`.
5. **Las contraseñas**: `ORG_GRADLE_PROJECT_uploadStorePassword`, `…KeyAlias` y `…KeyPassword` en `env:` del paso de Gradle; la ruta de la clave, con `-PuploadStoreFile`. Ninguna `${{ }}` dentro de un `run`. Pasa `noExpressionsInsideTheScripts`.
6. **El artefacto** (teoría 03, apartado 3): el APK (`app/build/outputs/apk/field/release/app-field-release.apk`), no la carpeta, con `if-no-files-found: error`. Ponle de nombre `bitacora-${{ github.ref_name }}`: en `with:` sí se puede. Pasa `theUploadFailsWithoutAnApk`.
7. `./gradlew test`: 8 de 8. Después, `./gradlew build`.
8. **En tu repositorio**:
   - Crea una clave de subida de prueba con `keytool` (fuera del repositorio), el entorno `release` y los tres secretos (teoría 04, apartado 1).
   - Push a `main`: ¿se ejecuta algo?
   - `git tag v1.0.0 && git push origin v1.0.0`: ¿cuánto tarda? En el log, ¿cómo salen las variables del paso de Gradle? Descarga el artefacto y comprueba la firma con `apksigner verify --print-certs`.
   - Pon la regla de etiquetas `v*` al entorno (teoría 04, apartado 4). Cambia en una rama `on:` para que se dispare con un push a esa rama: ¿qué pasa? (Después, borra la rama.)
   - Cambia el secreto `UPLOAD_STORE_PASSWORD` por uno malo y crea `v1.0.1`: ¿qué paso falla, con qué mensaje? ¿Hay artefacto?
9. **`NOTAS.md`** (en `starter/`): lo del paso 8, y por qué cada uno de los tres errores del workflow de partida era un problema (la clave en el workspace, los secretos en el script, la carpeta como artefacto).

## 🧯 Si algo sale mal

| Síntoma | Qué hacer |
| --- | --- |
| `Este test no sabe evaluar ${{ … }}` | Una expresión que `Workflow.kt` no conoce dentro de `run` o de `env`. En `env` solo `secrets.*`, `github.*` y `runner.temp` de la lista |
| `theStepsBuildASignedRelease`: «Falló el paso» | El log del paso sale en el mensaje. ¿`$RUNNER_TEMP` entre comillas? ¿La ruta de la clave llega entera a `-PuploadStoreFile`? |
| `El APK no está firmado con la clave de subida` | Gradle no recibió las cuatro propiedades: sin `uploadStoreFile` la release sale sin firmar (`app/build.gradle.kts`) |
| `theKeyStaysOutOfTheWorkspace`: «No está en $RUNNER_TEMP» | Se decodificó en otro sitio, o con otro nombre fuera de `RUNNER_TEMP` |
| `El paso de subida busca …` | El `path` del artefacto no es la ruta del APK de field release |
| En GitHub: `Branch "…" is not allowed to deploy to release` | Es la regla de etiquetas haciendo su trabajo |
| En GitHub: `Failed to read key upload from store "…/upload.jks": Tag number over 30 is not supported` | La clave llegó vacía: un secreto que no existe vale `""`, sin error, y `base64 --decode` de nada da un archivo de 0 bytes (🔬 medido en local). ¿Está el secreto en el entorno `release` y el job tiene `environment: release`? ¿Coincide el nombre? |

## Entrega

Los 8 tests en verde, `./gradlew build` en verde, y `NOTAS.md` con el paso 9.
