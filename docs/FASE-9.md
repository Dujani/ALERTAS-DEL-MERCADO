# Fase 9 · Evaluación y aprendizaje medido

Versión 0.9.0-fase9 (versionCode 11), rama `fase9-evaluacion` desde
`fase8-escenarios-simulador`. Nueva sección **Evaluación** con cuatro
pestañas clon de `fase09-*.webp`. Room v10 (migración 9→10, tabla
`ajustes_aprendizaje`) conservando todos los datos.

## Qué se evalúa y contra qué

Solo contra precios reales posteriores ya guardados en el teléfono:

1. **Alertas** — sesgo declarado = dirección del movimiento 24 h al
   dispararse; resultado con el seguimiento comprobado más largo
   (hasta +24 h). Sin seguimiento comprobado: **Sin resultado**.
2. **Escenarios** (memoria fase 8) — solo tras 24 h y con cotización
   real actual del activo.
3. **Análisis IA** (historial fase 6) — misma regla de 24 h.

Definición visible en pantalla: acierto si el precio posterior real se
movió en la dirección declarada; neutral si |movimiento| < 1 %.
No es una señal de compra/venta ni promete rendimiento futuro.

## Pantallas (etiquetas de la referencia)

- **Evaluación**: Precisión medida, Resultados reales verificados,
  EN VIVO, aciertos/fallos, Alertas evaluadas, Todas las señales,
  Periodo: últimos 90 días, Precisión 7 días / 30 días / 90 días,
  Precisión en el tiempo, Por tipo de alerta (Precio, Volumen,
  Noticias, Intermercado, Escenarios, Análisis IA) y «Medido con
  resultados reales, sin maquillar». La precisión lleva siempre su
  denominador (aciertos/casos cerrados); sin casos cerrados se muestra
  «—», nunca un porcentaje inventado.
- **Aciertos y fallos**: Aciertos / Fallos / Sin resultado con conteos
  y % sobre el total, Rendimiento con Total evaluadas y barra
  aciertos/fallos, Últimos casos con activo, tipo, confianza,
  horizonte, precio inicial → posterior, variación real y fuente, y
  «Sin maquillar: se muestran también los fallos».
- **Calibración de confianza**: Gráfico de calibración (Probabilidad
  predicha vs. frecuencia real, Diagonal ideal, Ideal / Real (IA)),
  Error de calibración (ECE ponderado por n) con etiqueta
  EXCELENTE/BUENA/REGULAR/A REVISAR/MUESTRA PEQUEÑA/SIN DATOS, tarjeta
  Fiable y Tabla por tramos (0–50, 50–60, 60–70, 70–80, 80–90,
  90–100 % predicho → % real) con **n real** en cada tramo.
- **Aprendizaje medido**: Aprendizaje sin fingir resultados, Datos
  reales, Sin relleno, Mejora medida, Ajustes aplicados, Ajustes
  descartados, Evolución de precisión, Registro completo y Mejora
  continua.

## Aprendizaje medido (declarado y reversible)

- Las propuestas nacen solo con **n ≥ 10 casos cerrados** en un tramo
  de confianza y **error de calibración ≥ 10 puntos**: reducir o subir
  la confianza mostrada de ese tramo en el delta medido (tope ±25).
- Nada se aplica solo: cada propuesta se **Aplica** o se **Descarta**
  con botones, queda registrada en Room y un ajuste aplicado se puede
  **Revertir** en cualquier momento.
- La **Mejora medida** de un ajuste compara la precisión de casos
  cerrados creados antes frente a después de aplicarlo, y solo se
  muestra con al menos 5 casos cerrados en cada lado; si no, «sin
  muestra suficiente todavía».
- El interruptor Mejora continua solo muestra u oculta propuestas
  nuevas; nunca aplica ajustes por su cuenta.

## Límites honestos

- La evaluación depende del historial guardado en este teléfono: sin
  alertas disparadas, escenarios guardados o análisis IA con 24 h de
  antigüedad y precio posterior, las pantallas muestran conteos a cero
  y «sin datos», no cifras de ejemplo.
- El sesgo de una alerta se deriva del movimiento 24 h al dispararse
  (declarado en pantalla); es una definición de medición, no una
  predicción que la app hubiera hecho.
- Escenarios e IA se evalúan contra la cotización actual al abrir la
  pantalla (primera comprobación tras 24 h), no contra un cierre
  exacto de 24 h si la app estuvo cerrada; la fuente y el precio
  posterior se muestran en cada caso.
- Muestras pequeñas: la fiabilidad se etiqueta MUESTRA PEQUEÑA con
  menos de 10 casos cerrados y no se proponen ajustes sin n ≥ 10.

## Añadido: icono animado, icono de escritorio y pantalla completa

- Arriba en la esquina superior izquierda, el icono del diseño 13
  editado (`diseno13-3-editado.webp`, fondo retirado a transparente)
  con la animación recreada en Compose (`IconoAnimadoRadar`): radar
  girando en sentido horario siguiendo su línea vertical delantera
  difuminada, cambio instantáneo rojo/verde al tocar cada
  semicírculo, semicírculos estáticos con partículas de su color,
  continentes teñidos del color tocado y bucle continuo. Solo anima
  con la app en primer plano (RESUMED); en segundo plano no gasta
  batería. Referencia: `icono-animado.mp4`.
- Icono principal de escritorio/launcher: el mismo símbolo completo
  sin recorte (inset 14 % dentro de la zona segura adaptativa) y
  fondo transparente. Android exige declarar una capa de fondo en el
  adaptive icon: va transparente, así que si el lanzador exige fondo
  pondrá el suyo; en lanzadores que lo respetan se ve sin fondo.
- Pantalla completa inmersiva: barras del sistema ocultas, deslizar
  desde el borde las muestra un momento.
- versionCode 12 (misma versión 0.9.0-fase9) para actualizar encima
  de la entrega anterior de la fase 9.
