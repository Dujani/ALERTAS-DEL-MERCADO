# Fase 59 — Eliminar alerta con confirmación

- Botón ELIMINAR industrial en cada alerta creada de la lista
  principal (P006), en rojo con placas/relieve/colores.
- Al tocarlo se abre confirmación industrial (placa octogonal,
  textura de acero, marco mecanizado) con la descripción de la
  alerta y botones CANCELAR / ELIMINAR.
- Cancelar (o tocar fuera) conserva la alerta intacta; solo
  ELIMINAR ejecuta el borrado real en Room y la lista se
  recarga sin esa alerta.
- La misma confirmación protege los borrados de reglas
  (Fase37) y de reglas de noticias: ya no hay borrado directo
  sin confirmación en la interfaz.
- Pruebas: Fase59Test (texto de confirmación y que solo se
  borra si se confirma).
- Versión: Alertas de mercados v1.1.44 Alfa, versionCode 61.

## Tarjetas y ventana de instalar (capturas 2026-12-21)
- Causa raíz: el shader AGSL cobre (alpha 0.94) tapaba el fondo
  gris de las tarjetas BTC/ETH/SOL y su `fillMaxSize` estiraba
  la placa de la ventana de actualización a todo el alto,
  dejándola enorme, vacía y recortada.
- Corrección: base del shader gris grafito con acento naranja
  sutil solo en foco/bordes, contorno naranja en Placa43 y
  `matchParentSize` en FondoShaderOmega para que el fondo
  nunca estire tarjeta ni ventana.
- Gráfica de extremo a extremo: Spark43 ya no es fija de
  92 dp; ocupa todo el ancho de la tarjeta y las velas se
  reparten del borde izquierdo al derecho. Igual en
  Grafico43 (detalle).
