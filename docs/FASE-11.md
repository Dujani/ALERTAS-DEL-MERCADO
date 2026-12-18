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

## Inventario de la fuente (ZIP de Dujani)

ZIP subido por Dujani el 2026-12-17: 18.089.132 bytes, SHA-256 `f1c6ad9052ab85de2dd3493c8c19d335ffc9ed0a7b63e8b7ceee11eeae66550e`, 53 imágenes (13 láminas + 40 fase por fase), sin omitir ninguna. Las 40 de fase por fase son idénticas por SHA-256 a las de `docs/referencias/` usadas en la comparación CI.

1. `fase-por-fase/fase01-fuentes-ajustes.webp` (304088 bytes)
2. `fase-por-fase/fase01-inicio.webp` (262180 bytes)
3. `fase-por-fase/fase01-mercados.webp` (281426 bytes)
4. `fase-por-fase/fase01-radar.webp` (309144 bytes)
5. `fase-por-fase/fase02-alertas.webp` (332832 bytes)
6. `fase-por-fase/fase02-detalle-alerta.webp` (311526 bytes)
7. `fase-por-fase/fase02-reglas.webp` (289758 bytes)
8. `fase-por-fase/fase02-seguimiento.webp` (302038 bytes)
9. `fase-por-fase/fase03-contradicciones.webp` (339340 bytes)
10. `fase-por-fase/fase03-declaraciones.webp` (389546 bytes)
11. `fase-por-fase/fase03-expediente.webp` (382778 bytes)
12. `fase-por-fase/fase03-noticias.webp` (347814 bytes)
13. `fase-por-fase/fase04-cadena-contagio.webp` (345166 bytes)
14. `fase-por-fase/fase04-divergencias.webp` (316554 bytes)
15. `fase-por-fase/fase04-intermercado.webp` (329188 bytes)
16. `fase-por-fase/fase04-matriz-correlaciones.webp` (316442 bytes)
17. `fase-por-fase/fase05-anomalias.webp` (357912 bytes)
18. `fase-por-fase/fase05-ballenas.webp` (331420 bytes)
19. `fase-por-fase/fase05-calendario-macro.webp` (327958 bytes)
20. `fase-por-fase/fase05-flujos-liquidez.webp` (317612 bytes)
21. `fase-por-fase/fase06-analisis-ia.webp` (301970 bytes)
22. `fase-por-fase/fase06-clave-limite-gasto.webp` (281502 bytes)
23. `fase-por-fase/fase06-evidencias-confianza-riesgos.webp` (373644 bytes)
24. `fase-por-fase/fase06-modos-ia.webp` (356176 bytes)
25. `fase-por-fase/fase07-autodiagnostico-fuentes.webp` (377472 bytes)
26. `fase-por-fase/fase07-backend.webp` (340476 bytes)
27. `fase-por-fase/fase07-notificaciones-push.webp` (350268 bytes)
28. `fase-por-fase/fase07-vigilancia-24-7.webp` (334258 bytes)
29. `fase-por-fase/fase08-escenarios.webp` (320760 bytes)
30. `fase-por-fase/fase08-informes-memoria.webp` (320174 bytes)
31. `fase-por-fase/fase08-oportunidades-riesgos.webp` (358448 bytes)
32. `fase-por-fase/fase08-simulador.webp` (320216 bytes)
33. `fase-por-fase/fase09-aciertos-fallos.webp` (341574 bytes)
34. `fase-por-fase/fase09-aprendizaje-medido.webp` (351640 bytes)
35. `fase-por-fase/fase09-calibracion-confianza.webp` (288048 bytes)
36. `fase-por-fase/fase09-evaluacion.webp` (296192 bytes)
37. `fase-por-fase/fase10-actualizacion-repositorio.webp` (314550 bytes)
38. `fase-por-fase/fase10-consolidacion.webp` (313702 bytes)
39. `fase-por-fase/fase10-manual.webp` (304982 bytes)
40. `fase-por-fase/fase10-seguridad-rendimiento.webp` (302252 bytes)
41. `laminas/01-inicio-radar-noticias-alertas.webp` (439966 bytes)
42. `laminas/02-oportunidades-riesgos-intermercado-ia.webp` (405230 bytes)
43. `laminas/03-mercados-flujos-calendario-simulador.webp` (463718 bytes)
44. `laminas/04-historial-informes-fuentes-ajustes.webp` (374764 bytes)
45. `laminas/fase01-futurista.webp` (514526 bytes)
46. `laminas/fase01-lamina.webp` (432866 bytes)
47. `laminas/fase02-futurista.webp` (478224 bytes)
48. `laminas/fase02-lamina.webp` (398928 bytes)
49. `laminas/fase03-lamina.webp` (443338 bytes)
50. `laminas/fase04-lamina.webp` (443870 bytes)
51. `laminas/fases05-07-lamina.webp` (523454 bytes)
52. `laminas/fases08-10-lamina.webp` (468674 bytes)
53. `laminas/futurista-actual.webp` (554330 bytes)

## Medición final (CI run 50214279068, HEAD e5856d5)

Build, backend y visual en verde. Capturas 1:1 en emulador efímero
1080×2400 densidad 420, recorte por rectángulo medido de cada lámina,
SSIM local ventana 11×11. 10 de 11 pantallas medidas; ESTADOS sin
captura válida del emulador CI en esta corrida, declarado.

| Pantalla | SSIM | PSNR dB | ΔE LAB medio | Clase |
|---|---:|---:|---:|:---:|
| INICIO | 0,4381 | 14,02 | 19,24 | E |
| ALERTAS | 0,4291 | 13,89 | 18,32 | E |
| NOTICIAS | 0,3500 | 12,36 | 18,89 | E |
| INTERMERCADO | 0,3578 | 13,41 | 19,33 | E |
| RIESGOS | 0,4129 | 13,41 | 17,44 | E |
| IA | 0,4141 | 12,70 | 19,69 | E |
| VIGILANCIA | 0,3877 | 13,62 | 18,51 | E |
| OPORTUNIDADES | 0,3649 | 13,40 | 20,15 | E |
| EVALUACION | 0,3516 | 12,66 | 19,95 | E |
| CONSOLIDACION | 0,4101 | 12,76 | 19,42 | E |
| ESTADOS | — | — | sin captura | — |

Antes (fase 10, método anterior: recorte fijo con marco y SSIM
global): SSIM 0,045–0,098, ΔE 17,2–22,48, clase E en 11/11. Los
métodos difieren, así que la comparación numérica directa no es
válida; lo comparable es la clase: sigue siendo E. No hay 1:1 ni
100 %; la distribución se acercó a la lámina (barra de fase, títulos
sobre el fondo y en una línea, activo de navegación por lámina,
fixture de captura denso) y la diferencia restante es de contenido
real frente a maqueta, fuente no identificada e iconos originales no
disponibles. La comprobación en el RedMagic de Dujani es la prueba
final.
