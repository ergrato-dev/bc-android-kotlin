# La ficha y las declaraciones

> El AAB está subido, y todavía no se puede publicar: faltan los textos, las imágenes y las declaraciones. La que más problemas da es **Seguridad de los datos**, porque responde de lo que hace tu código y también de lo que hacen tus SDK. Esta teoría pone la ficha en el repositorio, saca las respuestas del código, y repasa la API objetivo y las dos bibliotecas de Play que hablan con el usuario desde dentro de la app.

## 🎯 Objetivos

- Guardar la ficha y las notas con el código, y comprobar sus límites
- Rellenar *Seguridad de los datos* a partir del manifiesto y de la red
- Saber cuándo caduca un `targetSdk`
- Decidir si la app necesita actualizaciones o reseñas dentro de la app

## 1. La ficha, en el repositorio

```
app/src/main/play/
  default-language.txt                      es-ES
  listings/es-ES/title.txt                  30 caracteres
  listings/es-ES/short-description.txt      80
  listings/es-ES/full-description.txt       4000
  listings/es-ES/graphics/icon/1.png        512 × 512, hasta 1024 KB
  release-notes/es-ES/default.txt           500
```

`publishFieldReleaseListing` la sube. Con la ficha en git, un cambio pasa por un PR, y un test comprueba los límites antes que Play. Si la app ya existe, `bootstrapListing` descarga lo que hay (y **borra** la carpeta `play` que tuvieras).

También hacen falta un **gráfico destacado** (1024 × 500, sin transparencia) y de 2 a 8 **capturas** de móvil (cada lado, de 320 a 3840 px). Las capturas tienen que ser de la app de verdad.

## 2. Seguridad de los datos

El formulario pregunta qué datos **recopila** la app y cuáles **comparte**:

- **Recopilar** es sacar el dato del móvil, tú o un SDK. Lo que se queda en el móvil no cuenta.
- **Compartir** es pasarlo a un tercero. Un proveedor que lo trata solo por encargo tuyo no cuenta como compartir.
- Se declara también si va **cifrado en tránsito** y si el usuario puede **pedir que se borre**.

Es obligatorio en cualquier app con una versión en prueba cerrada, abierta o producción; una que solo está en la interna no lo necesita.

Las respuestas salen del código:

| Pregunta | Dónde se mira en la Bitácora |
| --- | --- |
| ¿Qué sale del móvil? | `RemoteObservation` (semana 31): descripción, nivel, latitud y longitud. **La foto no**: se queda en `files/photos` |
| ¿Qué puede leer? | Los permisos del manifiesto **fusionado**, que incluye los de los SDK |
| ¿Cifrado? | `network_security_config` (semana 38) |
| ¿Se puede borrar? | Borrar una observación la borra en el servidor (semana 32) |
| ¿Y los SDK? | La página de cada uno: el de Maps publica qué recopila |

La Bitácora guarda sus respuestas en `app/data-safety.yml`, y `PlayTest` falla si el manifiesto pide un permiso de datos que no está declarado. No es un formato de Google: es una nota con un test. El test ve permisos, no lo que mandas por la red; un campo nuevo en `RemoteObservation` lo tiene que ver quien revise el PR.

Declarar mal no es un despiste sin consecuencias: Play puede bloquear actualizaciones o retirar la app. Y hace falta una **política de privacidad** publicada en una URL.

## 3. La API objetivo

Play exige un `targetSdk` reciente. En diciembre de 2026:

- apps nuevas y **actualizaciones**: API 36 (Android 16), desde el 31 de agosto de 2026;
- apps que ya están y no se actualizan: API 35 o más. Por debajo, dejan de ofrecerse a usuarios nuevos con un Android más reciente que su objetivo.

El requisito sube cada año. La Bitácora tiene 36: cumple hoy, y el año que viene hará falta otra subida, con sus cambios de comportamiento. Ponlo en el calendario, no en la lista de urgencias.

## 4. Actualizar desde dentro

Quien tiene las actualizaciones automáticas apagadas puede llevar meses con una versión vieja. La biblioteca de *in-app updates* (`com.google.android.play:app-update`) la ofrece dentro de la app:

| Modo | Qué ve el usuario | Para qué |
| --- | --- | --- |
| Flexible | Un aviso; se descarga mientras sigue usando la app | Casi siempre |
| Inmediato | Una pantalla completa: actualiza o no sigue | Una versión que ya no puede hablar con el servidor, o un fallo de seguridad |

```kotlin
val manager = AppUpdateManagerFactory.create(context)
manager.appUpdateInfo.addOnSuccessListener { info ->
    val urgent = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && info.updatePriority() >= 4
    if (urgent && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
        manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.defaultOptions(AppUpdateType.IMMEDIATE))
    }
}
```

La prioridad (de 0 a 5) la pones **al publicar** esa versión (`updatePriority` en GPP), y no se puede cambiar después. Solo funciona en apps instaladas desde Play.

## 5. Pedir una reseña

La biblioteca de *in-app review* (`com.google.android.play:review`) abre la tarjeta de las estrellas sin salir de la app. Tiene una **cuota** que Google no publica: puedes llamar y que no salga nada, y la API no te lo dice. De ahí las reglas:

- Pídela **después de algo que ha salido bien** (la décima observación enviada), no al abrir.
- **Nunca** detrás de un botón «Valóranos»: puede no hacer nada. El botón, a la página de la tienda.
- No preguntes antes «¿te gusta la app?» para mandar solo a los contentos: va contra las normas.

La Bitácora no usa ninguna de las dos. Es una app de trabajo con pocos usuarios, y añadirlas sin cuenta de Play sería código que nadie puede probar.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Declarar «no recopila datos» porque «solo va a nuestro servidor» | Eso es recopilar |
| Mirar solo tu manifiesto | Un SDK añade permisos y manda datos. El que cuenta es el fusionado |
| Capturas de un diseño que ya no existe | Es motivo de rechazo, y de una estrella |
| Un `targetSdk` que se deja para cuando avise Play | El día del límite no puedes sacar ni un arreglo urgente |
| Esperar a que `launchReviewFlow` diga si salió la tarjeta | No lo dice, a propósito |

## 🧪 Comprueba que lo entendiste

1. ¿La Bitácora recopila fotos? ¿Y la ubicación? ¿Dónde lo miras?
2. ¿Qué detecta el test de `data-safety.yml` y qué se le escapa?
3. Tu app tiene `targetSdk` 35 en diciembre de 2026. ¿Puede seguir en la tienda? ¿Puedes actualizarla?
4. ¿Cuándo usarías una actualización inmediata?
5. ¿Por qué no se pone un botón que llame a la API de reseñas?

---

Siguiente: [las prácticas](../2-practicas/ejercicio-01-lo_que_se_descarga/README.md)
