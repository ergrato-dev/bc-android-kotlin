# Firmar en CI

> En la semana 20 la clave de subida salió del repositorio: vive en tu máquina, y Gradle la lee de `~/.gradle/gradle.properties`. El runner no tiene tu máquina. Esta teoría explica cómo llega la clave a un job sin que llegue a ningún otro sitio: los **secretos**, los **entornos** que deciden qué ejecución los recibe, y un workflow de release que solo se dispara con una etiqueta.

## 🎯 Objetivos

- Guardar una clave de firma como secreto y llevarla al build sin escribirla en ningún script
- Pasar propiedades de Gradle por variables de entorno
- Proteger la release con un entorno y una regla de etiquetas
- Saber qué ve el log, qué ve un fork y qué queda en el runner

![La clave de subida va como secreto del entorno release; el job la decodifica en RUNNER_TEMP y Gradle la lee por ORG_GRADLE_PROJECT_*; solo una etiqueta v* llega al entorno](../0-assets/03-release.svg)

## 1. Los secretos

Un secreto es un texto cifrado que GitHub guarda y solo entrega a los jobs que lo piden con `${{ secrets.NOMBRE }}`. Se crean en *Settings → Secrets and variables → Actions*, o con `gh`:

```bash
base64 -w0 upload.jks | gh secret set UPLOAD_KEYSTORE --env release
gh secret set UPLOAD_STORE_PASSWORD --env release     # lo pide sin eco
gh secret set UPLOAD_KEY_PASSWORD --env release
```

Un secreto es texto: el `.jks` es binario, así que va en **base64** y el job lo decodifica. Los secretos se leen pero no se ven: ni tú puedes volver a leerlos en la web, solo reemplazarlos.

🔬 En el log, GitHub enmascara el valor de cada secreto que conoce. En el ejercicio 02, el bloque `env:` del paso sale así:

```
  UPLOAD_KEYSTORE: ***
  ORG_GRADLE_PROJECT_uploadStorePassword: ***
  ORG_GRADLE_PROJECT_uploadKeyAlias: upload
  ORG_GRADLE_PROJECT_uploadKeyPassword: ***
```

El enmascarado busca el texto exacto. Si un paso imprime el secreto transformado (en base64 otra vez, troceado, con `xxd`), sale en claro. No confíes en él: no imprimas secretos.

## 2. Del secreto a Gradle, sin pasar por el script

La firma de la Bitácora (semana 20) lee cuatro propiedades de Gradle. Gradle acepta cualquier propiedad como variable de entorno `ORG_GRADLE_PROJECT_<nombre>`, y por eso los nombres no llevan puntos.

```yaml
- name: Decode the upload key
  env:
    UPLOAD_KEYSTORE: ${{ secrets.UPLOAD_KEYSTORE }}
  run: echo "$UPLOAD_KEYSTORE" | base64 --decode > "$RUNNER_TEMP/upload.jks"
- name: Build the release
  env:
    ORG_GRADLE_PROJECT_uploadStorePassword: ${{ secrets.UPLOAD_STORE_PASSWORD }}
    ORG_GRADLE_PROJECT_uploadKeyAlias: upload
    ORG_GRADLE_PROJECT_uploadKeyPassword: ${{ secrets.UPLOAD_KEY_PASSWORD }}
  run: ./gradlew assembleFieldRelease -PuploadStoreFile="$RUNNER_TEMP/upload.jks"
```

Tres decisiones:

| Decisión | Por qué |
| --- | --- |
| Secretos en `env:`, no `${{ secrets.X }}` dentro de `run` | La expresión se sustituye **antes** de ejecutar: el secreto queda escrito en el script que el runner guarda en disco, y una contraseña con `"` o `$` rompe el comando (teoría 01, apartado 3) |
| Contraseñas por `ORG_GRADLE_PROJECT_*`, no `-P` | Lo que va en la línea de comandos lo ve cualquier proceso de la máquina con `ps`. La ruta de la clave no es secreta: `-P` vale |
| La clave en `$RUNNER_TEMP`, no en el workspace | El workspace es lo que se sube (`upload-artifact` con un comodín), se cachea y se lista. `RUNNER_TEMP` es una carpeta temporal del runner, que se vacía al acabar el job |

🔬 Ejecutado en el ejercicio 02: con la contraseña mala, `assembleFieldRelease` falla y no hay APK; con la buena, el APK de `app-field-release.apk` sale firmado por `CN=Bitacora upload` (`apksigner verify --print-certs`), y en el workspace no queda ningún archivo igual a la clave.

