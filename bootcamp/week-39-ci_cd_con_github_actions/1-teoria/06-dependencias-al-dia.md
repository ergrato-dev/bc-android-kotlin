# Dependencias al día

> Desde la semana 9 cada versión de la Bitácora está fijada a mano, y desde la 38 sabemos que una versión vieja puede tener un aviso de seguridad. Fijar sin actualizar es congelar los fallos. **Dependabot** abre un PR cada vez que sale una versión nueva de algo que usas, y el CI dice si se puede mezclar. Esta teoría lo configura para el catálogo de versiones y para las acciones, y explica por qué en la Bitácora sus PR salen en rojo, y qué hacer con ellos.

## 🎯 Objetivos

- Configurar Dependabot para Gradle y para GitHub Actions
- Agrupar las actualizaciones para no tener un PR (y un build) por dependencia
- Entender por qué un PR de Dependabot falla con la verificación de dependencias, y arreglarlo a mano
- Saber qué hace Renovate de otra manera

![Dependabot cambia una línea del catálogo; el CI falla en la verificación; regeneras la verificación en la rama, revisas el diff y OSV, y el CI pasa](../0-assets/04-dependabot.svg)

## 1. `dependabot.yml`

```yaml
# .github/dependabot.yml
version: 2
updates:
  - package-ecosystem: gradle
    directory: /
    schedule:
      interval: weekly
    groups:
      gradle:
        patterns: ["*"]
  - package-ecosystem: github-actions
    directory: /
    schedule:
      interval: weekly
```

| Clave | Qué hace |
| --- | --- |
| `package-ecosystem: gradle` | Lee `gradle/libs.versions.toml`, los `build.gradle.kts` y `gradle-wrapper.properties`, y propone versiones nuevas de lo que encuentra |
| `package-ecosystem: github-actions` | Lee `.github/workflows/` y propone SHA nuevos (con el comentario de la versión, teoría 01) |
| `schedule` | Cada cuánto mira: `daily`, `weekly`, `monthly` |
| `groups` | Junta varias actualizaciones en un solo PR |
| `ignore` | Dependencias o versiones que no quieres que proponga (una mayor que aún no puedes adoptar) |
| `open-pull-requests-limit` | Cuántos PR abiertos a la vez (5 por defecto) |

🔬 Con el archivo sin `groups` en la Bitácora, a los dos minutos de subirlo había 5 PR, uno por dependencia, y cada uno lanzó un `./gradlew build` en el CI:

| PR | Cambio |
| --- | --- |
| #1 | `org.robolectric:robolectric` 4.17 → 4.18.1 |
| #2 | `kotlinx-serialization-bom` 1.12.0 → 1.13.0 |
| #3 | `android-all-instrumented` 16-robolectric-13921718-i7 → 17-robolectric-16653203-i7 |
| #4 | `agp` 9.4.1 → 9.5.2 |
| #5 | `com.google.guava:guava` 33.7.2-jre → 33.8.0-jre |

Las acciones no abrieron ninguno: las cuatro ya estaban en su última versión.

🔬 Con `groups` (todas las de Gradle en el grupo `gradle`), Dependabot abrió **un** PR más, «bump the gradle group with 10 updates»: las cinco de antes y otras cinco que no habían cabido por el límite de 5 PR abiertos:

| Dependencia | De | A |
| --- | --- | --- |
| `gradle-wrapper` | 9.8.2 | 9.9.1 |
| `com.squareup.wire:wire-runtime` | 6.4.7 | 7.2.2 |
| `com.android.tools.build:gradle`, `com.android.application`, `com.android.test` | 9.4.1 | 9.5.2 |
| `com.google.devtools.ksp` | 2.3.13 | 2.3.14 |

Un PR, un build. Pero los cinco PR sueltos **no se cerraron solos**: ciérralos tú al activar `groups`. Y fíjate en lo que mezcla un grupo: una mayor de wire (6 → 7, la que la semana 36 fijó por un aviso), el wrapper (que cambia `gradle-wrapper.jar`, `gradle-wrapper.properties` y los finales de línea de las 112 líneas de `gradlew.bat`) y AGP. Si una rompe, el PR entero está en rojo. Separar en grupos (`patterns: ["com.android*"]`, `update-types: [minor, patch]`) o `ignore` las mayores es la manera de que el grupo se pueda mezclar.

## 2. Por qué salen en rojo

🔬 Cada PR cambia **una línea** de `gradle/libs.versions.toml`, y nada más. El CI del #5, a los 3 min 18 s:

