# Fase 31 · Noticias, Vigilancia, IA y Evaluación

Base fase 30 `c7b1e32`. SSIM fase 30: NOTICIAS 0,2778,
VIGILANCIA 0,2939, IA 0,2939, EVALUACION 0,2945 (clase E).

## Diagnóstico (capturas CI fase 30 vs referencia)

- NOTICIAS: pestañas Todas/Declaraciones y botón Alertas entre el
  título y el buscador; la referencia va título → buscador →
  Estado/Fuente/Activo → estados → tarjetas ACONTECIMIENTO.
- VIGILANCIA: título de cuerpo + PRÓXIMAMENTE + pestañas antes que
  el contenido; la referencia va título → estado → últimas
  comprobaciones → actividad reciente → activos vigilados →
  próxima comprobación.
- IA: título de cuerpo + pestañas + selector/buscador antes que la
  tarjeta; la referencia va barra de fase → tarjeta Análisis IA →
  GENERAR ANÁLISIS. La maqueta CI no traía análisis.
- EVALUACIÓN: panel genérico fase 24 encima del cuerpo duplicaba
  el título y empujaba la tarjeta Precisión; la maqueta no traía
  casos cerrados.

## Correcciones

- NOTICIAS en orden de referencia; pestañas de declaraciones y
  Alertas debajo de las tarjetas, sin perder funciones. Tarjetas
  con ACONTECIMIENTO 01… y resumen del expediente.
- VIGILANCIA: `PanelVigilancia31` con estado (servidor o local
  honesto), últimas comprobaciones, actividad reciente con velas
  reales de BTC, activos vigilados con precios reales y próxima
  comprobación; PRÓXIMAMENTE 24/7 y pestañas debajo.
- IA: tarjeta primero y pestañas debajo; selector/buscador tras
  GENERAR ANÁLISIS. Maqueta CI con el análisis de la referencia
  (solo captura; en uso real lo genera el motor).
- EVALUACIÓN sin panel duplicado, sin título de cuerpo y con
  pestañas tras la tarjeta Precisión (y al final para volver).
  Maqueta CI con seguimientos cerrados de ejemplo.
- `Fase31Test` y `ORDEN_FASE31` fijan el orden por pantalla.

Versión 1.1.17-fase31 vc34. Sin 1:1 ni 100 % sin medición CI.
