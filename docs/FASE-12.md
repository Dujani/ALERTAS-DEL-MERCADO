# Fase 12 · Ejemplo implementado en nativo (1.0.2-fase12)

Dujani ordenó «usa el ejemplo e implementa todo» sobre
`Crypto_Alert_AI_integrado_46_qigf.zip`: prototipo HTML/CSS/JS
(`index.html`, `referencia_ejemplo/styles/tokens.css`,
`components.css`, `js/app.js`, `js/charts.js`) + 53 referencias
(13 láminas + 40 fase por fase, inventario ya en `docs/FASE-11.md`).

## Qué se implementó (Kotlin/Compose, sin WebView ni captura fondo)

1. **Tokens exactos** de `tokens.css` en `MotorDiseno`: fondo
   `#050A14`, pantalla `#060D1A`, tarjeta `#0A1526`, chip `#0D2034`
   borde `#27506D`, cian `#1ED8FF`, cian suave `#6FDCFF`, azul
   `#3D8BFF`, verde `#22E06B`, rojo `#FF3B4E`, naranja `#FF9F1A`,
   amarillo `#F5D90A`, morado `#A45BFF`, texto `#FFFFFF/#C7D6E6/
   #8EA4BA`, radios 14/9/12 dp. Probado en `Fase12Test`.
2. **Componentes** de `components.css`/`index.html` en `EjemploUi.kt`:
   panel con gradiente y glow, cabecera de panel, estadística,
   pill/tag, estado con punto luminoso, barra cian→verde, feed item,
   fila de tabla de mercados con moneda circular.
3. **Gráficos** de `charts.js` en Canvas: `spark()` (línea con área
   degradada y punto final) y `candles()` (velas con mecha y cuerpo),
   alimentados con la serie y las velas OHLC reales del activo.
4. **Radar** `.radarbox`: anillos concéntricos, barrido cónico de 7 s
   por vuelta, núcleo y etiquetas reales en esquinas.
5. **Distribución** del ejemplo en Inicio: rejilla de estadísticas,
   panel radar con proporción alcista real, panel de gráficos y
   tabla de mercados seguidos tocable (`CentroInteligenciaEjemplo`).

## Límites honestos

- El ejemplo es un prototipo con datos ficticios declarados en su
  README; aquí **no** se copiaron sus cifras: todo dato es real de
  las fuentes de la app, y sin dato se dice «sin dato».
- La fuente Exo 2/Inter del ejemplo no se empaquetó (sin licencia
  verificada en el ZIP); se usa la tipografía del sistema.
- La barra lateral de escritorio del ejemplo no aplica en móvil: la
  navegación sigue siendo la inferior de la app, como en su CSS móvil.
- Medición visual: capturas CI 1:1 y SSIM/PSNR/DeltaE en el informe
  de la corrida; clase honesta, sin afirmar 1:1 ni 100 % si la
  medición no lo demuestra.
