# Fase 13 · Patrón del ejemplo en todas las pantallas (1.0.3-fase13)

Dujani ordenó «usa el ejemplo para implementar el diseño de ia.zip»:
`Ejemplo.zip` (HTML/CSS/JS: tokens, components, app, charts) como
patrón y las 53 imágenes de `ia.zip` (13 láminas + 40 fase por fase)
como referencias. La fase 12 aplicó el ejemplo sobre todo en Inicio;
la 13 lo extiende a todas las pantallas en Compose nativo, con datos
reales y sin WebView ni captura como fondo.

## Qué se implementó

1. **Componentes que faltaban** del ejemplo en `EjemploPatronUi.kt`:
   `.card`, `.h-title/.h-sub/.underline-cyan`, `.live`, `.tag` (+`.hl`),
   `.chip` (normal/activo/verde/rojo), `.icon-btn` (+`.dot`), `.note`,
   `.concept`, `.stmt` (pres/ceo/emp/bank/rumor) y `.wcard`
   (buy/sell/xfer/exch) + `.interp`.
2. **Ballenas** con `.wcard` por variante real del movimiento,
   `.interp` de interpretación prudente, `.live` y `.chip` en filtros
   y umbrales; destino no identificado se sigue diciendo tal cual.
3. **Noticias/Declaraciones** con `.stmt` por actor real, reacción
   medida «coincidió con ±x %» sin causalidad, `.chip` en filtros y
   `.note` de causalidad.
4. **Global**: `Tarjeta()` de todas las pantallas es `.card` del
   ejemplo; fondo `.screen` (radiales cian/azul + lineal); `ChipRelieve`
   es `.tag`; botones con radio 12 del ejemplo; tarjetas locales de
   fases 9/10 y chips de fases 5/6 e Intermercado delegan en el patrón.
5. **Pruebas**: `Fase13Test` mapea variantes .stmt/.wcard desde los
   tipos reales; tokens ya probados en `Fase12Test`.

## Límites honestos

- Datos reales siempre; cifras del ejemplo no se copiaron.
- Fuente Exo 2/Inter no empaquetada (licencia no verificada en el ZIP).
- Medición visual CI 1:1 con SSIM/PSNR/DeltaE en el informe de la
  corrida; clase honesta, sin afirmar 1:1 ni 100 % sin medición.
