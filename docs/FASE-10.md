# Fase 10 · Consolidación

Versión **1.0.0-fase10** (versionCode 13), rama `fase10-consolidacion`
desde `fase9-evaluacion` (`8da4411`). No se declara validada en el
RedMagic de Dujani sin su comprobación en el dispositivo.

## Qué incluye

1. **Consolidación** — Clon de `fase10-consolidacion.webp`: FASE 10 ·
   CONSOLIDACIÓN, SISTEMA ACTIVO, Versión final lista para usar,
   VERSIÓN FINAL, ESTADO GENERAL, LISTO PARA USAR, Lista de
   verificación y PUNTUACIÓN DE SALUD DEL SISTEMA. La puntuación se
   calcula de chequeos medidos en el teléfono (permiso de
   notificaciones, conexión, activos con precio real, memoria libre),
   no de la cifra de ejemplo de la imagen.
2. **Seguridad y rendimiento** — Clon de
   `fase10-seguridad-rendimiento.webp`: CONEXIÓN CIFRADA, PERMISOS
   MÍNIMOS y BATERÍA con nivel medido. Secretos cifrados
   AES-256-GCM con Android Keystore; fuentes públicas por HTTPS; el
   único HTTP posible es el servidor Casa en red local que Dujani
   configure, declarado en pantalla. Sin contactos, cámara ni
   ubicación.
3. **Manual** — Clon de `fase10-manual.webp`: Manual Guía de uso,
   Buscar en la ayuda, filtros Todos/Básicos/Avanzado/FAQ y temas por
   apartado con pasos, buscables y expandibles dentro de la app.
4. **Actualización desde repositorio** — Clon de
   `fase10-actualizacion-repositorio.webp`: VERSIÓN ACTUAL, VERSIÓN
   NUEVA, NOVEDADES EN ESTA VERSIÓN, PROGRESO DE DESCARGA 0–100 y
   ACTUALIZAR AHORA. Al abrir, la app consulta
   `Dujani/CryptoAlertAI` releases/latest y solo muestra diálogo si
   hay release nueva con APK. Nada se descarga ni instala sin la
   aceptación de Dujani; la descarga muestra progreso real, verifica
   SHA-256 si la release lo publica y Android pide confirmación de
   instalación. Sin release publicada se declara y no se inventa
   ninguna. Solo se acepta APK HTTPS del repositorio oficial.
5. **Comparación visual en CI** — Trabajo `visual` en GitHub Actions:
   emulador efímero (nunca el teléfono de Dujani ni `emulator-5554`)
   captura Inicio, Alertas, Noticias, Intermercado, Anomalías,
   Análisis IA, Vigilancia, Oportunidades, Evaluación y
   Consolidación abriendo cada sección por intent, y
   `tools/comparar_visual.py` las compara contra
   `docs/referencias/fase01-…fase10-*.webp` recortando el interior
   del teléfono: SSIM, PSNR, diferencia de color media y por
   regiones 4×6, con imagen de superposición/diferencia e informe
   JSON/Markdown como artefacto `comparacion-visual`. Las mediciones
   reales quedan en el artefacto de cada run; sin ellas no se afirma
   clon perfecto y la captura en el RedMagic es la prueba final.

Se conservan el icono animado arriba a la izquierda, la pantalla
completa y el icono launcher sin fondo de la fase 9. Room no cambia
de versión en esta fase: los datos se conservan al actualizar encima.

## Límites honestos

- La actualización exige que exista una release publicada con APK en
  el repositorio; hoy puede no haberla y la app lo dice.
- Instalar la actualización requiere el permiso de instalar apps
  desconocidas que Android pide al usuario.
- SSIM/PSNR comparan contra imágenes con datos de ejemplo: miden
  parecido de diseño, no perfección, y bajarán por datos reales,
  textos de estado y diferencias de densidad del emulador.

## Motor de diseño único (añadido)
- `MotorDiseno.kt`: fondo, tarjetas, botones, iconos, navegación, diálogos
  y flotante leen los mismos tokens (paleta HEX medida, geometría,
  material cristal, glow y sombras). Ningún `Color(0x…)` suelto fuera
  del motor; las constantes antiguas son alias del motor.
