# Fase 21 — Cuerpo completo de cada pantalla

Versión 1.1.7-fase21 (versionCode 24), rama `fase21-cuerpo`
desde `fase20-pantallas` (d21a91f). Autorizada por Dujani el
2026-12-19: continuar reconstruyendo el cuerpo completo de cada
pantalla. Modalidad 3 Teléfono Android + GitHub: CI compila,
prueba y captura en emulador efímero; firma en Termux; Dujani
instala y valida en su RedMagic. Sin instalar nada por Muse,
sin release, `main` intacto.

## Qué se reconstruyó

La fase 20 reconstruyó cabecera y panel principal de las 21
pantallas; el cuerpo conservaba las tarjetas anteriores. En la
fase 21 esas tarjetas y contenedores del cuerpo quedan
sustituidos por primitivas nuevas (`Fase21Ui.kt`), según las
imágenes del paquete de 53:

1. `Tarjeta21` — cristal oscuro, borde luminoso, riel lateral de
   acento y línea de luz superior. Sustituye a la tarjeta del
   ejemplo en las 21 pantallas y subpantallas (143 usos de
   `Tarjeta` y `TarjetaEjemplo`).
2. `TituloCuerpo21` — marcador hexagonal, título de sección y
   regla degradada cian→verde; encabeza cada cuerpo en el orden
   de su referencia (`ordenCuerpo21`, con pruebas).
3. `Chip21` y `Boton21` — chips y botones del cuerpo; sustituyen
   a `ChipRelieve`, `BotonNeon` y `BotonCristal`.
4. `Proximamente21` / `NombreConEstado21` — PRÓXIMAMENTE en rojo
   debajo del nombre donde falta capacidad real, pulsable.
5. Cuerpos reestructurados por pantalla: Radar, Mercados,
   Fuentes, Ajustes, Secciones y detalle de activo con secciones,
   chips y botones nuevos; Noticias, expediente y reglas de
   noticias; Alertas, detalle de alerta y seguimiento; Riesgos,
   Flujos y Calendario; Ballenas y Todo el mercado; Intermercado;
   IA; Vigilancia 24/7; Oportunidades, Simulador e Informes;
   Evaluación; Consolidación sin la barra de fase anterior.
6. Datos, funciones y controles reales intactos; traducción
   fase 19 e Inicio fase 18 conservados. Sin captura de fondo.

## Alcance honesto

El cuerpo de cada pantalla usa ahora los contenedores, títulos,
chips y botones reconstruidos y el orden de secciones de su
referencia, pero la distribución interna fina de cada bloque
sigue siendo la funcional anterior: no se afirma reconstrucción
píxel a píxel completa ni 1:1. La medición SSIM/PSNR de esta
fase y el juicio de Dujani en el RedMagic mandan sobre lo demás.

## Verificación

- Pruebas unitarias nuevas `Fase21Test` (orden de cuerpo de las
  21 pantallas y subpantallas).
- CI: build + backend + visual + scroll de las 22 pantallas en
  emulador efímero de GitHub Actions (nunca el teléfono ni
  emulator-5554), artefactos `scroll-fase21-<pantalla>`.
- SSIM/PSNR/% píxeles distintos y mapa de calor en el informe
  de la entrega.
