# FĒNXĪ

© 2026 Dujani. Todos los derechos reservados. Sin permiso escrito de Dujani no se puede copiar, modificar ni redistribuir este código. Las bibliotecas y modelos de terceros conservan sus propias licencias, listadas en Ajustes → Acerca de → Licencias.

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

## Fase 2 (0.2.0-fase2): alertas y seguimiento

- Reglas por precio, variación 1 h / 24 h y volumen inusual solo donde la
  fuente da volumen real; crear, editar, activar y borrar, en Room.
- Puntuación explicable 0–100 con desglose guardado y niveles de la
  especificación; notificaciones por nivel con sonido, vibración,
  enfriamiento anti-spam y agrupación.
- Vigilancia con WorkManager cada 15 minutos con conexión (mínimo real de
  Android, sin prometer tiempo real ni 24/7) y al abrir la app.
- Seguimiento de reacción a +5, +15, +30 y +60 min, +4 h y +24 h con el
  precio real de cada comprobación o «sin dato». Detalle en `docs/FASE-2.md`.

## Fase 5 (0.5.0-fase5): anomalías, flujos/liquidez y calendario macro

- Anomalías de todo el mercado: puntuación Z, volatilidad realizada,
  rango inusual, huecos y movimiento sin noticia localizada, con umbral
  editable, historial y alerta opcional.
- Flujos y liquidez reales: profundidad del libro de Kraken, stablecoins
  de DefiLlama, interés abierto de Kraken Futuros y ballenas; lo sin
  fuente gratuita (inflow/outflow, ETF) se declara no disponible.
- Calendario macro oficial Fed/BCE/BEA con hora de México, cuenta atrás
  y recordatorios opcionales; Banxico/BLS/INEGI declarados no legibles
  por máquina. Detalle en `docs/FASE-5.md`.

## Fase 4 (0.4.2-fase4): miedo/codicia, velas, ballenas, declaraciones y todo el mercado

- Velocímetro de miedo y codicia 0–100 (alternative.me) bajo el radar,
  diseño futurista clonado de las láminas aprobadas en todas las pantallas,
  carga prácticamente instantánea desde caché y WebSocket de Kraken.
- Velas verdes/rojas en detalle y mini-velas en tiempo real en la lista.
- Ballenas y grandes movimientos on-chain y de Kraken con etiquetado
  honesto; volumen inusual y Form 4 SEC en tradicionales.
- Declaraciones que mueven el mercado: presidentes, bancos centrales,
  CEO/empresarios, empresas, reguladores, analistas y rumores, con
  reacción de precio medida sin afirmar causalidad.
- Todo el mercado sin excepción ni preferencia: catálogo y buscador de
  criptomonedas y activos tradicionales, seguir y alertar cualquiera.
  Detalle en `docs/FASE-4.md` y fuentes en `docs/FUENTES.md`.

## Fase 4 (0.4.1-fase4, corrección de carga, gráficos y grafo): intermercado y grafo

- Series históricas diarias reales (Kraken OHLC diario y Yahoo Finance
  6 meses) guardadas en Room con fuente y hora; sin serie suficiente se
  dice y no se inventa el coeficiente.
- Correlaciones de Pearson de rendimientos diarios por ventanas de 7,
  30 y 90 días, con muestras, fuerza, cambio frente a la ventana
  anterior y explicación de que correlación no es causalidad.
- Grafo tocable con aristas tipificadas (correlación calculada,
  co-mención en expedientes verificados y relación estructural), matriz
  de calor, divergencias con umbral editable, cadena de contagio como
  hipótesis con invalidación y alerta opcional de ruptura de
  correlación apagada por defecto. Detalle en `docs/FASE-4.md`.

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

## Fase 3 (0.3.0-fase3): verificación de noticias

- 17 feeds RSS verificados en vivo (cripto, mercados ES/EN, macro,
  regulación, geopolítica y tecnología), con Reserva Federal, BCE, SEC
  y CFTC como fuentes primarias oficiales.
- Expedientes por acontecimiento con contraste entre fuentes y estados
  honestos: confirmada, parcialmente confirmada, en desarrollo, no
  verificada y desmentida solo con negación explícita.
- Contradicciones de cifras visibles, republicadas marcadas, entidades
  y tono por diccionario local declarado (sin IA en esta fase).
- Alertas de noticias opcionales por activo o palabra clave con nivel
  mínimo de verificación, desactivadas por defecto.

## Fase 6 (0.6.0-fase6): IA híbrida Local/Online/Nube/Automático

- Análisis IA de cualquier activo del mercado con contexto real reunido
  (indicadores locales RSI/EMA/medias/MACD/volatilidad con fórmula
  visible, anomalías, correlaciones, expedientes y declaraciones,
  ballenas, calendario y miedo/codicia), evidencias a favor/en contra
  con fuente y hora, confianza como estimación, riesgos, invalidación
  y escenarios sin certeza.
- Local determinista sin red; Online con clave del usuario cifrada en
  Android Keystore (OpenAI, Anthropic, Gemini o compatible, precios
  verificados el 2026-12-17); Nube Casa/Rentado compatible con OpenAI;
  Automático con reglas visibles y registro de qué modo respondió.
- Vista previa exacta y consentimiento por destino antes de enviar,
  límite de gasto mensual con contador y bloqueo si se supera.
  Detalle en `docs/FASE-6.md`.
