# La puerta de la release

> Tienes tests que miran el código y tests que construyen copias del proyecto. Falta uno que mire **los archivos que vas a publicar**, los de verdad, justo antes de que salgan. Es una tarea de Gradle, y junta lo de las semanas 9, 12, 15, 20, 37 y 40.

## 🎯 Objetivos

- Distinguir lo que comprueba un test, lo que comprueba la puerta y lo que decide una persona
- Pedir a AGP los archivos de una variante sin escribir sus rutas
- Separar las reglas de la tarea que las usa

![El código pasa por el CI; la etiqueta construye el APK, el AAB y el mapping, que pasan por la puerta; si cumple, sale con su ficha, y si no, no hay artefacto](../0-assets/02-puerta.svg)

## 1. Tres preguntas distintas

| Quién | Qué pregunta | Cuándo |
| --- | --- | --- |
| Los tests | ¿El código hace lo que debe? | En cada PR |
| La puerta | ¿**Este** APK puede salir? | En cada etiqueta |
| Una persona | ¿Conviene que salga hoy, y a cuántos? | En Play Console |

La puerta no repite los tests. Mira lo que solo se sabe con los archivos delante: quién los firma, cuánto pesan, si llevan el mapping y el perfil, y si alguien ha contado qué cambia.

No cuelga de `check`. En un PR no hay clave de subida, y no debe haberla: la puerta fallaría siempre, y una comprobación que siempre falla se acaba quitando.

## 2. Los archivos, sin rutas

En la semana 15 usaste `onVariants` para **añadir** archivos a una variante. También sirve para **pedir** los que produce:

```kotlin
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val apk = variant.artifacts.get(SingleArtifact.APK)                          // una carpeta
        val bundle = variant.artifacts.get(SingleArtifact.BUNDLE)                    // el .aab
        val mapping = variant.artifacts.get(SingleArtifact.OBFUSCATION_MAPPING_FILE) // sin R8, no hay valor
    }
}
```

Cada uno es un `Provider`. Al conectarlo a una entrada de tu tarea, Gradle sabe además **qué tarea lo construye**: `checkFieldRelease` empaqueta el APK y el AAB sin que escribas un `dependsOn`. Es la misma idea de la semana 9, con archivos de AGP.

El APK llega como carpeta porque una variante puede tener varios. La lee un `BuiltArtifactsLoader` (`variant.artifacts.getBuiltArtifactsLoader()`), que da el archivo, el `versionName` y el `versionCode`. Se llame `app-field-release.apk` o `app-field-release-unsigned.apk`, tu tarea no se entera.

## 3. Las reglas, aparte

La tarea tiene dos trabajos: **reunir** datos de los archivos y **decidir**. Decidir no necesita Gradle:

```kotlin
fun releaseProblems(facts: ReleaseFacts): List<String>
```

Con eso, cada regla se prueba en milisegundos, sin construir un APK. Es lo que hiciste con el *reducer* en la semana 28 y con `versionCode()` en la 40.

Devuelve **todos** los problemas, no el primero. Un build de release tarda minutos: quien lo arregla quiere la lista entera.

## 4. Las entradas que faltan

Una puerta sale mal cuando no se entera de que falta algo. Tres casos en esta:

- **Un mapping que no existe** es un problema que hay que contar, no un fallo de configuración: `@Optional`.
- **Un perfil o un `CHANGELOG.md` que no están**: con `@InputFile`, Gradle falla antes de que tu tarea empiece, y solo dice eso. Con `@InputFiles` admite que falte, y lo cuentas tú con lo demás.
- **Un archivo que la tarea lee y no declara**: la puerta saldría `UP-TO-DATE` con un registro de cambios distinto. Es el error de la semana 9, en el peor sitio.

## 5. La ficha

Si todo está bien, la puerta escribe lo que ha visto:

```properties
application=dev.bitacora.agro
version=1.0.0
versionCode=1000099
signer.sha256=80d579be…
apk.bytes=2268409
apk.sha256=07e5d15c…
aab.bytes=5525538
aab.sha256=d1c1e0c4…
mapping.sha256=b54cce8e…
```

(🔬 La Bitácora de agro resuelta, con una clave de usar y tirar. Los resúmenes van recortados.) Y esto sale con la 9.9.9, sin clave y con R8 apagado:

```
> La 9.9.9 no puede salir:
    - Sin firmar: faltan las propiedades bitacoraStoreFile y las demás de la clave de subida
    - El APK ocupa 14324901 bytes y el presupuesto son 2500000
    - Sin mapping de R8: o no está reducida, o sus trazas no se podrán leer
    - CHANGELOG.md no cuenta nada de la 9.9.9
```

Vale para dos cosas. Quien descarga el APK ejecuta `sha256sum` y sabe si es el mismo. Y dentro de seis meses, cuando llegue una traza de la 1.0.0, el resumen del mapping dice si tienes el bueno.

No es una firma: quien pueda cambiar el APK del artefacto puede cambiar la ficha. Dice que los archivos van juntos, no quién los hizo. De eso responde el certificado.

## 6. Lo que la puerta no ve

- Que la app funcione en un móvil: `build` no la ejecuta. Instala la candidata, siempre.
- Que el perfil sea **actual**. Ve que tiene reglas de tu app; no que sean de las pantallas de hoy.
- Que el registro de cambios diga la verdad.
- Que los datos de la versión anterior sobrevivan. Eso es el test de migración, y una instalación encima de la anterior.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Escribir `build/outputs/apk/field/release/…` en la tarea | No sabe qué tarea lo construye, y una ruta que cambia la rompe |
| Colgar la puerta de `check` | Todos los PR en rojo por una clave que no deben tener |
| Subir el artefacto antes de comprobarlo | Alguien lo descarga y lo instala, aunque el job acabe en rojo |
| Bajar el presupuesto de tamaño «para que pase» | Cámbialo cuando sepas qué ha crecido, y dilo en el commit |

## 🧪 Comprueba que lo entendiste

1. ¿Por qué `checkFieldRelease` construye el APK sin ningún `dependsOn`?
2. ¿Qué cambia entre `@InputFile` e `@InputFiles` si falta `CHANGELOG.md`?
3. La puerta pasa y la app se cierra al abrir. ¿Ha fallado la puerta?
4. ¿Qué demuestra la ficha, y qué no?

---

Anterior: [02 · El mapa del bootcamp](02-el-mapa-del-bootcamp.md) · Siguiente: [04 · El día después](04-el-dia-despues.md)
