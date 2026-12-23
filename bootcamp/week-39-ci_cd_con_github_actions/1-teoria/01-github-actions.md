# GitHub Actions

> Hasta ahora, «el build pasa» quería decir «pasa en mi máquina», con mi `~/.gradle`, mi SDK y mi JDK. Un servidor de integración continua (CI) construye cada cambio en una máquina que no es la tuya, antes de que llegue a `main`, y deja el resultado en el pull request. En GitHub ese servidor es **GitHub Actions**. Esta teoría explica de qué está hecho un workflow, en qué máquina se ejecuta, qué puede hacer su token y por qué cada acción se fija a un commit.

## 🎯 Objetivos

- Leer un workflow: eventos, jobs, pasos, `uses` y `run`
- Saber en qué máquina corre un job y qué trae
- Usar contextos y expresiones, y saber dónde no ponerlas
- Dar al `GITHUB_TOKEN` solo lo que necesita
- Fijar las acciones a un commit, y saber por qué una etiqueta no basta

![Un push dispara el workflow; cada job pide un runner limpio y ejecuta sus pasos en orden; el resultado vuelve al pull request](../0-assets/01-workflow.svg)

## 1. Un workflow

Un workflow es un archivo YAML en `.github/workflows/` **en la raíz del repositorio** (en una subcarpeta, GitHub no lo ve: por eso los ejercicios de esta semana se suben a un repositorio propio).

```yaml
name: CI

on:                                  # cuándo
  pull_request:
  push:
    branches: [main]

permissions:                         # qué puede hacer el token
  contents: read

jobs:
  build:                             # un job = una máquina
    runs-on: ubuntu-24.04
    timeout-minutes: 20
    steps:                           # en orden, en la misma máquina
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
      - run: ./gradlew build
```

| Pieza | Qué es |
| --- | --- |
| `on` | Los eventos: `push`, `pull_request`, `schedule` (cron, en UTC), `workflow_dispatch` (a mano), `push` de etiquetas… Cada uno se puede filtrar por ramas, etiquetas o rutas |
| `jobs` | Cada job pide un runner **nuevo y vacío**. Los jobs corren en paralelo salvo que uno diga `needs:` (teoría 03) |
| `steps` | Se ejecutan en orden en el mismo runner y comparten el disco. Un paso que falla para el job (salvo `if:`) |
| `uses` | Una **acción**: código de otro repositorio (`dueño/repo@ref`), con sus entradas en `with:` |
| `run` | Un script de shell. En Linux, `bash --noprofile --norc -eo pipefail`: un comando que falla, o un fallo en medio de una tubería, para el paso |

`on: push` sin más se ejecuta en cada push a **cualquier** rama, y no en los pull request de un fork. Lo normal en un repositorio con PR es `pull_request` (el código de la rama, mezclado con `main`) y `push` solo a `main` (lo que ya entró). Así cada cambio se construye una vez en el PR y otra al entrar.

> **YAML y `on`.** En YAML 1.1, `on` es el booleano `true`. 🔬 Con PyYAML (1.1), `on: push` se lee `{True: 'push'}`. GitHub lo lee como clave, y los tests de esta semana usan `snakeyaml-engine`, que es YAML 1.2 y también. Si un día lees un workflow con otra herramienta y desaparece `on`, es eso.

## 2. El runner

`runs-on` elige la máquina. Las de GitHub (*hosted runners*) son máquinas virtuales que se crean para el job y se tiran al acabar: no queda nada de una ejecución a la siguiente, salvo lo que guardes en la caché o en un artefacto.

🔬 Medido en `ubuntu-24.04`, en un repositorio **privado** (el 21 de noviembre de 2026):

| | |
| --- | --- |
| CPU y memoria | 2 núcleos, 7 GB de RAM y 2 GB de swap. Según la documentación de GitHub, en los repositorios **públicos** son 4 núcleos y 16 GB |
| Disco | 72 GB, 13 GB libres |
| Java | Temurin 8, 11, 17, 21 y 25 en `/usr/lib/jvm`, con `JAVA_HOME_<N>_X64`; `setup-java` con `java-version: 21` pone la 21.0.13 en `JAVA_HOME` |
| Android | `ANDROID_HOME=/usr/local/lib/android/sdk`, con `build-tools` 34.0.0 a 37.0.0 y `platforms` android-34 a android-37.2 (con las ext y las beta). La Bitácora compila contra la 37 y usa `build-tools` 36.0.0: está todo |

Los minutos: en los repositorios públicos, los runners estándar no cuentan; en los privados, el plan trae una cuota al mes y un job de Linux gasta 1 minuto por minuto. Un job colgado sigue gastando hasta el límite por defecto, **6 horas**: por eso `timeout-minutes` en cada job.

`ubuntu-latest` es una etiqueta que GitHub mueve a la imagen nueva cuando quiere. 🔬 La imagen trae el SDK y el JDK que trae: si cambia, tu build cambia sin que cambie tu repositorio. Con `ubuntu-24.04` el cambio lo decides tú.

🔬 El workflow de partida del ejercicio 01 pide Java 17 y el proyecto tiene `jvmToolchain(21)`, y compila: Gradle encuentra el JDK 21 que trae la imagen. Funciona porque la imagen lo trae, no porque el workflow lo pida. Con `java-version: 21`, el JDK de Gradle y el de la toolchain son el mismo.

## 3. Contextos y expresiones

Entre `${{ }}` va una **expresión**, que GitHub evalúa **antes** de ejecutar el paso. Los datos salen de **contextos**: `github` (el evento, la rama, el commit), `secrets`, `env`, `runner`, `matrix`, `inputs`, `steps`…