```
* What went wrong:
  6 artifacts failed verification:
    - guava-33.8.0-jre.jar (com.google.guava:guava:33.8.0-jre) from repository MavenRepo
    - guava-33.8.0-jre.module (com.google.guava:guava:33.8.0-jre) from repository MavenRepo
    - guava-parent-33.8.0-jre.pom (com.google.guava:guava-parent:33.8.0-jre) from repository MavenRepo
```

Dependabot no sabe nada de `verification-metadata.xml`: cambia la versión y deja la verificación como estaba. Gradle hace lo que le pediste en la semana 14: no usar nada que no esté apuntado. **Es lo que tiene que pasar.** Un PR que cambiara la versión y apuntara solo las sumas de lo que acaba de descargar estaría diciendo «me fío de lo que haya en Maven Central hoy», que es justo lo que la verificación existe para no decir.

## 3. Qué hacer con un PR de Dependabot

En la rama del PR, en tu máquina:

```bash
gh pr checkout 5
GRADLE_USER_HOME=$(mktemp -d) ./gradlew --write-verification-metadata sha256 --no-build-cache clean help assembleDebug assembleRelease …
git diff --stat gradle/verification-metadata.xml
```

1. **Mira el diff.** ¿Entra solo lo que esperabas (la nueva guava y su padre), o algo más? Una dependencia nueva que no conoces es una pregunta, no un trámite.
2. **Escanéala** con OSV, como en la semana 38: ¿la versión nueva tiene avisos? ¿Arregla alguno?
3. **Lee las notas de la versión** (Dependabot las copia en el PR): ¿hay cambios que rompan algo?
4. **Commit en la rama del PR**, push, y el CI dirá si el resto pasa.

Con `GRADLE_USER_HOME` vacío por lo de la teoría 02: con el tuyo de siempre, lo que ya tenías no se apunta y el CI vuelve a fallar.

Una versión **mayor** (AGP 9 → 10, Kotlin 2 → 3) no es un PR de Dependabot que se mezcla un martes: es trabajo. Si no la vas a adoptar ya, `ignore` con `update-types: ["version-update:semver-major"]` para esa dependencia, y un issue para acordarte.

## 4. Lo que Dependabot no ve

- **Lo que no está escrito**: las dependencias que trae un plugin (la guava 33.4.0-jre del classpath de AGP, semana 16) no aparecen en el catálogo, y Dependabot no propone nada para ellas. El `android-all` de Robolectric sí, porque la Bitácora lo declara (PR #3).
- **Más de lo que cabe**: con el límite por defecto de 5 PR abiertos, lo sexto espera. 🔬 El wrapper, AGP, wire y KSP solo aparecieron al agrupar.
- **Las restricciones** (`constraints`) que pusiste por un aviso: si cambia la versión de la dependencia que los traía, la restricción puede sobrar o quedarse corta.
- **Si el cambio funciona.** Eso lo dice el CI, y por eso Dependabot sin CI es un generador de PR.

## 5. Renovate

[Renovate](https://docs.renovatebot.com/) hace lo mismo con más control: agrupa por reglas, puede mezclar solo los PR que pasan el CI, entiende más formatos y tiene un panel con todo lo pendiente. Se instala como app de GitHub o se ejecuta en un workflow. Para la Bitácora, Dependabot basta: viene con GitHub y no hay nada que instalar. Si un día un proyecto tiene veinte módulos y tres catálogos, Renovate.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Sin `groups` | Un PR y un build completo por dependencia |
| Mezclar un PR de Dependabot en rojo «porque solo cambia una línea» | La verificación falla en `main` para todos |
| Un workflow que regenera la verificación solo en cada PR de Dependabot | Apunta lo que haya en el repositorio ese día, sin que nadie lo mire: anula la verificación |
| Regenerar con tu `~/.gradle` | Lo que ya tenías no se apunta |
| Sin `github-actions` en `dependabot.yml` | Los SHA fijados no se actualizan nunca, y se quedan con sus avisos (teoría 01) |

## 🧪 Comprueba que lo entendiste

1. ¿Qué dos ecosistemas vigila Dependabot en la Bitácora, y qué lee de cada uno?
2. ¿Por qué el PR de guava falla en el CI? ¿Es un fallo de Dependabot?
3. ¿Qué cuatro cosas haces antes de mezclar un PR de Dependabot?
4. ¿Por qué no automatizar la regeneración de la verificación?
5. ¿Qué no ve Dependabot?

---

Volver a la [semana](../README.md)
