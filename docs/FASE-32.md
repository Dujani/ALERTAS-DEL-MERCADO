# Fase 32 · Densidad de Noticias y Evaluación

Base fase 31 `d02b120`. SSIM fase 31: NOTICIAS 0,2762,
EVALUACION 0,2812 (clase E, sin 1:1).

## Diagnóstico (capturas CI fase 31 vs referencia)

- NOTICIAS: la referencia muestra ~4 tarjetas en pantalla; la
  captura, 1,3. Subtítulo en 2 líneas, buscador y chips altos,
  estados cortados a la derecha, línea de conteo y tarjeta alta
  (chips grandes, reacción en fila propia, gráfico pequeño).
- EVALUACIÓN: la referencia muestra precisión, evaluadas/periodo,
  barras 7/30/90, curva, por tipo y banner en una pantalla; la
  captura cortaba en las barras. Tarjeta de precisión alta con
  anillo circular, trío y segmentada duplicados, pestañas entre
  precisión y periodos y barras con segmentada duplicada.

## Correcciones (solo densidad, datos y funciones intactos)

- Primitivas densas `Fase32Ui` (tarjeta, chip, tag, icono
  hexagonal, velas, hexágono de precisión, fila de barra) y
  encabezado `denso` opt-in solo en estas dos pantallas.
- NOTICIAS: buscador compacto, Estado/Fuente/Activo + ⚙ en una
  fila, 5 estados visibles en una fila (Desmentida sigue en el
  panel de filtros), tarjeta con gráfico real y caja de fuentes
  lado a lado, hora a la derecha y pie expediente/Ver expediente;
  conteo bajo las tarjetas.
- EVALUACIÓN: precisión con hexágono segmentado de la referencia
  y EN VIVO dentro, aciertos/fallos en dos columnas sin trío ni
  segmentada duplicados, evaluadas/periodo con icono, barras
  7/30/90 densas, curva con selector real 90D/30D/7D, por tipo
  denso sin cabecera ni segmentada y banner compacto. Pestañas
  solo al final de la pantalla (navegación conservada).
- `Fase32Test` y `DENSIDAD_FASE32` fijan el orden denso.

Versión 1.1.18-fase32 vc35. Sin 1:1 ni 100 % sin medición CI.
