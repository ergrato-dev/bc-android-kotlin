# Semana 39 — CI/CD con GitHub Actions

> La Bitácora de la semana 38 es segura, rápida y está probada… en tu máquina. Esta semana se construye en otra: cada PR pasa por **GitHub Actions** antes de entrar en `main`, la release firmada sale de una etiqueta sin que la clave de subida toque un script, los tests del dispositivo corren en un emulador del runner con KVM, y **Dependabot** propone las versiones nuevas. Por el camino, el CI encuentra lo que tu máquina tapaba: cinco POM que faltaban en la verificación y una fuga de memoria que solo aparece en la imagen de test.

---

## 🎯 Objetivos de la Semana

Al finalizar esta semana serás capaz de:

- **Escribir** un workflow con los eventos, el runner, los permisos y las acciones fijadas que tocan, y **explicar** por qué cada uno
- **Preparar** Gradle en CI con `setup-gradle`, **decidir** quién escribe la caché y **medir** lo que gana
- **Repartir** el trabajo en jobs y matrices cuando compensa, y **guardar** informes y binarios como artefactos
- **Firmar** una release desde una etiqueta, con los secretos en un entorno y la clave fuera del workspace
- **Ejecutar** tests instrumentados en un emulador del runner con KVM, y **leer** un fallo que solo pasa allí
- **Configurar** Dependabot y **tratar** sus PR sin romper la verificación de dependencias

---

## 📋 Prerrequisitos

- [Semana 38](../week-38-seguridad/README.md) completada.
- Una cuenta de GitHub y `gh` con sesión iniciada (`gh auth status`). Los ejercicios y el proyecto se ejecutan en repositorios tuyos.
- Si tus repositorios son **privados**, minutos de Actions: esta semana gasta unos 2 h de runner entre ejercicios y proyecto (teoría 01, apartado 2). En los públicos, los runners estándar no cuentan.
- El SDK de Android y `ANDROID_HOME`, con `build-tools;36.0.0` (`apksigner`), y la clave de subida de la [semana 20](../week-20-variantes_flavors_y_firma/README.md).

---

## 🗂️ Estructura de la Semana

```
week-39-ci_cd_con_github_actions/
├── README.md                    # este archivo
├── rubrica-evaluacion.md        # cómo se evalúa la semana
├── 0-assets/                    # 5 diagramas SVG
├── 1-teoria/                    # 6 archivos, un concepto cada uno
├── 2-practicas/                 # 2 ejercicios: el primer workflow, y la release en CI
├── 3-proyecto/                  # la capa 38 de tu Bitácora: en CI
├── 4-recursos/                  # webgrafía, ebooks, vídeos
└── 5-glosario/                  # los términos de la semana, A-Z
```

---

## 📝 Contenidos

### Teoría

| Archivo | Tema | Duración |
| ------- | ---- | -------- |
| [01 · GitHub Actions](1-teoria/01-github-actions.md) | Workflows, eventos, jobs y pasos; el runner; contextos y expresiones; `permissions`; fijar las acciones a un SHA | 40 min |
| [02 · Gradle en CI](1-teoria/02-gradle-en-ci.md) | `setup-java` y `setup-gradle`; la caché y quién la escribe; *enhanced* y *basic*; la primera máquina limpia; lo que cuesta | 40 min |
| [03 · Jobs, matrices y artefactos](1-teoria/03-jobs-matrices-y-artefactos.md) | `needs`; matrices y `fail-fast`; artefactos; `concurrency`; el CI como condición para mezclar | 30 min |
| [04 · Firmar en CI](1-teoria/04-firmar-en-ci.md) | Secretos; del secreto a Gradle sin pasar por el script; etiquetas; entornos y sus reglas; los forks | 35 min |
| [05 · Tests instrumentados en CI](1-teoria/05-instrumentados-en-ci.md) | KVM en el runner; el dispositivo gestionado; cuándo ejecutarlos; lo que encontró LeakCanary | 30 min |
| [06 · Dependencias al día](1-teoria/06-dependencias-al-dia.md) | `dependabot.yml`; `groups`; por qué sus PR salen en rojo y qué hacer; Renovate | 25 min |

