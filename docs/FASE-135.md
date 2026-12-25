# FĒNXĪ fase 135 · v1.3.9 Alfa

Tres puntos aprobados por Dujani el 2026-12-24 con su
skill de clonación (`clonacion_pro_universal`): copiar
píxel por píxel el diseño de sus imágenes ejemplo al
diseño de las notificaciones cuando aparezcan.

## Forense de las imágenes ejemplo

- Sentimiento `1000517074_55_mw85.jpg` 926×803,
  impacto alto `1000517072_56_2qgz.jpg` 926×913,
  noticia `1000517073_57_n4x6.jpg` 926×655 y lámina
  apilada 1408×1760 con las tres tarjetas.
- Fondo casi negro azulado (#0A0C0B medido), contorno
  octogonal turquesa fino al borde con brillo interior,
  rejilla tenue, cabecera con punto y activo/hora a la
  izquierda y pastilla IMPACTO ALTO o barras x/10 a la
  derecha, icono octogonal del activo, titular grande,
  fila media en tres columnas (variación + mini
  gráfica, impacto, correlación noticia-precio),
  PUBLICÓ/DECLARA a la derecha, franja inferior
  Entrada/Objetivo/Stop con separadores y pie con
  activo/hora y estado de verificación.
- Sentimiento: cabecera azul con pastilla IA UNIVERSAL
  a la derecha, tono, barra segmentada
  NEGATIVO/NEUTRAL/POSITIVO, MERCADOS AFECTADOS con
  icono, nombre, variación y niveles por mercado, pie
  IA UNIVERSAL · 50 ALGORITMOS · TODO EL MERCADO con
  CALCULANDO EN SEGUNDO PLANO en la misma línea y
  barra segmentada ámbar.

## Qué se implementó

1. **Usar skill clonación** — Las tres tarjetas
   (sentimiento, impacto alto y noticia) reconstruidas
   elemento por elemento en
   `alertas/Notificaciones111.kt` según el forense,
   ocupando todo el ancho y todo el largo sin dejar
   espacio, sin icono grande a la derecha ni cabecera
   decorada.
2. **Imagen completa como diseño** — Lienzo 1440×1024,
   la misma proporción que el área real de la
   notificación abierta (360×256 dp), y 1440×256 en
   cerrada/flotante (360×64 dp): `fitXY` ya no estira
   ni deforma la tarjeta como con el lienzo anterior
   casi cuadrado. Mismo diseño industrial, colores,
   contornos, letra de la aplicación (Fuentes54) y
   números adaptados dentro del contorno con
   `textoAjustado`, sin zonas grises ni negras fuera
   ni puntas fuera del contorno.
3. **Contenido real dentro** — Mercado, impacto,
   sentimiento y noticia reales del aviso dentro de la
   tarjeta; sin dato real se declara SIN DATO, nunca
   se inventa, y sin texto plano genérico fuera de la
   tarjeta (el texto completo sigue en título/cuerpo
   para accesibilidad).

Clase E, no se declara 1:1 ni perfecto: Android pone
su marco y el icono pequeño de la izquierda, y la
captura de Dujani en su RedMagic manda.

Versión 1.3.9-fase135, versionCode 136, actualiza
encima de v1.3.8. Publicación automática como más
reciente con commit junto, resumen solamente en el
commit, sin instalar nada.
