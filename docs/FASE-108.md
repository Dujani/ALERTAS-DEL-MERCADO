# Fase 108 — Idiomas ya no congela la aplicación

© 2026 Dujani. Todos los derechos reservados.

- Causa: al abrir Idiomas (es-MX) el catálogo completo se
  calculaba en el hilo principal (cientos de locales con nombre
  nativo y en español) y la lista dibujaba de golpe todas las
  placas industriales en una columna con scroll.
- Corrección en `ajustes/Idioma.kt`: catálogo calculado fuera
  del hilo principal (`Dispatchers.Default`), cacheado una sola
  vez, con «CARGANDO IDIOMAS…» mientras llega; lista perezosa
  `LazyColumn` que solo dibuja las placas visibles.
- Sin quitar ningún idioma ni función: variantes regionales,
  idiomas ISO, buscador, traducción de interfaz y
  PRÓXIMAMENTE rojo donde no hay modelo, igual que antes.
- QR de Dujani dentro de la app: Binance Pay
  `https://app.binance.com/uni-qr/3qAnXWSX` y PayPal
  `https://www.paypal.com/qrcodes/p2pqrc/Q6WA869PUZZKA`,
  decodificados de sus imágenes; cada actualización los trae
  puestos sin pegarlos manualmente. Enlaces públicos de
  recepción, sin acceso a sus cuentas. El QR cripto usa la
  dirección de la red si está guardada y, si no, el enlace
  Binance Pay (quien dona elige la moneda en Binance).
- Lista de monedas: icono oficial de la moneda a la
  izquierda y, a la derecha, solo el nombre oficial de la
  cadena tal cual lo publica Binance, sin texto extra.
- Solo buscador en monedas e idiomas, sin lista larga: los
  resultados aparecen al escribir.
- Versión 1.1.93-fase108, versionCode 110, APK solo en el chat,
  sin release y sin instalar, como ordenó Dujani.
