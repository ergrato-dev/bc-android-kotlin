# Rúbrica de Evaluación — Semana 39: CI/CD con GitHub Actions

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
| Desempeño 💪 | 40% | Ejercicios 01 y 02 verificados por `./gradlew test` y ejecutados en GitHub |
| Producto 📦 | 30% | Proyecto semanal: la Bitácora en CI |

**Nota mínima para aprobar**: 70% en cada tipo de evidencia.

---

## 🧠 Conocimiento (30%)

| # | Pregunta | Puntaje |
| - | -------- | ------- |
| 1 | ¿Qué comparten dos pasos de un job, y qué dos jobs de un workflow? ¿Por qué `pull_request` y `push` a `main` en lugar de `on: push`? ¿Qué trae el runner `ubuntu-24.04` de un repositorio privado, y por qué no `ubuntu-latest`? | 10 |
| 2 | ¿Qué pasa con una expresión `${{ }}` dentro de un `run`? ¿Cómo se pasa bien un dato o un secreto a un script? ¿Qué puede hacer el token con `permissions: contents: read`, y sin `permissions`? | 10 |
| 3 | ¿Por qué se fija una acción a un SHA y no a `@v6`? ¿Te libra eso de GHSA-chpw-2mqm-95cc? ¿Cómo sacas el SHA de una versión y cómo miras sus avisos? | 10 |
| 4 | ¿Qué cuatro cosas hace `setup-gradle`? ¿Por qué solo `main` escribe la caché, y qué entradas ve un PR? ¿Qué ahorra la caché de Gradle User Home y qué no? ¿Qué cambia entre `enhanced` y `basic`? | 10 |
| 5 | ¿Por qué el primer build de la Bitácora en CI falló en 27 segundos, si en tu máquina pasaba? ¿Cómo se regenera la verificación para que no vuelva a pasar? | 10 |
| 6 | ¿Cuándo compensa repartir un build en jobs o en una matriz? ¿Qué hace `fail-fast: false`? ¿Por qué los informes con `if: ${{ !cancelled() }}`, y cuánto duran los artefactos? ¿Qué hace `concurrency` con `cancel-in-progress` solo en los PR? | 10 |
| 7 | ¿Por qué el `.jks` va en base64? ¿Por qué las contraseñas por `ORG_GRADLE_PROJECT_*` y la clave en `RUNNER_TEMP`? ¿Qué enmascara GitHub en el log, y qué no? | 10 |
| 8 | ¿Qué añade un entorno a un secreto del repositorio? ¿Qué pasó al lanzar la release desde una rama, y qué al pedir revisores en un repositorio privado gratuito? ¿Por qué el CI de los PR no firma? | 10 |
| 9 | ¿Por qué hace falta la regla de udev para el emulador? ¿Qué descarga Gradle la primera vez que arranca el dispositivo gestionado en el runner? ¿Qué encontró LeakCanary en el CI, de quién era y cómo se trata sin quitar LeakCanary? | 10 |
| 10 | ¿Qué lee Dependabot en la Bitácora? ¿Por qué su PR de guava falla en el CI, y es un fallo de Dependabot? ¿Qué cambió al agrupar? ¿Qué haces antes de mezclar uno, y por qué no se automatiza la verificación? | 10 |

**Total**: 100 puntos → 30% de la nota final.

<details>
<summary>Respuestas</summary>

