# Jobs, matrices y artefactos

> Un job que lo hace todo es fácil de escribir y lento de leer: cuando falla, hay que bajar por el log hasta encontrar qué. Esta teoría reparte el trabajo en jobs que corren a la vez, repite uno con distintos valores (una **matriz**), guarda lo que hace falta mirar después (los **artefactos**), cancela lo que ya no sirve y convierte el resultado en una condición para mezclar.

## 🎯 Objetivos

- Repartir un workflow en jobs y ordenarlos con `needs`
- Repetir un job con una matriz, y saber cuándo compensa
- Subir informes y binarios como artefactos, y descargarlos
- Cancelar ejecuciones viejas con `concurrency`
- Exigir el CI en verde antes de mezclar un PR

## 1. Jobs en paralelo, y `needs`

Cada job tiene su runner. Dos jobs sin `needs` empiezan a la vez:

```yaml
jobs:
  test:
    runs-on: ubuntu-24.04
    steps: [...]
  lint:
    runs-on: ubuntu-24.04
    steps: [...]
  report:
    needs: [test, lint]          # espera a los dos
    if: ${{ !cancelled() }}      # y se ejecuta aunque alguno falle
    runs-on: ubuntu-24.04
    steps: [...]
```

Lo que **no** comparten: el disco. Cada job hace su checkout, su `setup-gradle` y configura el build otra vez. Repartir compensa cuando las partes son largas e independientes; si son cortas, el arranque se come lo ganado. Y cada job cuenta sus minutos: dos jobs de 10 minutos a la vez acaban antes que uno de 20, pero gastan lo mismo (o más, por el arranque).

## 2. Una matriz

Una matriz repite un job con cada combinación de valores:

```yaml
jobs:
  unit:
    strategy:
      fail-fast: false
      matrix:
        flavor: [Demo, Field]
    runs-on: ubuntu-24.04
    steps:
      - ...
      - run: ./gradlew test${{ matrix.flavor }}DebugUnitTest
```

| Clave | Qué hace |
| --- | --- |
| `matrix` | Cada valor (o combinación, si hay varias claves) es un job |
| `fail-fast` | `true` por defecto: si uno falla, cancela los demás. Con `false` ves todos los resultados |
| `max-parallel` | Cuántos a la vez |
| `include` / `exclude` | Añadir o quitar combinaciones concretas |

`${{ matrix.flavor }}` dentro de `run` es una expresión dentro de un script, y en la teoría 01 dijimos que no. Aquí el valor lo escribes tú en el workflow, no llega de fuera: no hay inyección posible. Aun así, por costumbre, `env:`.

Para qué sirve en Android: un sabor por job, varias versiones de la API en los tests instrumentados (teoría 05), o varios sistemas operativos en una biblioteca. Para qué no: para partir un `./gradlew build` en trozos sin motivo.

🔬 En la Bitácora, con la caché de `main`, el job entero tarda poco más que sus partes fijas: `setup-gradle` restaurando la caché, 39 s; `./gradlew build -x :test`, 2 min 4 s; subir los informes y guardar la caché, unos 20 s más. Partirlo en dos jobs paga dos veces los 39 s y la configuración del build, y cada mitad sigue necesitando casi todo el grafo (la app depende de todos los módulos). Sin caché (18 min), repartir ayudaría, pero ese caso es el primero de cada semana, no el de cada PR. La Bitácora usa un job.

## 3. Artefactos

Lo que hace un job desaparece con su runner. Lo que quieras mirar después, se sube:

```yaml
- uses: actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2
  if: ${{ !cancelled() }}
  with:
    name: reports
    path: |
      **/build/reports/
      **/build/test-results/
    retention-days: 14
```

- `if: ${{ !cancelled() }}`: los informes hacen falta **sobre todo** cuando algo falla. Sin `if`, el paso solo se ejecuta si todo fue bien.
- `retention-days`: 🔬 por defecto, 90 días (un artefacto subido el 21 de noviembre caduca el 19 de febrero). Cuentan para el almacenamiento del plan.
- `if-no-files-found`: `warn` por defecto. Para un binario que **tiene** que estar (la release), `error`.
- Dos jobs de una matriz no pueden subir un artefacto con el mismo `name`: ponle `${{ matrix.flavor }}`.

Se descargan desde la página de la ejecución, o:

```bash
gh run download <id> -n reports -D informes/
```

🔬 Medido en el ejercicio 02: el APK de la release, en un artefacto de 1 868 881 bytes (`zip`), descargado con `gh run download` y verificado con `apksigner`. Con varias rutas, el artefacto quita la parte común: en la release de la Bitácora, `app/build/outputs/` desaparece y quedan `apk/field/release/app-field-release.apk` (2 268 413 bytes), `bundle/fieldRelease/app-field-release.aab` (5 512 992) y `mapping/fieldRelease/mapping.txt` (43 046 468); el zip, 10 832 679.

## 4. `concurrency`

Si empujas dos commits seguidos a un PR, se lanzan dos ejecuciones. La primera ya no sirve:

```yaml
concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: ${{ github.event_name == 'pull_request' }}
```

Cada `group` tiene como mucho una ejecución en marcha. Con `cancel-in-progress`, la nueva cancela la vieja; sin él, la nueva espera. En `main` conviene que **no** se cancele: cada commit que entra debería tener su resultado (y escribir su caché). En los PR, sí.

## 5. El CI como condición para mezclar

Un CI en rojo que se puede mezclar igual es un aviso, no una regla. En *Settings → Rules → Rulesets* (o *Branches*) se protege `main`:

- **Require a pull request before merging**: nada entra en `main` sin PR.
- **Require status checks to pass**: eliges los jobs (por su nombre: `build`, `unit (Field)`…) que tienen que estar en verde.

🔬 Un ruleset así en un repositorio **privado** de una cuenta gratuita se crea y se cumple. Un `git push` directo a `main`:

```
 ! [remote rejected] main -> main (push declined due to repository rule violations)
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
```

Si cambias el nombre de un job, la regla sigue esperando el viejo, que no llega nunca: el PR se queda en *Expected — Waiting for status to be reported*. Al renombrar un job, actualiza la regla.

Un job que se salta con `if:` cuenta como **superado** para la regla. Un workflow que no se lanza (por un filtro de `paths:`), no cuenta: la regla espera para siempre. Por eso los filtros de rutas van en los pasos o en los jobs, no en el `on` de un workflow obligatorio.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Repartir un build corto en muchos jobs | Cada uno paga checkout, caché y configuración: más minutos y no más rápido |
| `fail-fast` por defecto en una matriz | Un fallo cancela los demás y no sabes si también fallaban |
| Subir informes sin `if: ${{ !cancelled() }}` | Solo se suben cuando todo va bien, que es cuando no los quieres |
| Dos jobs de una matriz suben el mismo `name` | El segundo falla al subir |
| `cancel-in-progress: true` también en `main` | Commits de `main` sin resultado y sin caché |
| Renombrar un job obligatorio | El PR espera un check que ya no existe |

## 🧪 Comprueba que lo entendiste

1. ¿Qué comparten dos jobs del mismo workflow? ¿Cuándo compensa repartir?
2. ¿Qué hace `fail-fast: false` y por qué lo quieres casi siempre?
3. ¿Por qué `if: ${{ !cancelled() }}` en la subida de informes? ¿Cuánto duran los artefactos?
4. ¿Qué hace `concurrency` con `cancel-in-progress` solo en los PR?
5. ¿Qué pasa si renombras un job que es obligatorio para mezclar?

---

Siguiente: [04 · Firmar en CI](04-firmar-en-ci.md)
