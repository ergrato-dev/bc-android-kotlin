# Lista de seguridad

Antes de publicar, cada control tiene una evidencia: el test que lo comprueba, el archivo donde se ve o, si no aplica,
por qué. «Está bien» no es una evidencia. Los archivos van entre comillas invertidas, con su ruta desde la raíz:
`CapstoneTest` comprueba que existen.

| # | Control | Evidencia |
| - | ------- | --------- |
| 1 | Los secretos no están en el repositorio ni en el APK | |
| 2 | El token se guarda cifrado con una clave del Keystore | |
| 3 | El token no entra en las copias ni en el paso a otro móvil | |
| 4 | Todo el tráfico va por HTTPS | |
| 5 | Los pines tienen reserva y caducan | |
| 6 | Los certificados del usuario solo valen en debug | |
| 7 | Solo se exporta lo que se tiene que abrir desde fuera | |
| 8 | Los datos que llegan por un enlace se validan | |
| 9 | La app pide los permisos justos, y están declarados | |
| 10 | La release no es depurable y no lleva herramientas de debug | |
| 11 | Las dependencias se verifican y no tienen avisos sin responder | |
| 12 | El CI no puede escribir en el repositorio ni enseña la clave | |

## Lo que no cubre

<!-- Qué riesgos conoces y aceptas, y por qué. -->