1. Los pasos comparten el runner y su disco; dos jobs, nada: cada uno tiene su máquina, y se pasan datos por artefactos o salidas. `on: push` construye cada rama en cada push y nunca los PR de un fork; `pull_request` construye el cambio mezclado con `main`, y `push` a `main` lo que ya entró. 2 núcleos, 7 GB de RAM, 13 GB libres, Temurin 8 a 25, el SDK con `build-tools` 34 a 37 y `platforms` 34 a 37.2 (medido). `ubuntu-latest` cambia de imagen cuando GitHub decide, y con ella el SDK y el JDK.
2. Se sustituye antes de ejecutar: el valor se vuelve código (inyección si es de otra persona) o queda escrito en el script (si es un secreto). Por `env:` y leyendo la variable. Clonar y leer el contenido; nada más, el resto queda en `none`. Sin `permissions`, lo que diga el repositorio, a menudo escritura.
3. Una etiqueta se mueve y el SHA no: con la etiqueta, quien la mueva ejecuta su código con tu token. No: la 6.4.0 fijada sigue vulnerable para siempre; hay que actualizar a la 6.4.1. `gh api repos/<dueño>/<repo>/commits/<etiqueta> --jq .sha`, y `gh api repos/<dueño>/<repo>/security-advisories`.
4. Valida el wrapper, restaura `~/.gradle`, resume cada build y guarda la caché al acabar. Una entrada no se sobrescribe y un PR solo ve las suyas y las de `main`: si cada PR guardara, llenaría los 10 GB con entradas que nadie más lee. Ahorra descargas, la distribución y lo preparado; y la caché de build local, que vive en `~/.gradle/caches/build-cache-1`, solo si el proyecto tiene `org.gradle.caching=true`: el ejercicio 01 no la tiene (`4 actionable tasks: 4 executed`), la Bitácora sí (284 de 539 `FROM-CACHE`, de 18 min a 2 min 4 s). `enhanced` es propietario (gratis en públicos, *Free Preview* en privados), por partes y con claves de restauración; `basic` es MIT, una entrada por hash del build, y empieza vacía si cambia un `build.gradle.kts` (1 min 2 s y 26 s en el ejercicio 01, medido).
5. Faltaban en `verification-metadata.xml` cinco POM (BOM y padres) que tu `~/.gradle` ya tenía: con ellos ahí, Gradle no los volvía a verificar y `--write-verification-metadata` no los apuntó. El runner empieza vacío, los descarga y falla. En tu máquina también, con `GRADLE_USER_HOME` vacío (medido). Regenerando con `GRADLE_USER_HOME=$(mktemp -d)`.
6. Cuando las partes son largas e independientes; cada job paga checkout, caché y configuración. Que un fallo no cancele los demás: ves todos los resultados. Los informes hacen falta cuando falla, y sin `if` solo se suben si todo va bien; 90 días por defecto (medido). Un push nuevo a un PR cancela la ejecución vieja; en `main`, cada commit tiene su resultado y su caché.
7. Un secreto es texto y el `.jks` es binario. En la línea de comandos, la contraseña se ve con `ps`; el workspace se sube, se cachea y se lista, `RUNNER_TEMP` no. El valor exacto de cada secreto que conoce (`***`); no si un paso lo imprime transformado (en base64 otra vez, troceado).
8. Reglas sobre quién lo recibe: ramas o etiquetas, revisores, espera. `Branch "try" is not allowed to deploy to release due to environment protection rules.`, y el job no llegó a empezar. `Please ensure the billing plan supports the required reviewers protection rule.` (medidos). Los PR de un fork no reciben secretos: fallaría en cada PR de fuera; la release se firma solo desde una etiqueta.
9. `/dev/kvm` existe pero es `crw-rw----` de `root:kvm` y el usuario del job no puede abrirlo (medido). El emulador 37.3.10 y la imagen AOSP ATD x86_64 de la API 36. Una fuga de la plataforma: `InteractionJankMonitor$Configuration.mContext` retiene la `DecorContext` de la actividad cerrada hasta que vence un mensaje de `FrameTracker`, unos 4 s después del volcado; `NoLeakAssertionFailedError` con 444 431 bytes retenidos (medido, dos veces). Se marca como fuga de biblioteca con un `LibraryLeakReferenceMatcher` en `LeakCanary.config.referenceMatchers`, que LeakCanary 2.14 informa pero no hace fallar.
10. `gradle/libs.versions.toml`, los `build.gradle.kts`, `gradle-wrapper.properties` y los workflows. Cambia una línea del catálogo y no la verificación: `6 artifacts failed verification` (medido). No: es la verificación haciendo su trabajo. Un solo PR con 10 actualizaciones, incluido el wrapper, AGP 9.5.2 y una mayor de wire; los 5 PR sueltos no se cerraron solos. Regenerar en la rama sobre `GRADLE_USER_HOME` vacío, mirar el diff, escanear en OSV y leer las notas. Automatizarlo apunta lo que haya en el repositorio ese día sin que nadie lo mire: anula la verificación.

