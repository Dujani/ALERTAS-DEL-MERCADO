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
- Versión 1.1.93-fase108, versionCode 110, APK solo en el chat,
  sin release y sin instalar, como ordenó Dujani.
