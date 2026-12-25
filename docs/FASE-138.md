# Fase 138 — Letra pequeña, verdes arriba y rojas abajo, texto oculto

Tres puntos de la captura de Dujani (2026-12-24): la imagen se ve
perfecta, pero la letra de las mini ventanas debe ser un 40 % más
pequeña para que las ventanas sean aún más pequeñas y se distinga a
qué vela pertenecen; todas las verdes arriba y todas las rojas
abajo; y ocultar las palabras «15M · 240 VELAS REALES ·
SINCRONIZADO hora · INDICADORES, ALGORITMOS Y NOTICIAS CON LA VELA
ACTIVA», que no son necesarias para mostrar.

- Letra: `textSize` de las mini ventanas al 60 % (de
  `ancho * .018` acotado 15–23 a acotado 9–13.8), alto, relleno
  horizontal, esquinas y borde escalados igual; la línea sigue
  señalando la vela de cada mini ventana.
- Verdes/rojas: `organizar136` coloca las de compra en la mitad
  superior de la gráfica y las de venta en la mitad inferior, sin
  cruzar al lado contrario, organizadas en tandas intermitentes
  sin amontonar ni encimar, con la vela de la derecha siempre
  visible.
- Texto oculto: fuera el renglón de temporalidad/velas/
  sincronizado sobre la gráfica; la sincronización de velas,
  indicadores, algoritmos y noticias sigue corriendo por dentro.
- Versión 1.4.2-fase138, versionCode 139. Nada instalado por
  Muse; su captura en el RedMagic manda, no perfecto ni 1:1.
