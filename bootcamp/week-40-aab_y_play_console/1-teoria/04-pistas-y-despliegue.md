# Pistas y despliegue

> Publicar no es un botón que da la versión a todo el mundo. Es una serie de pistas, de la más cerrada a la más abierta, y al final un porcentaje que sube si los números acompañan. Esta teoría explica quién recibe qué, qué hace y qué no hace parar un despliegue, y con qué datos se decide.

## 🎯 Objetivos

- Elegir la pista para cada versión
- Predecir qué `versionCode` recibe un usuario
- Decidir si un despliegue sube, espera o se para

![Una versión pasa de la pista interna a la cerrada, a la abierta y a producción; en producción sube del 1 % al 100 % y en cada escalón se miran los cierres y los ANR](../0-assets/04-despliegue.svg)

## 1. Las pistas

| Pista | Quién | Para qué |
| --- | --- | --- |
| Interna | Hasta 100 personas, por correo | Cada release candidata: es lo primero que se sube |
| Cerrada | Listas de correo o grupos de Google; puede haber varias | Clientes o usuarios de confianza |
| Abierta | Quien quiera apuntarse; el límite, si lo pones, es de 1000 o más | Una beta pública |
| Producción | Todo el mundo | La de verdad |

Si tu cuenta de desarrollador es **personal y posterior al 13 de noviembre de 2023**, no puedes ir directo a producción: antes, una prueba cerrada con al menos **12 probadores** apuntados durante **14 días** seguidos. Cuéntalo en el calendario.

## 2. Qué recibe cada uno

Un usuario puede recibir lo de producción y lo de las pistas en las que está. De todo eso, Play le da el **`versionCode` más alto**. Dos consecuencias:

- Si producción adelanta a la prueba cerrada, los probadores pasan a la de producción. La prueba no «se rompe»: ha quedado tapada (*shadowed*).
- Nadie baja de versión. Volver atrás es publicar el código viejo **con un número más alto**.

## 3. El despliegue escalonado

Una actualización se puede dar a un porcentaje. Según la documentación de Play:

- solo para **actualizaciones**: la primera publicación va a todos;
- el porcentaje no sube solo: lo subes tú;
- a quien le toca no se le avisa de que es parte de un despliegue;
- **parar** (*halt*) significa que nadie más la recibe. Quien ya la tiene, se queda con ella.

Lo último es lo que más sorprende. Parar no es deshacer: si la versión borra datos, los usuarios del 5 % ya la tienen, y lo que necesitan es la siguiente, arreglada. Por eso el primer escalón es pequeño.

Cómo elige Play a los usuarios no está documentado. En el ejercicio 02 lo haces con un *hash* del usuario y la versión, que da las propiedades que se necesitan: siempre la misma respuesta, quien entra no sale al subir, y en cada versión empiezan otros.

## 4. Con qué se decide

**Android vitals** (en Play Console) mide lo que pasa en los móviles de la gente. Play tiene umbrales de *mal comportamiento*, sobre los usuarios activos de un día:

| Medida | Umbral global | En un modelo de móvil |
| --- | --- | --- |
| Usuarios que sufren un cierre | 1,09 % | 8 % |
| Usuarios que sufren un ANR | 0,47 % | 8 % |

Pasarlos hace que la app sea **menos visible** en la tienda. Play evalúa, en general, los últimos 28 días.

Para un despliegue, son el límite, no el objetivo. Compara la versión nueva **con la anterior**: si los cierres pasan del 0,1 % al 0,6 %, estás lejos del umbral y tienes un fallo nuevo.

Y mira **cuántos usuarios** hay detrás del porcentaje. Un cierre entre 40 personas es un 2,5 %, y no dice nada. Con el 1 % de una app pequeña, se espera más días o se empieza en un 20 %.

## 5. Un plan

1. Etiqueta `v1.4.2-rc.1`: el CI la sube a la **interna**, como borrador (teoría 05). El equipo la usa un día.
2. Los fallos dan `rc.2`, `rc.3`. Sin fallos, etiqueta `v1.4.2`.
3. Producción al **1 %**, y los vitals al día siguiente. Después 5, 20, 50 y 100 %.
4. Si algo va mal, se para. Se arregla y sale la `1.4.3`, que empieza otra vez por el 1 %.

No la lances un viernes: los vitals tardan en llegar, y alguien tiene que mirarlos.

## ⚠️ Errores comunes

| Error | Qué pasa |
| --- | --- |
| Creer que parar desinstala | Quien la tiene la conserva. Hace falta una versión nueva |
| Querer volver a la 1.4.1 | Su `versionCode` es más bajo: nadie la recibe. Se publica su código como 1.4.3 |
| Probar en cerrada con un código más bajo que producción | Los probadores reciben producción, y nadie prueba nada |
| Decidir con 30 usuarios | Un cierre suelto parece un desastre, y cero cierres no prueban nada |
| Dejar la primera publicación para el último día | Hay revisión, y con cuenta personal nueva, 14 días de prueba antes |

## 🧪 Comprueba que lo entendiste

1. Producción tiene la 130 y la prueba cerrada la 110. ¿Qué recibe un probador?
2. Paras un despliegue al 5 %. ¿Qué pasa con quien ya la tiene, y con los demás? ¿Qué haces ahora?
3. La versión nueva tiene un 0,6 % de cierres y la anterior un 0,1 %. ¿Subes?
4. ¿Por qué no se puede hacer un despliegue al 10 % de una app nueva?

---

Siguiente: [05 · Publicar desde el CI](05-publicar-desde-el-ci.md)
