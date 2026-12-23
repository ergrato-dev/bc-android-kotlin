# Publicar desde el CI

> El workflow de la semana 39 deja un AAB firmado como artefacto. Falta el último paso: que llegue a Play sin que nadie lo arrastre a una web. Esta teoría monta **Gradle Play Publisher**, decide qué puede hacer una máquina y qué tiene que decidir una persona, y enseña hasta dónde se llega sin cuenta de Google Play.

## 🎯 Objetivos

- Configurar Gradle Play Publisher para una sola variante
- Dar al CI una credencial con los permisos justos
- Subir el mismo AAB que se construyó, como borrador, a la pista interna

![La etiqueta construye y firma el AAB, que se guarda como artefacto; el mismo archivo se sube a la pista interna como borrador; una persona lo revisa y lo promueve](../0-assets/05-publicar.svg)

## 1. El plugin

[Gradle Play Publisher](https://github.com/Triple-T/gradle-play-publisher) (GPP) habla con la API de Google Play desde Gradle. La 4 es la que admite AGP 9. 🔬 La 4.1.1 funciona con AGP 9.4.1 y Gradle 9.8.2.

```kotlin
import com.github.triplet.gradle.androidpublisher.ReleaseStatus

play {
    enabled = false
    track = "internal"
    releaseStatus = ReleaseStatus.DRAFT
    defaultToAppBundles = true
}

android {
    playConfigs {
        register("fieldRelease") { enabled = true }
    }
}
```

| Línea | Por qué |
| --- | --- |
| `enabled = false` y `fieldRelease` encendida | El plugin crea tareas para cada variante que no es de debug. En la Bitácora también lo son las dos de los benchmarks (semana 36), y no se publican |
| `track = "internal"` | Es el valor por defecto. Escrito, para que un cambio se vea en el diff |
| `DRAFT` | El valor por defecto es `COMPLETED`: la subida se lanza sola |
| `defaultToAppBundles` | Sin esto, `publish` sube un APK |

Las tareas siguen los nombres de AGP: `publishFieldReleaseBundle`, `publishFieldReleaseListing` (la ficha, teoría 06), `promoteFieldReleaseArtifact`.

## 2. La credencial

El plugin entra con una **cuenta de servicio** de Google Cloud, invitada en Play Console (*Usuarios y permisos*) como si fuera una persona. Dale permiso para **esta app** y para **las pistas de prueba**, no para producción: si se filtra, lo peor que puede hacer es subir un borrador.

Su clave es un JSON. Va en un secreto del entorno `release` y llega por una variable que GPP lee sola:

```yaml
env:
  ANDROID_PUBLISHER_CREDENTIALS: ${{ secrets.ANDROID_PUBLISHER_CREDENTIALS }}
```

No pongas `serviceAccountCredentials.set(file("clave.json"))`: ese archivo acaba en el repositorio. Si tu organización tiene Google Cloud, GPP también admite *Application Default Credentials*: con la federación de identidades de GitHub no hay ninguna clave que guardar.

🔬 Sin credencial:

```
Execution failed for task ':app:publishFieldReleaseBundle'
> No credentials specified. Please read our docs for more details
```

## 3. El paso del workflow

```yaml
- name: Upload the draft to the internal track
  if: ${{ vars.PLAY_PUBLISH == 'true' }}
  env:
    ANDROID_PUBLISHER_CREDENTIALS: ${{ secrets.ANDROID_PUBLISHER_CREDENTIALS }}
  run: ./gradlew publishFieldReleaseBundle --artifact-dir app/build/outputs/bundle/fieldRelease
```

- **`--artifact-dir`**: sube el AAB que ya está construido. 🔬 Con la opción, Gradle no ejecuta `bundleFieldRelease`. Lo que se publica es, byte a byte, lo que quedó como artefacto, y el paso no necesita la clave de firma.
- **`vars.PLAY_PUBLISH`** es una *variable* del repositorio, no un secreto. Sin cuenta de Play no existe, y el paso se salta en verde.
- Va **después** de `upload-artifact`: si Play rechaza la subida, el AAB no se pierde.

## 4. Máquina y persona

| Lo hace el CI | Lo decide una persona |
| --- | --- |
| Construir, firmar, probar | Lanzar el borrador a los probadores |
| Subir a la interna como borrador | Pasar a producción, y a qué porcentaje |
| Subir las notas de la versión | Subir el porcentaje, o parar |

Promover también es un comando, y **no reconstruye nada**: mueve la versión que ya se probó.

```bash
./gradlew promoteFieldReleaseArtifact --from-track internal --promote-track production \
  --release-status inProgress --user-fraction .01
./gradlew promoteFieldReleaseArtifact --update production --user-fraction .05
./gradlew promoteFieldReleaseArtifact --update production --release-status completed
```

El 100 % es `completed`: una fracción de 1.0 no es válida.

## 5. La primera vez

La API no puede crear una app. La primera subida se hace **a mano**, en Play Console, y a partir de ahí puede el plugin. Con una cuenta de Play (de pago, una vez), el orden es: crear la app, subir el primer AAB a la interna, rellenar la ficha y las declaraciones, crear la cuenta de servicio y poner `PLAY_PUBLISH` a `true`.

En el bootcamp no hace falta cuenta. El workflow queda escrito, la configuración probada, y el último paso, apagado. Lo que se ha comprobado aquí llega hasta «No credentials specified»; **la subida real no está medida**.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Dejar `releaseStatus` por defecto | `COMPLETED`: cada etiqueta llega a los probadores sin que nadie la mire |
| Cuenta de servicio con permiso para todo | Quien robe el JSON publica en producción |
| Reconstruir para producción | Se publica algo que nadie ha probado. Se promueve |
| `./gradlew publish` | Sube el AAB **y la ficha**: un texto a medias en la rama acaba en la tienda |
| El JSON en el repositorio, «es privado» | Está en cada clon y en el historial. Se revoca y se crea otro |

## 🧪 Comprueba que lo entendiste

1. ¿Qué pasaría en la Bitácora sin `enabled = false`?
2. ¿Por qué `--artifact-dir` en vez de dejar que el plugin construya?
3. ¿Qué permisos le das a la cuenta de servicio, y por qué no todos?
4. ¿Por qué se promueve y no se vuelve a construir?

---

Siguiente: [06 · La ficha y las declaraciones](06-la-ficha-y-las-declaraciones.md)
