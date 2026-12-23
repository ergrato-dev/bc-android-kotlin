# La defensa

> Diez minutos y tu app delante. No se trata de contar todo lo que has hecho: se trata de que otra persona entienda para quién es, vea que funciona y compruebe que sabes por qué está hecha así.

## 🎯 Objetivos

- Escribir un README que funcione como portada
- Hacer una demostración que no dependa de la suerte
- Responder a «¿y por qué no…?» con una decisión, no con una excusa

## 1. La portada

Quien abre tu repositorio decide en un minuto. En este orden:

1. **Qué es y para quién**, en una frase de tu dominio. «Registro de visitas a cultivos, que funciona sin cobertura», y no «App Android con MVI, Hilt y Room».
2. **Una captura**. Ya las tienes: `app/src/test/screenshots`.
3. **Cómo se construye**: los requisitos y un comando, probados en una carpeta recién clonada.
4. **Cómo está hecha**: el dibujo de los módulos y tres o cuatro decisiones.
5. **Lo que no hace**, y lo que no está comprobado. Es lo que más confianza da.

## 2. Una decisión, en cuatro líneas

Para cada una de las tres o cuatro que cuentes:

- **Qué hacía falta**: «dos personas pueden editar la misma observación sin conexión».
- **Qué elegí**: «gana la última edición».
- **Qué descarté, y por qué**: «preguntar a la persona: en el campo, nadie quiere resolver un conflicto».
- **Qué me cuesta**: «se puede perder un texto. Lo aceptamos porque casi siempre edita quien lo creó».

La cuarta es la que distingue una decisión de una costumbre. Todas cuestan algo.

## 3. La demostración

Cinco minutos, con la **release** instalada, no con la debug:

1. Modo avión. Apunta algo de tu dominio, con foto.
2. Cierra la app del todo y ábrela: sigue ahí.
3. Quita el modo avión: se sincroniza.
4. Algo que casi nadie enseña: letra al máximo, TalkBack o una tableta.
5. La puerta: la ficha de la release y el CI en verde.

Prepara el plan B: un vídeo de la misma demostración. Los emuladores fallan delante de la gente. El flavor `demo` trae observaciones de ejemplo, y no necesita servidor.

## 4. Las preguntas

Quedan cinco minutos para preguntas. Las hace el instructor, u otro aprendiz. Suelen ser de tres tipos:

- **Enséñame**: «¿dónde se decide qué pasa si falla la red?». Abre el archivo, no lo describas.
- **¿Y si…?**: «¿y si llegan diez mil observaciones?». Si no lo has medido, dilo, y di **cómo** lo medirías.
- **Cámbialo**: «añade un nivel de gravedad». Di qué archivos tocarías y qué test se pondría rojo, sin escribirlo.

«No lo sé» es una respuesta buena si va seguida de cómo lo averiguarías. Lo que resta es inventar.

El código que no sabes explicar cuenta como código que no tienes, lo haya escrito quien lo haya escrito.

## 5. Después del bootcamp

Tu app envejece desde mañana. Para que siga viva:

- **Cada semana**: los PR de Dependabot y los avisos de seguridad.
- **Cada mes**: los vitals, y las reseñas si está publicada.
- **Cada año**: el `targetSdk` que pide Play. Lee los cambios de comportamiento **antes** de subirlo.

Lo que este bootcamp no ha cubierto y quizá necesites: compras dentro de la app, notificaciones *push*, Wear OS, Android TV y Auto, NDK, Compose Multiplatform. Tienes la base para entrar en cualquiera por su documentación oficial.

## 🧪 Comprueba que lo entendiste

1. Di qué es tu app en una frase, sin nombrar ninguna tecnología.
2. ¿Qué te cuesta tu decisión sobre los conflictos de sincronización?
3. ¿Qué responderías a «¿funciona con diez mil observaciones?»?

---

Anterior: [04 · El día después](04-el-dia-despues.md) · [Volver a la semana](../README.md)
