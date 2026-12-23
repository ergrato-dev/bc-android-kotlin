# Glosario — Semana 39

| Término | Definición |
| --- | --- |
| **Acción** | Código reutilizable que un paso ejecuta con `uses: dueño/repo@ref`, con sus entradas en `with:` |
| **Artefacto** | Archivos que un job sube para después: informes, APK. Se descargan desde la ejecución o con `gh run download`; 90 días por defecto |
| **ATD (Automated Test Device)** | Imagen de sistema de Android recortada para tests instrumentados, sin apps de Google |
| **`cache-read-only`** | Entrada de `setup-gradle`: restaura la caché pero no guarda. En la Bitácora, verdadero salvo en `main` |
| **CI (integración continua)** | Construir y probar cada cambio en una máquina limpia antes de que entre en la rama principal |
| **`concurrency`** | Grupo de ejecuciones del que solo una está en marcha; con `cancel-in-progress`, la nueva cancela la vieja |
| **Contexto** | Los datos que se leen en una expresión: `github`, `secrets`, `env`, `runner`, `matrix`… |
| **Dependabot** | El servicio de GitHub que abre PR con versiones nuevas de las dependencias y de las acciones |
| **Entorno** | Grupo de secretos con reglas sobre qué jobs los reciben: ramas o etiquetas permitidas, revisores, espera |
| **Evento** | Lo que dispara un workflow: `push`, `pull_request`, `schedule`, `workflow_dispatch`… |
| **Expresión** | Lo que va entre `${{ }}`: GitHub lo evalúa antes de ejecutar el paso |
| **`GITHUB_TOKEN`** | El token del repositorio que recibe cada job; puede lo que diga `permissions` |
| **Gradle User Home** | `~/.gradle`: dependencias descargadas, distribuciones del wrapper, scripts compilados. Lo que guarda la caché de `setup-gradle` |
| **`groups` (Dependabot)** | Junta varias actualizaciones en un solo PR |
| **Inyección de scripts** | Una expresión con datos de otra persona dentro de un `run`: el texto se convierte en código |
| **Job** | Un conjunto de pasos que se ejecuta en un runner propio |
| **KVM** | La virtualización por hardware de Linux que acelera el emulador de Android |
| **Matriz** | `strategy.matrix`: un job que se repite con cada combinación de valores |
| **`ORG_GRADLE_PROJECT_<nombre>`** | Variable de entorno que Gradle lee como la propiedad `<nombre>` |
| **`permissions`** | Lo que puede hacer el `GITHUB_TOKEN`; al poner una, las demás quedan en `none` |
| **Regla de protección** | En un entorno: qué ramas o etiquetas pueden entrar, quién aprueba. En una rama: qué checks tienen que pasar para mezclar |
| **`RUNNER_TEMP`** | Carpeta temporal del runner, fuera del workspace, que se vacía al acabar el job |
| **Runner** | La máquina que ejecuta un job. Los de GitHub se crean para el job y se tiran al acabar |
| **Secreto** | Texto cifrado que GitHub guarda y entrega a los jobs que lo piden; en el log sale como `***` |
| **SHA fijado** | `uses: dueño/repo@<40 hex>`: el commit exacto de una acción, que no se mueve como una etiqueta |
| **`setup-gradle`** | La acción de Gradle que valida el wrapper, restaura y guarda la caché de Gradle User Home y resume cada build |
| **Status check** | El resultado de un job en un PR; una regla de la rama puede exigirlo en verde para mezclar |
| **`workflow_dispatch`** | Evento para lanzar un workflow a mano, desde la web o con `gh workflow run` |
| **Workflow** | Un archivo YAML en `.github/workflows/` de la raíz del repositorio |
| **Workspace** | La carpeta del checkout (`GITHUB_WORKSPACE`), donde trabajan los pasos |