## 3. Cuándo se firma

Una release no se firma en cada push. El workflow de release se dispara con una **etiqueta**:

```yaml
on:
  push:
    tags: ["v*"]
```

```bash
git tag v1.0.0 && git push origin v1.0.0
```

🔬 En el ejercicio 02, el push a `main` no dispara nada; la etiqueta `v1.0.0` dispara la release: 2 min 15 s de Gradle en un runner de 2 núcleos sin caché, y un artefacto `bitacora-v1.0.0` de 1 868 881 bytes, que caduca a los 90 días. `${{ github.ref_name }}` es `v1.0.0`: sirve para nombrar el artefacto (fuera de `run`).

## 4. Los entornos

Un secreto del repositorio lo recibe **cualquier** workflow del repositorio que lo pida, en cualquier rama. Alguien con permiso de escritura puede crear una rama con un workflow que imprima `${{ secrets.UPLOAD_KEYSTORE }}` en base64. Un **entorno** (*Settings → Environments*) es un grupo de secretos con reglas sobre quién los recibe:

```yaml
jobs:
  release:
    environment: release
```

| Regla | Qué hace |
| --- | --- |
| Ramas y etiquetas permitidas | Solo los jobs que vienen de esas refs entran en el entorno |
| Revisores obligatorios | El job espera a que alguien lo apruebe en la web |
| Tiempo de espera | El job espera N minutos antes de empezar |

🔬 Con la regla de etiquetas `v*` en el entorno `release`, un job del mismo workflow lanzado desde la rama `try` no llega a empezar (0 pasos):

```
Branch "try" is not allowed to deploy to release due to environment protection rules.
```

🔬 Los revisores obligatorios, en un repositorio **privado** de una cuenta gratuita, no se pueden activar:

```
Failed to create the environment protection rule. Please ensure the billing plan supports the required reviewers protection rule.
```

En un repositorio público, sí. La regla de etiquetas funciona en los dos.

```bash
gh api -X PUT repos/DUENO/REPO/environments/release \
  -F 'deployment_branch_policy[protected_branches]=false' -F 'deployment_branch_policy[custom_branch_policies]=true'
gh api -X POST repos/DUENO/REPO/environments/release/deployment-branch-policies -f name='v*' -f type=tag
```

Una etiqueta la puede crear cualquiera con escritura. Para que solo algunos puedan, las **reglas de etiquetas** del repositorio (*Settings → Rules*): eso es de la organización del equipo, no del workflow.

## 5. Lo que ven los forks

Los PR de un fork **no reciben secretos** (salvo `GITHUB_TOKEN`, de solo lectura). Si el CI de los PR necesitara firmar, fallaría en cada PR de fuera. Por eso el CI construye `debug` y `release` **sin firmar** (la firma de la Bitácora es opcional: sin propiedades, la release sale sin firmar, semana 20), y solo el workflow de release firma.

## 6. ¿Y Play App Signing?

Con Play App Signing (semana 40), la clave que firma lo que instala la gente la guarda Google; tú firmas con la **clave de subida**, la de este workflow. Si se filtra, Google la cambia (revocas la vieja y subes otra). La de la app no se puede cambiar si la pierdes y no la tiene Google. Por eso lo que va a CI es siempre la de subida.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| `${{ secrets.X }}` dentro de `run` | El secreto queda escrito en el script, y un carácter raro rompe el comando |
| `-PuploadStorePassword=…` | La contraseña se ve con `ps` |
| La clave en el workspace | Un `upload-artifact` con `**` o una caché la pueden subir |
| Secretos del repositorio para la release | Cualquier rama puede pedirlos; van en un entorno con regla de etiquetas |
| Firmar en el CI de los PR | Los forks no tienen secretos: fallaría en cada PR de fuera |
| `upload-artifact` sin `if-no-files-found: error` | Si el APK no está, sube nada y el job sale en verde (aviso, no error) |

## 🧪 Comprueba que lo entendiste

1. ¿Por qué el `.jks` va en base64? ¿Qué enmascara GitHub y qué no?
2. ¿Por qué la contraseña por `ORG_GRADLE_PROJECT_*` y la ruta por `-P`?
3. ¿Qué es `RUNNER_TEMP` y por qué la clave va ahí?
4. ¿Qué añade un entorno a un secreto del repositorio? ¿Qué pasó al lanzar la release desde `try`?
5. ¿Por qué el CI de los PR no firma?

---

Siguiente: [05 · Tests instrumentados en CI](05-instrumentados-en-ci.md)
