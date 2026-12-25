# Fase 136 — Información en todas las velas, organizada con línea a su vela (v1.4.0 Alfa)

Veinte puntos aprobados por Dujani: los dieciséis tipos de mini botones flotantes de compra y venta, información en todas las velas sincronizada con todo, el ejemplo ETF/ballena/exchange entendido como ejemplo de compra/venta en todas las velas, organización sin amontonar ni encimar y línea señalando la vela a la que pertenece cada mini ventana.

## Qué se implementó

1. **Compra minorista, institucional y ballena** — Mini botoncitos verdes flotando sobre la vela según volumen real relativo (x1.3 / x2.5 / x4 o nivel grande del libro real), desaparecen solos en el ciclo intermitente.
2. **Venta minorista, institucional y ballena** — Mini botoncitos rojos con los mismos umbrales reales.
3. **Fondos/ETF y derivados** — Solo con fuente externa real que entregue la señal; sin fuente se declaran sin dato, nunca inventados.
4. **Acumulación/distribución, liquidez barrida, orden oculta, pánico/euforia e institucional defendiendo nivel Fibonacci** — Detectados de las velas OHLCV reales de la temporalidad elegida, en velas pasadas y principal.
5. **Compra/venta por noticia** — Expedientes reales del activo con tono real, colocados en la vela de su hora real de publicación.
6. **Ballena a/sale de exchange y cartera fría** — Movimientos grandes reales ya cargados por la aplicación, en la vela de su hora real; cartera fría solo si la fuente lo declara en texto, nunca afirmada sin fuente.
7. **Todas las velas sincronizado con todo** — Cada vela visible, pasada y principal, muestra quién compra o vende (dirección real en el cajón minorista si el volumen no alcanza, declarando el volumen o sin volumen). Noticias y ballenas por hora real; IA reciente del activo, algoritmos 31+50 y aprendizaje calculados en segundo plano con la vela activa, noticias, IA y miedo/codicia (Complemento128), sincronizados al moverse la vela, la noticia o la IA.
8. **Sin amontonar ni encimar** — `BotonesFlotantes130.organizar136` reparte todas las mini ventanas en tandas intermitentes sin solapar ninguna; las de la vela de la derecha siempre visibles bloquean su hueco en todas las tandas.
9. **Línea a su vela** — Cada mini ventana lleva una línea de su color desde su borde hasta un punto en la mecha de la vela a la que pertenece.

## Dónde

- `graficas/BotonesFlotantes130.kt`: tipos nuevos (cartera fría, algoritmos, IA, aprendizaje), compra/venta también con serie corta, hasta ocho por vela y organizador por tandas sin solapar.
- `graficas/SincroniaVelas136.kt`: hora real → su vela; noticias, ballenas e IA desde el estado real.
- `diseno/GraficoIndicadores121.kt`: dibujo organizado por tandas con línea a la vela.
- `diseno/PrimitivasPantallasUi.kt`: `Grafico43` recibe el estado real, calcula algoritmos/aprendizaje en segundo plano y pasa todo sincronizado; todas las pantallas con gráfica pasan su estado.
- `Fase136Test`: todas las velas con compra/venta, organización sin solapar con línea a su vela, hora real en su vela, UI sincronizada y versión.

## Límites honestos

- Fondos/ETF, derivados, noticia del momento sin expediente del activo, ballena a exchange sin movimiento cargado y cartera fría sin declaración de la fuente no aparecen: sin dato, sin inventar.
- Algoritmos, IA y aprendizaje son del momento actual y van en la vela activa; no se reescribe el pasado con el cálculo de hoy.
- La clasificación minorista/institucional/ballena es por tamaño relativo de volumen, no identidad real del comprador.