- Estados completos normal/presionado/seleccionado/desactivado con el
  material de la imagen (`materialEstado`, `BotonMotor`, `ChipMotor`).
- Vista previa fiel en Consolidación → Diseño, construida con los
  componentes reales del motor (no una imagen), más `@Preview`.
- Adaptación sin deformar por ancho y escala de letra
  (`factorAdaptacion`, alto mínimo que crece con la letra, texto con
  máximo de líneas y elipsis: sin encimar ni recortar).
- Manifiesto por diseño en `docs/MANIFIESTO-DISENO.md`, generado por
  `tools/manifiesto_diseno.py` midiendo las 40 imágenes: HEX
  dominantes, geometría, glow, sombras, neón y material.
- Validación en bucle: trabajo `visual` en CI captura en emulador,
  compara SSIM/PSNR/diferencia por regiones contra las referencias y
  publica informe; las diferencias restantes se reportan, sin afirmar
  clon perfecto. La captura de Dujani en su RedMagic es la prueba final.

## Precisión visual medible (añadido)
- Captura CI por pantalla (10 secciones + ESTADOS con la vista previa
  del motor: normal/presionado/seleccionado/desactivado) en emulador
  efímero con tamaño/densidad restablecidos y escala de letra 1.0.
- `tools/comparar_visual.py`: SSIM, PSNR, ΔE LAB medio/p95 y por
  regiones 4×6, superposición 1:1 a la resolución de la captura,
  HEX dominantes, geometría, degradados, glow, sombras, neón y
  densidad de bordes (proxy de tipografía/iconografía) de captura y
  referencia. Medidor validado contra la propia referencia
  (SSIM 1.0, ΔE 0): valida el medidor, no el diseño.
- Fuente no identificada en las referencias: se usa la del sistema,
  sin afirmar identidad tipográfica ni usar fuente sin licencia.
  Iconos originales no disponibles: se usan los del motor.
- Corrección en bucle con el informe de cada run; diferencias
  restantes reportadas. No se afirma 100% sin medición que lo
  demuestre; la captura en el RedMagic es la prueba final.

## Prompt maestro de ingeniería inversa visual 1:1 (añadido)
- Referencia como fuente de verdad; análisis forense en
  `docs/MANIFIESTO-DISENO.md` (geometría, HEX dominantes, degradados,
  glow, sombras, neón, material por imagen).
- Motor de diseño único con componentes modulares funcionales y
  estados normal/presionado/seleccionado/desactivado; animación del
  icono radar sincronizada; responsive sin deformar.
- Medición CI reproducible: SSIM, PSNR, MAE, RMSE, ΔE LAB medio/p95
  y por regiones 4×6, superposición 50% 1:1 y mapa de diferencias,
  clasificación A–E basada en métricas (A: SSIM≥0.98 y ΔE≤2;
  B: ≥0.95/≤5; C: ≥0.90/≤10; D: ≥0.80/≤20; E: resto).
- Corrección iterativa documentada por run; diferencias restantes
  en el informe visual. No se declara 100% si las métricas no lo
  demuestran. Validación en RedMagic: la hace Dujani instalando;
  Muse no instala nada.

## Capturas CI 1:1 (añadido)
- Emulador Android efímero de GitHub Actions con KVM habilitado
  (regla udev kvm), nunca el teléfono de Dujani ni `emulator-5554`
  de su red: es el emulador del runner.
- Misma resolución/densidad en cada captura: 1080×2400, densidad
  420, escala de letra 1.0; superposición 1:1 a esa resolución.
- Mismos datos de ejemplo solo en captura de comparación
  (`--ez ejemplo true`, deterministas); en uso real, datos reales.
- Captura automática de cada pantalla (10 secciones + ESTADOS)
  como artefacto `comparacion-visual`, con comparación
  superposición/SSIM/PSNR/MAE/RMSE/ΔE LAB por regiones y
  clasificación A–E; corrección en bucle con el informe de cada run.
