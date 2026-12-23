# Las claves y la versión

> Google Play identifica cada subida por dos cosas: quién la firma y qué número lleva. La firma ya no es una sola clave, son dos, y perder cada una tiene consecuencias distintas. El número, el `versionCode`, es lo único que Play mira para decidir qué versión es más nueva, y no perdona: uno usado no se repite. Esta teoría separa las dos claves y saca el número de la etiqueta de git.

## 🎯 Objetivos

- Distinguir la clave de subida de la clave de firma de la app
- Saber qué hacer si se pierde cada una
- Derivar el `versionCode` del nombre de la versión, sin mantener dos números

![El AAB va firmado con la clave de subida; Google Play la comprueba, saca los APK y los firma con la clave de la app, que guarda Google; Android solo ve la segunda](../0-assets/03-claves.svg)

## 1. Dos claves

| | Clave de subida (*upload key*) | Clave de firma de la app (*app signing key*) |
| --- | --- | --- |
| Quién la tiene | Tú: tu máquina y el entorno `release` del CI (semana 39) | Google, con **Play App Signing** |
| Qué firma | El AAB que subes | Los APK que instala la gente |
| Quién la comprueba | Play, al subir | Android, al instalar y al actualizar |
| Si se pierde o se filtra | Creas otra y pides el cambio en Play Console | Si la guarda Google, no la pierdes. Si la gestionas tú y la pierdes, no hay arreglo: no puedes actualizar la app |

Según la documentación de Play, las claves de subida y las que aportas tú son RSA de 2048 bits o más, y las que genera Google, RSA de 4096. En una app nueva, deja que la genere Google.

El cambio de la de subida se pide en Play Console, con el certificado en PEM:

```bash
keytool -export -rfc -keystore nueva.jks -alias upload -file upload_certificate.pem
```

### Lo que cambia para tu app

La firma que ve Android **no es la tuya**. Todo lo que dependa de la huella del certificado necesita la de Google, que está en Play Console, en la página de la firma de la app:

- la clave de Maps, restringida por paquete y SHA-1 (semana 27);
- los enlaces verificados (`assetlinks.json`);
- el inicio de sesión con Google.

Es el fallo clásico del primer día: el mapa funciona en tu móvil y sale vacío a quien instala desde Play. Registra las dos huellas.

## 2. versionCode y versionName

- **`versionName`** es para las personas: `1.4.2`. Play no lo compara.
- **`versionCode`** es para las máquinas: un entero positivo, como mucho **2 100 000 000**. Android no instala encima uno más bajo, y Play no acepta uno que ya se subió.

«Que ya se subió» incluye los borradores y las pruebas internas. Si subes el 7, ves un fallo y lo descartas, el siguiente es el 8.

## 3. De la etiqueta al número

Mantener los dos a mano acaba en una release rechazada por no haber sumado uno. Hay tres formas de sacarlo solo:

| De dónde sale | A favor | En contra |
| --- | --- | --- |
| Del nombre de la versión | Se lee al revés; no depende del CI; el mismo commit da el mismo número | Deja un número limitado de intentos por versión |
| Del número de ejecución del CI (`github.run_number`) | Siempre sube | Cambia si cambias de CI o de workflow; en tu máquina no existe |
| De Google Play (`ResolutionStrategy.AUTO` del plugin de la teoría 05) | Nunca choca | El build pregunta a la red: no se puede repetir |

La Bitácora usa el primero:

```
MAYOR.MENOR.PARCHE-rc.N   →   MAYOR MM PP NN
1.4.2-rc.3                →   1 04 02 03
1.4.2                     →   1 04 02 99
```

La definitiva lleva 99, así que va detrás de todas sus candidatas y delante de las de la siguiente. Cabe hasta la 2099.99.99. Con un formato así, lo importante es **rechazar** lo que no cabe: `1.100.0` daría el mismo número que `2.0.0`, y te enterarías al subirla.

En CI, la versión es la etiqueta:

```yaml
run: ./gradlew bundleFieldRelease -Pversion="${GITHUB_REF_NAME#v}"
```

`${GITHUB_REF_NAME#v}` es de bash: el valor sin la `v` del principio. `-P` gana al `version=1.0.0` de `gradle.properties`. 🔬 Con `-Pversion=1.4.2-rc.3`, el manifiesto del AAB dice `versionCode="1040203"` y `versionName="1.4.2-rc.3"`.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Registrar solo la huella de tu clave en Maps | El mapa sale vacío para quien instala desde Play |
| Guardar la clave de subida en un solo sitio | Se puede cambiar, pero hay que pedirlo y esperar. Mejor una copia cifrada |
| `versionCode = 100 * mayor + 10 * menor + parche` | `1.12.0` y `2.2.0` dan 220. La segunda no se puede subir |
| `versionCode` con año, mes, día, hora y minutos | `202612231030` pasa de 2 100 000 000 (y de lo que cabe en un `Int`) |
| Reutilizar el número de un borrador descartado | Play lo rechaza: ya está usado |

## 🧪 Comprueba que lo entendiste

1. Se filtra tu clave de subida. ¿Qué puede hacer quien la tenga y qué haces tú?
2. ¿Por qué el mapa puede fallar solo en la versión de la tienda?
3. ¿Qué `versionCode` tienen `2.0.0-rc.1` y `1.12.0`? ¿Cuál es más nueva para Play?
4. ¿Por qué `versionCode` rechaza `1.100.0` en lugar de calcularlo?

---

Siguiente: [04 · Pistas y despliegue](04-pistas-y-despliegue.md)
