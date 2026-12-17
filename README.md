# Crypto Alert AI

Plataforma de inteligencia financiera para Android (Kotlin + Jetpack Compose),
construida por fases con datos reales, evidencias y pruebas en cada entrega.

## Fase 1 (0.1.0-fase1): fundación y datos reales

- Centro de control con termómetro de mercado transparente (fórmula visible,
  sin predicciones ni recomendaciones de compra o venta).
- Activos prioritarios: BTC, ETH, XRP, XLM, HBAR, oro, plata, petróleo WTI,
  Nasdaq Composite, S&P 500, índice dólar y USD/MXN.
- Precios y mini gráficos reales de fuentes públicas gratuitas sin clave
  (ver `docs/FUENTES.md`), noticias RSS con enlace al original y estado
  honesto «una fuente · sin verificar».
- Radar de activos y mapa de calor desde variaciones reales 24 h.
- Caché local (Room) con marca de tiempo: sin conexión se muestra lo último
  guardado diciendo de cuándo es.
- Las 16 secciones de la especificación en la navegación; las de fases
  posteriores lo dicen claramente, sin datos simulados.

## Plan por fases

1. Fundación y datos reales
2. Alertas y seguimiento
3. Verificación de noticias
4. Intermercado y grafo
5. Anomalías, flujos y calendario macro
6. IA híbrida Local / Online / Nube / Automático
7. Backend 24/7 y notificaciones push
8. Escenarios, simulador e informes
9. Evaluación y aprendizaje medido
10. Consolidación

## Criterio

No inventar datos ni fuentes, no confundir correlación con causalidad,
mostrar evidencias, confianza y riesgos, y no declarar implementada
ninguna función sin pruebas.
