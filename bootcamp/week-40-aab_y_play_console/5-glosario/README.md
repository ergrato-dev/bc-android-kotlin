# Glosario — Semana 40

| Término | Definición |
| --- | --- |
| **AAB (Android App Bundle)** | El formato en que se entrega una app a Google Play: todo, separado para poder repartirlo. No se instala |
| **Android vitals** | Las medidas de Google Play sobre lo que pasa en los móviles: cierres, ANR, batería, arranque |
| **ANR** | *Application Not Responding*: la app deja bloqueado el hilo principal y Android ofrece cerrarla |
| **APK maestro** | `base-master.apk`: el código y lo común a todos los móviles |
| **APK universal** | Un solo APK con todas las ABI, densidades e idiomas |
| **`.apks`** | El ZIP que escribe bundletool con los APK de un AAB y su índice |
| **`--artifact-dir`** | Opción de Gradle Play Publisher para subir un archivo ya construido |
| **Borrador (*draft*)** | Una versión subida que nadie recibe hasta que alguien la lanza |
| **`BUNDLE-METADATA`** | La carpeta del AAB con lo que es para Play: el mapping, los símbolos, el perfil |
| **bundletool** | La herramienta que construye el AAB y saca de él los APK; la usan AGP y Google Play |
| **Clave de firma de la app** | La que firma los APK que instala la gente. Con Play App Signing la guarda Google |
| **Clave de subida** | La que firma el AAB que subes. Se puede cambiar si se pierde |
| **Cuenta de servicio** | Una identidad de Google Cloud para programas; con ella entra el CI en Google Play |
| **Despliegue escalonado** | Dar una actualización a un porcentaje de usuarios y subirlo poco a poco |
| **Device-spec** | El JSON que describe un móvil para bundletool: ABI, idiomas, densidad y versión de Android |
| **Ficha** | Lo que se ve en la tienda: título, descripciones, icono, gráfico y capturas |
| **Gradle Play Publisher (GPP)** | El plugin de Gradle que habla con la API de Google Play |
| **In-app review** | La biblioteca que pide una reseña sin salir de la app, con una cuota que no se publica |
| **In-app updates** | La biblioteca que ofrece la actualización dentro de la app, flexible o inmediata |
| **Parar (*halt*)** | Dejar de dar una versión a más usuarios. Quien la tiene la conserva |
| **Pista (*track*)** | El canal de una versión: interna, cerrada, abierta o producción |
| **Play App Signing** | El servicio por el que Google guarda la clave de la app y firma los APK |
| **Promover** | Pasar a otra pista una versión ya subida, sin volver a construirla |
| **Recopilar** | En *Seguridad de los datos*: sacar un dato del móvil, tú o un SDK |
| **Seguridad de los datos** | La declaración de Play sobre qué datos salen del móvil, para qué y cómo se protegen |
| **Split** | Un APK con solo una parte: una ABI, una densidad o un idioma. Se instala junto al maestro |
| **`targetSdk`** | La versión de Android para la que está preparada la app. Play exige una reciente |
| **`userFraction`** | La parte de usuarios de un despliegue, entre 0 y 1 sin incluirlos |
| **`versionCode`** | El entero que decide qué versión es más nueva. Un número usado no se repite |
| **`versionName`** | La versión para las personas. Play no la compara |
