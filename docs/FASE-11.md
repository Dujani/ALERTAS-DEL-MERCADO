# Fase 11 · Distribución reconstruida de cada referencia

Orden de Dujani (2026-12-17): reconstruir la distribución de cada
referencia fase01–fase10 para acercar el diseño, tras la medición de
la fase 10 (SSIM 0,045–0,098, clase E en las 11 pantallas).

## Qué se midió antes de tocar código

1. **Las láminas son maquetas**: cada imagen trae marco de teléfono y
   fondo exterior que no forman parte de la interfaz. El comparador
   de la fase 10 recortaba un rectángulo fijo (14,5 %–86,5 % ×
   5,5 %–94,5 %) que incluía márgenes negros ajenos a la app y
   desplazaba todo el contenido. Ahora `tools/comparar_visual.py`
   recorta por referencia al rectángulo de pantalla calibrado sobre
   los bordes del teléfono en cada imagen.
2. **SSIM global no estándar**: la fase 10 calculaba un único SSIM
   sobre la imagen entera. Ahora es el SSIM local estándar, ventana
   11×11 y media del mapa. Verificado: captura idéntica a la
   referencia = 1,0; captura negra = 0,048.
3. **Fixture de captura vacío**: `estadoEjemploCaptura` solo rellenaba
   precios y miedo/codicia; Noticias, Alertas, Intermercado,
   Anomalías y Evaluación se capturaban en estado vacío contra una
   lámina densa. Ahora el ejemplo determinista (solo captura CI,
   fuente declarada «Ejemplo captura CI») rellena series de 90 días,
   4 expedientes, reglas, 4 alertas y 5 anomalías. En uso real la
   app sigue mostrando datos reales o aviso honesto.
4. **Distribución real distinta**: encabezado de pantalla encerrado
   en una tarjeta (la lámina pone el título directo sobre el fondo),
   título grande en dos líneas donde la lámina lo trae en una,
   pantallas sin encabezado de referencia (Noticias, Intermercado),
   pestañas encima del título (IA, Consolidación) y ninguna pestaña
   de navegación seleccionada en 8 secciones.

## Qué se reconstruyó

- `DistribucionReferencia.kt`: tokens de geometría medidos (margen
  14 dp, separación 10 dp, radio 16 dp, barra de fase 52 dp, título
  37 sp) y `BarraFaseReferencia` (icono en hexágono + «FASE N ·
  NOMBRE» + subtítulo + chip), la barra que traen Inicio, IA y
  Consolidación en su lámina.
- `EncabezadoReferencia` sin caja: título directo sobre el fondo,
  hexágono luminoso a la derecha y variante `tituloEnLinea` para
  FASE 3 · NOTICIAS, INTERMERCADO, VIGILANCIA 24/7, FASE 8 ·
  ESCENARIOS y FASE 9 · EVALUACIÓN.
- Inicio: barra de fase como la lámina (sin título grande), radar
  264 dp; el velocímetro y los indicadores suben al primer viewport.
- Noticias e Intermercado: encabezado de referencia nuevo.
- IA y Consolidación: barra de fase arriba y pestañas debajo.
- Navegación inferior: «Secciones» queda seleccionada en las
  secciones que no son principales, como en las láminas.
- Cabecera global compacta (icono 48 dp).

Sin cambios de funciones, datos, Room ni backend. Versión
1.0.1-fase11, versionCode 14, actualiza encima de la fase 10.

## Medición antes / después

Antes (fase 10, recorte fijo y SSIM global): SSIM 0,045–0,098,
ΔE LAB medio 17,2–22,48, clase E en las 11 pantallas. Esas cifras
mezclaban tres causas: recorte con marco, SSIM no estándar y
distribución/fixture. La medición de esta fase, con recorte por
pantalla y SSIM local, queda en el artefacto `comparacion-visual`
de la CI y se copia a `docs/CLONACION-DISENO.md`. No se afirma
coincidencia 1:1 ni 100 % sin medición que lo demuestre; la
captura en el RedMagic de Dujani es la prueba final.