**Ejercicio 01, paso 9**: (a) Sin caché, 1 min 16 s; `Gradle User Home cache not found. Will initialize empty.` (b) 25 s; restaura dependencias, wrapper, transforms y los DSL; `4 actionable tasks: 4 executed`: el proyecto no activa la caché de build (`org.gradle.caching`), así que no hay salidas que restaurar. (c) 17 s; no guarda: `cache-read-only` es verdadero fuera de `main`. (d) El PR en rojo con el job fallido; el artefacto tiene el informe; la ejecución anterior sale cancelada. (e) `basic`: 1 min 2 s y 26 s (medidos el 21 de noviembre de 2026).

**Ejercicio 02, paso 8**: el push a `main` no dispara nada; la etiqueta, sí: 2 min 15 s de Gradle sin caché, el artefacto de 1 868 881 bytes y la firma `CN=Bitacora upload`. En el log, las contraseñas salen `***` y el alias `upload`. Desde una rama: `Branch "…" is not allowed to deploy to release`. Con la contraseña mala falla el paso de Gradle y no hay artefacto. La clave en el workspace se puede subir o cachear; los secretos en el script quedan escritos en disco y rompen con un carácter raro; la carpeta como artefacto sube lo que haya, o nada, en verde.

</details>

---

## 💪 Desempeño (40%)

### Ejercicio 01 — El primer workflow (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew test`: 12 de 12 en verde | 12 |
| El workflow ejecutado en su repositorio, en `main` y en un PR, en verde (enlace o capturas) | 4 |
| `NOTAS.md`: paso 9, con los tres tiempos y el porqué de cada uno | 4 |
| **Subtotal** | **20** |

### Ejercicio 02 — La release en CI (20 puntos)

| Criterio | Puntaje |
| -------- | ------- |
| `./gradlew test`: 8 de 8 en verde | 12 |
| La release ejecutada en su repositorio desde una etiqueta, con el entorno, su regla y la firma comprobada (revisión) | 4 |
| `NOTAS.md`: paso 9, con el porqué de los tres errores del workflow de partida | 4 |
| **Subtotal** | **20** |

**Total Desempeño**: 40 puntos → 40% de la nota final.

---

## 📦 Producto (30%)

### Proyecto Semanal — La Bitácora en CI

| Criterio | Descripción | Puntaje |
| -------- | ----------- | ------- |
| Compilación | `./gradlew build` en su máquina, sin warnings de Kotlin ni errores de lint, con la caché de configuración activada | 10 |
| Tests | `CiTest` y los tests de la semana 38 en verde; `DeviceTest` en verde en el runner, sin quitar LeakCanary | 20 |
| El CI | En cada PR y en `main`, token de solo lectura, acciones fijadas, caché que solo escribe `main`, informes como artefacto, y en verde en el PR | 20 |
| La release | Solo con etiqueta y desde el entorno `release`, secretos por `env`, clave en `RUNNER_TEMP`, APK, AAB y mapping subidos y firmados con su clave de subida | 20 |
| Adaptación al dominio | README con lo que pide el paso 11: lo que ejecuta el CI y lo que no, los tiempos, la clave, lo que encontró el CI, el PR de Dependabot, y los enlaces | 20 |
| Entrega | Rama `week-39` mezclada por PR con el CI en verde, `main` protegida, y el PR de las notas | 10 |
| **Total** | | **100** |

### Penalizaciones

| Situación | Penalización |
| --------- | ------------ |
| No compila | 0 en Producto |
| Una acción sin fijar a un SHA | -10 |
| `${{ secrets.… }}` dentro de un `run`, o una contraseña con `-P` | -20 |
| La clave de subida (o cualquier `.jks`) en el repositorio o en un artefacto | -30 |
| La release firmada desde una rama, o con secretos del repositorio sin entorno | -15 |
| La caché escrita desde los PR | -5 |
| `DetectLeaksAfterTestSuccess` quitado, o la fuga ignorada sin explicar de quién es | -15 |
| Un PR de Dependabot mezclado en rojo, o la verificación regenerada sin revisar | -20 |
| Un test del starter borrado o debilitado para que pase | -20 |
| Tiempos inventados, sin el enlace a la ejecución | -10 |
| Código copiado de otro dominio | 0 en Producto |

---

## 📅 Fecha de Entrega

- **Ejercicios**: al terminar cada uno; se comprueban con `./gradlew test` y en el repositorio del aprendiz.
- **Proyecto**: 7 días después del inicio de la semana.
- **Formato**: pull request `week-39` → `main` (mezclado con el CI en verde) y `week-39-notes` → `main` en el repositorio del aprendiz.
