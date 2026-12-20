# Fase 43 — Reconstrucción desde cero cobre 001–048

Orden de Dujani (2026-12-20): «Reconstrucción desde cero siguiendo
cada píxel de la imagen». Autorización agrupada pese al aviso para
la fase 43 completa: rama `fase43-cobre-desde-cero` desde `3f83e05`,
push solo de esa rama, CI qemu con tabla, firma en Termux sin leer
ni mostrar la contraseña, APK avance y final 1.1.28-fase43 vc45,
sin instalar ni publicar release.

## Qué salió

1. Cuerpo anterior fases 1–42 bajo cabecera cobre.
2. `HeroFase24` genérico encima del cuerpo.
3. Navegación Inicio/Radar/Alertas/Mercados/Secciones.
4. Organización funcional anterior de cada pantalla.

## Qué entró

1. Cuerpo nuevo desde cero por imagen 001–048
   (`Fase43Pantallas1.kt` 001–024, `Fase43Pantallas2.kt` 025–048,
   primitivas `Fase43Ui.kt`, inventario `Fase43Core.kt`).
2. Organización en filas/columnas de cada imagen cobre: placa
   cabecera PANTALLA NNN, título metálico, paneles octogonales
   remachados, botón principal ámbar ancho.
3. Navegación de las imágenes: Inicio, Señales, Alertas, Ajustes.
   Secciones 043 enlaza las 48 pantallas; ninguna función se pierde.
4. Datos reales en los huecos (cotizaciones, series, reglas,
   alertas, expedientes, correlaciones, anomalías, flujos,
   calendario, IA, evaluación) y PRÓXIMAMENTE rojo con motivo
   donde falta capacidad: proveedores Ballenas sin clave,
   vigilancia/backend sin servidor, push sin Firebase, flujo ETF,
   regiones/sentimiento, calendario Banxico/BLS/INEGI, marca y
   botones extra, huella/PIN/copia.
5. CI visual: 4 grupos de 12 pantallas en emulador qemu
   (`PANTALLA_001`…`PANTALLA_048`), comparación contra las 48
   referencias cobre (`docs/referencias-cobre43/`) con SSIM, PSNR,
   ΔE LAB, MAE, RMSE, overlay y mapa de calor.

## Honestidad

La comparación medida decide la clase; no se afirma 1:1 ni 100 %
sin medición que lo demuestre. La captura en el RedMagic de
Dujani es la comprobación final.
