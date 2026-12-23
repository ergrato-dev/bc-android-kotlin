# Webgrafía — Semana 39

| Recurso | Para qué |
| --- | --- |
| [GitHub Actions: sintaxis de workflows](https://docs.github.com/actions/reference/workflows-and-actions/workflow-syntax) | Cada clave de un workflow: `on`, `permissions`, `concurrency`, `jobs`, `strategy`, `timeout-minutes` |
| [Eventos que disparan workflows](https://docs.github.com/actions/reference/workflows-and-actions/events-that-trigger-workflows) | `push`, `pull_request`, `schedule`, `workflow_dispatch` y sus filtros |
| [Contextos y expresiones](https://docs.github.com/actions/reference/workflows-and-actions/contexts) | `github`, `secrets`, `runner`, `matrix` y las funciones de estado |
| [Seguridad en GitHub Actions](https://docs.github.com/actions/reference/security/secure-use) | Inyección de scripts, fijar acciones a un SHA, secretos y `GITHUB_TOKEN` |
| [Permisos del `GITHUB_TOKEN`](https://docs.github.com/actions/reference/workflows-and-actions/workflow-syntax#permissions) | Qué da cada permiso y qué queda en `none` |
| [Runners de GitHub](https://docs.github.com/actions/reference/runners/github-hosted-runners) | CPU, memoria y disco de cada imagen, públicos y privados |
| [Imagen `ubuntu-24.04`](https://github.com/actions/runner-images/blob/main/images/ubuntu/Ubuntu2404-Readme.md) | Lo que trae instalado: JDK, SDK de Android, herramientas |
| [Entornos](https://docs.github.com/actions/how-tos/deploy/configure-and-manage-deployments/manage-environments) | Secretos por entorno, ramas y etiquetas permitidas, revisores |
| [Artefactos](https://docs.github.com/actions/tutorials/store-and-share-data) | `upload-artifact`, retención y descarga con `gh run download` |
| [`setup-gradle`](https://github.com/gradle/actions/blob/main/docs/setup-gradle.md) | La caché de Gradle User Home, el modo de solo lectura, la limpieza y los proveedores *enhanced* y *basic* |
| [Gradle en CI: la caché de configuración y la de build](https://docs.gradle.org/current/userguide/build_cache.html) | Qué se puede reutilizar entre ejecuciones y entre máquinas |
| [Verificación de dependencias](https://docs.gradle.org/current/userguide/dependency_verification.html) | `--write-verification-metadata` y por qué una máquina limpia ve lo que la tuya no |
| [Gradle Managed Devices](https://developer.android.com/studio/test/managed-devices) | Emuladores que crea Gradle, y cómo se usan en CI |
| [Aceleración del emulador en Linux](https://developer.android.com/studio/run/emulator-acceleration#vm-linux) | KVM, y cómo comprobar que está |
| [Dependabot: configuración](https://docs.github.com/code-security/dependabot/working-with-dependabot/dependabot-options-reference) | `package-ecosystem`, `groups`, `ignore`, `schedule` |
| [Renovate](https://docs.renovatebot.com/) | La alternativa a Dependabot, con más control sobre agrupar y automatizar |
| [actionlint](https://github.com/rhysd/actionlint) | Comprueba un workflow antes de subirlo: sintaxis, expresiones y fallos de shell |