### Prácticas

| Ejercicio | Qué haces | Duración |
| --------- | --------- | -------- |
| [01 · El primer workflow](2-practicas/ejercicio-01-el_primer_workflow/README.md) | Arreglar el CI de un proyecto de la JVM y medirlo en tu repositorio: sin caché, con caché y en un PR | 1 h 30 min |
| [02 · La release en CI](2-practicas/ejercicio-02-la_release_en_ci/README.md) | Un workflow que firma la release desde una etiqueta, con un entorno, y sus pasos ejecutados en tu máquina | 2 h |

### Proyecto

La Bitácora en CI: el CI en cada PR, la release firmada con cada etiqueta, los instrumentados cada semana con KVM, Dependabot agrupado y `main` protegida.
→ [3-proyecto/README.md](3-proyecto/README.md)

---

## ⏱️ Distribución del Tiempo (14 horas)

| Actividad | Tiempo |
| --------- | ------ |
| Teoría (6 archivos) | 3 h 20 min |
| Ejercicio 01 | 1 h 30 min |
| Ejercicio 02 | 2 h |
| Proyecto | 5 h |
| Recursos y glosario | 1 h 10 min |
| Autoevaluación (cuestionario de la rúbrica) | 1 h |
| **Total** | **14 h** |

---

## 🎩 Trucos y atajos

| Truco | Cómo |
| ----- | ---- |
| El SHA de una versión de una acción | `gh api repos/actions/checkout/commits/v7.0.1 --jq .sha` |
| Los avisos de una acción | `gh api repos/gradle/actions/security-advisories --jq '.[] \| [.ghsa_id, .summary] \| @tsv'` |
| Las últimas ejecuciones | `gh run list --limit 5` y `gh run view <id> --log-failed` |
| Esperar a que acabe una | `gh run watch <id>` |
| Descargar un artefacto | `gh run download <id> -n reports -D informes/` |
| Lanzar un workflow a mano | `gh workflow run instrumented.yml` |
| Un secreto de un entorno | `base64 -w0 upload.jks \| gh secret set UPLOAD_KEYSTORE --env release` |
| La máquina limpia, en la tuya | `GRADLE_USER_HOME=$(mktemp -d) ./gradlew help` |
| Revisar un workflow antes de subirlo | [actionlint](https://github.com/rhysd/actionlint) (`docker run --rm -v "$PWD:/repo" -w /repo rhysd/actionlint:1.7.12`, o el binario de esa versión) |
| Un PR de Dependabot en local | `gh pr checkout <número>` |

---

## 📌 Entregables

1. ✅ Ejercicio 01: `./gradlew test` con 12 de 12 en verde, el workflow ejecutado en tu repositorio y `NOTAS.md` con el paso 9
2. ✅ Ejercicio 02: 8 de 8 en verde, `./gradlew build` en verde, la release ejecutada desde una etiqueta y `NOTAS.md` con el paso 9
3. ✅ Proyecto: rama `week-39` con los tres workflows y `dependabot.yml`; `CiTest` y los tests de la semana 38 en verde; el CI del PR, la release y los instrumentados en verde en GitHub
4. ✅ Pull request `week-39` → `main` mezclado con el CI en verde, y `week-39-notes` → `main` con el README
5. ✅ Cuestionario de la [rúbrica](rubrica-evaluacion.md) respondido antes de mirar las respuestas

---

## ✅ Verificación

En cada `starter/` (ejercicios y proyecto), con `ANDROID_HOME` definida:

```bash
./gradlew test
```

Los starters compilan y los tests nuevos empiezan en rojo. Al terminar, `./gradlew build` tiene que acabar con `BUILD SUCCESSFUL`. Lo que los tests no pueden comprobar (que el workflow se ejecute, cuánto tarda, qué guarda la caché) se ve en la pestaña *Actions* de tu repositorio.

---

## 🔗 Navegación

| Anterior | Actual | Siguiente |
| -------- | ------ | --------- |
| [Semana 38](../week-38-seguridad/README.md) | **Semana 39** | [Semana 40](../week-40-aab_y_play_console/README.md) |

← [Volver al inicio del bootcamp](../../README.md)
