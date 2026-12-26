# Proyecto — La versión 1.0.0

⏱️ 7 h · Capa 41, y última, del [proyecto hilo conductor](../../../docs/proyecto-hilo-conductor.md).

<!-- uso-ia:inicio -->
> [!IMPORTANT]
> **Declara el uso de IA.** Tu entrega incluye un archivo `USO-IA.md`, también si no usaste IA. Sin él
> no se evalúa. Copia la [plantilla](../../../docs/plantillas/USO-IA.md) y lee la [política de uso de IA](../../../docs/uso-de-ia.md).
<!-- uso-ia:fin -->

## Qué construyes

La 1.0.0 de tu Bitácora: firmada, comprobada, explicada y etiquetada. Hay poco código nuevo, y todo está en el build:

- **La puerta**: `./gradlew checkFieldRelease` mira el APK y el AAB que vas a publicar. Si no pueden salir, dice todos los motivos; si pueden, escribe su ficha.
- **`CHANGELOG.md`**: qué cambia para quien usa la app.
- **`docs/seguridad.md`**: doce controles, cada uno con su evidencia.
- **La release**: `v1.0.0-rc.1` y después `v1.0.0`, construidas por el CI, con un borrador en la pista interna si tienes cuenta.
- **La portada y la defensa.**

```
build-logic/src/main/kotlin/ReleaseRules.kt     las reglas, sin Gradle
build-logic/src/main/kotlin/CheckRelease.kt     la tarea: lee los archivos y pregunta a las reglas
app/build/reports/release/fieldRelease.properties    la ficha
CHANGELOG.md · README.md · docs/seguridad.md
```

## Dónde trabajas

En **tu repositorio**, rama `week-42`, a partir de lo que entregaste en la semana 41. El `starter/` es la Bitácora de la semana 41 resuelta. Trae ya, además:

- `build-logic/src/main/kotlin/ReleaseRules.kt`, con dos funciones por escribir, y `ReleaseRulesTest` (7 tests);
- `src/test/kotlin/CapstoneTest.kt` (6 tests), que construye la release;
- `docs/seguridad.md`, con los controles y sin evidencias;
- `apksig` en el catálogo y en `build-logic`: la biblioteca con la que `apksigner` lee las firmas. Es de AGP y ya estaba en la verificación.

Con el starter fallan 5 de `ReleaseRulesTest` (los otros dos pasan porque una puerta vacía deja salir a cualquiera), y 5 de `CapstoneTest` (`theGateIsNotPartOfBuild` pasa: todavía no hay puerta). Los tests del raíz no se ejecutan hasta que pasan los de `build-logic`: empieza por ahí. Copia esos archivos a tu repositorio.

## Pasos

1. **Congela** (teoría 01): en tu README, qué hace la 1.0.0 y qué no. Repasa tus dos fases más flojas (teoría 02).
2. **Las reglas** (teoría 03, apartado 3): `releaseProblems` y `changes`. `./gradlew -p build-logic test`.
3. **La tarea** `CheckRelease` (teoría 03, apartados 2 y 4), registrada en `bitacora.android-application.gradle.kts` para las variantes `release`:
   - entradas: el APK, el AAB, el mapping, el perfil del repositorio, `CHANGELOG.md`, el `namespace` y el presupuesto (2 500 000 bytes);
   - el firmante sale de `ApkVerifier.Builder(apk).build().verify()`;
   - el perfil vale si el archivo tiene reglas de tu paquete **y** el APK lleva `assets/dexopt/baseline.prof`: el de las bibliotecas está siempre;
   - salida: un `.properties` con `version`, `versionCode`, `signer.sha256`, `apk.sha256`, `aab.sha256`, `mapping.sha256` y los tamaños.
4. **`CHANGELOG.md`**: la entrada `## [1.0.0]`, para quien usa la app. «Migrar a Hilt» no va; «se puede apuntar sin cobertura» sí.
5. **`docs/seguridad.md`**: una evidencia por control. Si un control no aplica a tu dominio, di por qué. Añade los que tenga tu app y no estén.
6. **El workflow**: `release.yml` pasa por la puerta **antes** de subir el artefacto, y la ficha va dentro. Pasan los 6 de `CapstoneTest`.
7. **Provoca el fallo**: `./gradlew checkFieldRelease -Pversion=9.9.9`, sin clave. ¿Dice todo lo que falta? Apaga `isMinifyEnabled` y `isShrinkResources` y repite.
8. **El perfil**: vuelve a generarlo con `./gradlew :app:generateBaselineProfile` (semana 36, unos 10 minutos con KVM). El que hay es de antes de la seguridad y de KMP.
9. PR `week-42` → `main`, con el CI en verde, y la candidata:

   ```bash
   git tag -a v1.0.0-rc.1 -m "1.0.0-rc.1"
   git push origin v1.0.0-rc.1
   ```

   Descarga el artefacto, comprueba `sha256sum` con la ficha e **instala ese APK** en un móvil o en un emulador. Recorre la demostración de la teoría 05. Si algo falla, `rc.2`.
10. **La portada** (teoría 05): el README. Prueba las instrucciones en una carpeta recién clonada.
11. `v1.0.0`, sobre el mismo commit que la última candidata. Crea la *release* en GitHub con el texto del `CHANGELOG.md`, y **guarda el mapping y la ficha con ella**: los artefactos de Actions caducan.
12. **La defensa**: 5 minutos de demostración y 5 de preguntas.

**Tu dominio**: el nombre, los textos, el icono, los niveles y las reglas son los de tu dominio. Si tu `namespace` no es `dev.bitacora`, la puerta lo recibe como entrada y no hay que tocarla.

## Criterios

Los de la [rúbrica](../rubrica-evaluacion.md):

- la puerta mira los archivos de verdad, declara todo lo que lee y cuenta todos los problemas;
- la `v1.0.0` la ha construido el CI, y su ficha coincide con el artefacto;
- cada control de seguridad tiene una evidencia que se puede abrir;
- otra persona construye la app siguiendo solo el README;
- `CapstoneTest`, `ReleaseRulesTest` y los tests anteriores en verde, sin warnings de Kotlin.

## Pistas

- `Unresolved reference 'SingleArtifact'`: `import com.android.build.api.artifact.SingleArtifact`, en la primera línea del script.
- `getBuiltArtifactsLoader()` va en una propiedad `@get:Internal`: no es un dato, es quien lo lee.
- Si falta el perfil y Gradle falla antes que tu tarea: `@InputFiles` en lugar de `@InputFile`.
- La `1.0.0-rc.1` usa la entrada `## [1.0.0]`: quita el sufijo antes de buscar.
- La firma de un APK sin firmar no es una excepción: `isVerified` es `false`.
- `checkFieldRelease` no existe y hay `checkFieldReleaseAarMetadata` y otras parecidas: son de AGP.
- La puerta sale `UP-TO-DATE` al cambiar `CHANGELOG.md`: lo lees sin declararlo.
- `CapstoneTest` construye la release varias veces: tarda varios minutos. Las reglas, en `ReleaseRulesTest`, segundos.
