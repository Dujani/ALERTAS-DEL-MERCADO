# Fase 35 · Imágenes del ZIP una por una, desde cero

Orden de Dujani (2026-12-19): reconstruir código y diseño de las
imágenes de muestra DESDE CERO píxel por píxel, código conforme a
cada píxel de cada imagen, sin repintar ni reutilizar la
distribución anterior. Solo el diseño del ZIP: lo que sobre se
quita, lo que falte se implementa. Datos reales, nunca captura de
fondo. APK de ejemplo al cerrar la primera imagen y luego las
demás una por una igual.

## 1. fase01-inicio (1008×2240) — inventario píxel por píxel

Regiones en orden, tal cual la referencia:
1. Cabecera: icono hexagonal, «Crypto Alert AI» (AI en cian),
   «ALERTAS · RADAR · MERCADOS», campana y engranaje hexagonales.
2. Barra: cohete, «FASE 1 · INICIO», «Panel general del
   ecosistema», chip «● EN VIVO».
3. RADAR DE MERCADO a ancho completo: «Escaneo en tiempo real de
   activos», chip «◎ ACTIVO», radar circular (anillos, ejes,
   marcas de grado, barrido, puntos verde/naranja/rojo, etiqueta
   BTC) y pie «24 SEÑALES / +12 ALCISTAS / -4 BAJISTAS» con
   conteos reales de los activos seguidos con cotización.
4. MIEDO Y CODICIA a ancho completo: chip de clasificación,
   velocímetro de arco grueso rojo→naranja→amarillo→verde con
   aguja, «0 MIEDO», «100 CODICIA», valor grande con delta frente
   a ayer y «AVARICIA MODERADA / NEUTRAL» según el valor real de
   alternative.me.
5. INDICADORES DE ACTIVOS / VER TODOS ›: BTC, ETH, ORO y NASDAQ
   con icono circular, nombre, precio, variación y mini-velas
   reales.
6. Navegación inferior Inicio/Radar/Alertas/Mercados/Secciones.

Colores medidos de píxeles: fondo #000C15/#000A14, panel #061219,
cian #22D8F5, verde #2DFF6E, rojo #FF3B47.

Quitado de Inicio por no estar en la imagen: radar holográfico +
índice lado a lado, SEÑAL DESTACADA IA, Gráfico en vivo,
OPORTUNIDADES IA, botones Ballenas/Todo el mercado y la rejilla
de indicadores en 2 columnas. Las funciones quedan en sus
apartados (IA, Oportunidades, Radar, Mercados, Secciones).

Código nuevo por componente en `Fase35Ui.kt`/`Fase35Core.kt`;
`InicioOmega` ya no se usa en Inicio. Maqueta CI con los valores
de la referencia (BTC 97.842 +2,84 %, ETH 3.428,16 +1,67 %,
ORO 2.914,30 +0,42 %, NASDAQ 21.376,85 -0,73 %, índice 68 con
ayer 62); en uso real, datos reales.

## 2. fase01-radar
Barra FASE 1 · RADAR + EN VIVO, «Todo el mercado sin excepción»,
4 tarjetas (Señales activas, Oportunidades, Precisión, Activos),
chips Todos/Cripto/Acciones/Materias primas/Divisas y filas
icono|símbolo/categoría+ALCISTA-BAJISTA|mini-velas|precio+%|
hexágono de señal, con «Escaneo completo / Ver todo el radar».
Fuera: mapa mundial, REGIONES, botón Ballenas y tabla anterior
(Ballenas sigue en Secciones).

## 3. fase01-mercados
Barra FASE 1 · MERCADOS, buscador «Buscar activo, símbolo...» +
botón de ajustes (Todo el mercado), pestañas
Criptomonedas/Acciones/Materias primas/Divisas, «Ordenar por:
Subidas/Bajadas/Volumen» funcionales y filas
icono|símbolo/volumen|precio+badge|mini-velas. Fuera: título
Categorías, nota de variación y tabla anterior.

## 4. fase01-fuentes-ajustes
Chip FASE 1, barra FASE 1 · FUENTES Y AJUSTES, ESTADO DE FUENTES
DE DATOS con EN LÍNEA/actualizado y filas fuente|ACTIVA-DEGRADADA-
CON ERROR|ms|barras de latencia medidas, tarjeta BTC/USDT con
velas, AJUSTES DE SONDEO / ACTUALIZACIÓN (sondeo real guardado,
velas, radar, interruptores) y GUARDAR AJUSTES + ⟳. Fuera: trío
de resumen y tabla anterior. El resto de Ajustes queda en su
apartado.
