# Fase 114 — Notificaciones tarjeta exacta

Captura de Dujani `1000517131_0_5j5b.jpg`: las notificaciones
seguían sin el diseño ni la información de sus imágenes 1, 2
y 3 (`1000517074`, `1000517073`, `1000517072`).

## Causa verificada en código

1. `BigPictureStyle` solo muestra la tarjeta al expandir;
   colapsada Android muestra título y texto plano.
2. Sin grupo propio, Android agrupa todas las de FĒNXĪ en
   un solo bloque, contra «una por una».
3. Avisos genéricos (atraso, volumen anormal, resumen)
   caían en la tarjeta NOTICIA vacía o sin datos: placa
   genérica «NOTICIA · MERCADO AFECTADO» con solo el texto.
4. Variaciones con decimales sin formatear
   (`6.2226355...%`) en el texto del aviso.

## Corrección

- Vista personalizada (`RemoteViews` +
  `DecoratedCustomViewStyle`) con la tarjeta exacta de las
  tres imágenes en la notificación colapsada y expandida
  (`res/layout/notificacion_tarjeta114.xml`).
- Grupo único por aviso (`fenxi114-<nanoTime>`): Android
  ya no las agrupa; se abre una por una.
- Formato por tipo real: atraso/prueba/librería MLC →
  placa persistente; fuertes/débiles, resumen y miedo →
  ANÁLISIS IA · SENTIMIENTO con mercados afectados;
  volumen/rango/divergencia/niveles de un mercado →
  tarjeta NOTICIA de ese activo con serie real, fuente,
  variación a dos decimales y Entrada/Objetivo/Stop.
- Datos estructurados desde las cotizaciones reales del
  ciclo (`Alertas101.datosAviso114`), sin inventar: sin
  dato real se declara SIN DATO.
- Prueba `Fase114Test` con los casos de la captura.

Pendiente: comprobación de Dujani en su RedMagic; su
captura manda. Android limita la altura colapsada y la
expandida, así que la tarjeta se escala a ese alto.

Añadido: noticias irrelevantes (fútbol, deportes, bienestar, entretenimiento) fuera; solo las que afectan al mercado, con señal fuerte de empresa/cifras como única entrada de esos temas. Causa de tardanza/cierre: agrupar comparaba cada noticia contra todas (cuadrático con regex), se esperaba a todas las fuentes y la lectura de red no tenía tope. Ahora índice por token, guardadas primero por lotes en segundo plano, cada fuente se pinta al llegar y lectura con tope de 2 MB: una fuente lenta no retrasa ni cierra. Altura de contornos: misma base mínima en todas las placas, adaptativa al texto/información. Tamaños de letra sin excepción: título al tamaño del titular de Noticias, descripción y números al tamaño de la descripción, cabecera incluida y sin escala de barras que rompa la uniformidad.