```yaml
cache-read-only: ${{ github.ref != 'refs/heads/main' }}   # true salvo en main
if: ${{ !cancelled() }}                                    # también si un paso anterior falló
```

| Función de estado | Cuándo se ejecuta el paso |
| --- | --- |
| (ninguna) = `success()` | Si todo lo anterior fue bien |
| `failure()` | Solo si algo falló |
| `!cancelled()` | Siempre, salvo si se canceló la ejecución |
| `always()` | Siempre, incluso cancelada: GitHub recomienda `!cancelled()` |

**Dónde no:** dentro de un `run`. GitHub sustituye el texto antes de que bash lo vea, así que lo que valga la expresión **se convierte en código**. Si es algo que controla otra persona (el título de un PR, el nombre de una rama), puede cerrar la comilla y añadir comandos: es la **inyección de scripts**. Y si es un secreto, queda escrito en el script que se guarda en el runner. Lo seguro es pasarlo por `env:` y leer la variable:

```yaml
- env:
    TITLE: ${{ github.event.pull_request.title }}
  run: echo "$TITLE"
```

## 4. El `GITHUB_TOKEN` y `permissions`

Cada job recibe un token del repositorio. `actions/checkout` lo usa para clonar, y cualquier paso puede leerlo. 🔬 En el log sale como `token: ***`: GitHub enmascara los secretos que conoce. Lo que **puede hacer** depende de `permissions`. Sin esa clave, se aplica la configuración del repositorio, que en repositorios antiguos es escritura en casi todo.

```yaml
permissions:
  contents: read     # clonar; nada más
```

Al poner una, las demás quedan en `none`. Se puede poner arriba (todo el workflow) y abrir en un job concreto lo que necesite (`contents: write` para crear una release, `pull-requests: write` para comentar). Mínimo privilegio: si un paso se tuerce, lo que puede romper es lo que el token deja.

Los pull request **de un fork** se ejecutan con un token de solo lectura y **sin secretos**: el código del PR no es tuyo. `pull_request_target` sí da secretos, porque se ejecuta con el workflow de `main`… y si ese workflow hace checkout del código del PR y lo ejecuta, le das los secretos al fork. En este bootcamp no se usa.

## 5. Fijar las acciones

`uses: actions/checkout@v4` pide lo que **hoy** apunte la etiqueta `v4`. Una etiqueta se mueve: el dueño (o quien le robe la cuenta) puede apuntarla a otro commit, y tu workflow ejecuta ese código con tu token y tus secretos. Un SHA de 40 caracteres no se mueve:

```bash
gh api repos/actions/checkout/commits/v7.0.1 --jq .sha
# 3d3c42e5aac5ba805825da76410c181273ba90b1
```

```yaml
- uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
```

El comentario no es decoración: Dependabot lo lee y lo actualiza junto con el SHA (teoría 06).

Fijar no te libra de **actualizar**. 🔬 El 28 de octubre de 2026 salió GHSA-chpw-2mqm-95cc: con `gradle/actions/dependency-submission` hasta la 6.4.0, un PR de un fork podía obtener el `GITHUB_TOKEN`. La 6.4.1 lo corrige. Un SHA fijo de la 6.4.0 seguiría siendo vulnerable para siempre. Antes de fijar una versión, se mira como una dependencia más:

```bash
gh api repos/gradle/actions/security-advisories --jq '.[] | [.ghsa_id, .summary] | @tsv'
```

🔬 Y lo viejo avisa: el workflow de partida del ejercicio 01, con `actions/setup-java@v4`, deja en el resumen `setup-java v4 is deprecated and will no longer receive updates. Please migrate to actions/setup-java@v5.`

Las versiones que usa esta semana, revisadas el 21 de noviembre de 2026 (sin avisos abiertos):

| Acción | Versión | SHA |
| --- | --- | --- |
| `actions/checkout` | v7.0.1 | `3d3c42e5aac5ba805825da76410c181273ba90b1` |
| `actions/setup-java` | v6.3.0 | `d1374f8ac74474200d16ef8ecee22c7ae7a51880` |
| `gradle/actions/setup-gradle` | v6.4.1 | `8da46b539cd8fe6ab27ca75128919a18d757604c` |
| `actions/upload-artifact` | v7.0.2 | `cf430e030ddbb5b0abf93d22962f4752f3646cd9` |

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| El workflow en una subcarpeta | GitHub solo lee `.github/workflows/` de la raíz |
| `on: push` en un repositorio con PR | Cada rama se construye en cada push, y los PR de un fork, nunca |
| `runs-on: ubuntu-latest` | La imagen cambia sin que cambie tu repositorio |
| Sin `timeout-minutes` | Un build colgado gasta hasta 6 horas de minutos |
| Sin `permissions` | El token tiene lo que diga el repositorio, a menudo escritura |
| `${{ … }}` dentro de `run` | Inyección de scripts, y secretos escritos en el script |
| `uses: dueño/accion@v4` | La etiqueta se mueve; fija el SHA y deja la versión en un comentario |

## 🧪 Comprueba que lo entendiste

1. ¿Qué comparten dos pasos del mismo job, y qué dos jobs del mismo workflow?
2. ¿Por qué `pull_request` y `push` a `main`, y no `on: push`?
3. ¿Qué pasa con `${{ github.event.pull_request.title }}` dentro de un `run`? ¿Cómo se hace bien?
4. ¿Qué puede hacer el token con `permissions: contents: read`? ¿Y sin `permissions`?
5. ¿Por qué un SHA y no `@v6`? ¿Te protege el SHA de GHSA-chpw-2mqm-95cc?

---

Siguiente: [02 · Gradle en CI](02-gradle-en-ci.md)
