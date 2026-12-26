# FĒNXĪ fase 162 — Noticias en orden estricto de impacto vivo

Versión 1.6.6 Alfa, versionCode 163, rama
`fase162-noticias-impacto-estricto` desde la fase 161. Autorizada
por Dujani el 2026-12-25 22:17 CST con agregados 22:18 y 22:19 CST.

## 1. Causa visible
Noticias no estaba ordenada solo por impacto: el grupo de
confirmadas/guardadas/relevantes mandaba antes que el impacto y el
bloque SEC/Congreso rompía el orden, por eso salían 6.5 y 6.8 antes
que 7.0 y 9.0.

## 2. Orden estricto de impacto en toda Noticias
Una sola lista mezclada bajando por decimales 9.0, 7.1, 7.0, 6.9,
6.8, 6.5, sin bloques fijados de SEC, Congreso ni relevantes; las
guardadas quedan marcadas sin saltar el impacto, sin repetir y con
fecha y fuente claras en cada tarjeta.

## 3. Fuera el medidor de sentimiento de Noticias
Se quita el medidor SENTIMIENTO DEL MERCADO miedo/codicia de
Noticias sin quitar la función donde ya vive.

## 4. Fuera el botón de alertas de Noticias
Se quita el botón ACTIVAR ALERTAS DE NOTICIAS debajo del
sentimiento sin quitar las alertas en el apartado Alertas.

## 5. Impacto vivo cada 15 segundos
El impacto se recalcula cada 15 segundos con precio y volumen ya
descargados, sin datos extra, con las fuentes que confirman y la
antigüedad; las noticias nuevas entran cada 60 segundos y al abrir
o refrescar se recalcula al momento. Si una 9.0 ya pasó baja sola a
su nuevo lugar, por ejemplo 6.0, sin borrarse solo por bajar; una
nueva mayor sube. Sin saltos mientras Dujani lee: el nuevo orden se
aplica al volver arriba, refrescar o llegar noticia nueva. Sale solo
la duplicada o vencida de la ventana.

## 6. Cierre de la fase
Rama propia tras la fase 161, compilación y pruebas, firma en
Termux sin leer ni mostrar la contraseña, publicación automática
Latest con el commit junto, APK entregada, nada instalado y
comprobación de Dujani en su RedMagic bajando por Noticias viendo
los impactos sin saltos.
