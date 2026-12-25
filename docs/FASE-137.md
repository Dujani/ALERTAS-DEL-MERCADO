# Fase 137 — Notificación completa como YouTube, sin contorno, información adaptada (v1.4.1 Alfa)

Captura de Dujani `1000517650`: arriba la notificación de YouTube
completa ocupando todo; abajo FĒNXĪ sentimiento con mercados
encimados y recortados, valores Entrada/Objetivo/Stop fuera o
encimados, pie IA UNIVERSAL encimado y zonas grises del marco
Android alrededor de la tarjeta insetada.

## Instrucción de Dujani, dos puntos, sin resumir

1. **Completa como YouTube arriba** — Notificación YouTube aparece
   completa en toda la notificación, pero la aplicación no;
   aparecerá completa así, todo ancho y largo sin zonas grises ni
   negras fuera.
2. **Quitar contorno adaptar información** — Quitar el contorno y
   adaptar que toda la información entre dentro de la
   notificación, letra números mercados entrada objetivo stop sin
   encimarse ni cortarse, diseño industrial fiel ejemplos.

## Causa raíz medida en el código

En `placaSentimiento` cada mercado avanzaba 150 px (176 con dos o
menos), pero sus niveles se dibujaban en `y + 118` con el valor en
`y + 184`: el valor quedaba encima del nombre del mercado
siguiente. Con tres mercados el bloque terminaba sobre el pie
fijo `h - 118`, que se encimaba con el último mercado. Además la
tarjeta llevaba el contorno octogonal turquesa exterior con
brillo y tornillos, y los layouts RemoteViews tenían fondo
transparente, dejando ver las zonas grises del marco Android.

## Corrección

- `placaBase` sin marco ni contorno exterior: fondo industrial
  (degradado oscuro y rejilla tenue) de borde a borde de todo el
  rectángulo de la notificación, con franja de acento pegada al
  borde superior. Aplica a sentimiento, impacto alto, noticia,
  persistente, abierta, cerrada y flotante.
- Layouts `notificacion_tarjeta114.xml` (256dp) y
  `notificacion_tarjeta131.xml` (64dp) con fondo industrial
  oscuro `#05080A` detrás de la imagen `fitXY` a todo ancho.
- Notificación coloreada (`setColorized(true)` con el fondo
  industrial) para que toda el área que Android permite colorear
  sea el fondo de la tarjeta y no gris.
- Sentimiento con presupuesto de alto real: cabecera, tono y
  barra compactados; el espacio hasta el pie reservado se reparte
  entre los mercados mostrados y nombre, etiqueta y valor se
  dimensionan según ese alto, sin pisar el mercado siguiente ni
  el pie. Si hay más mercados de los que caben (más de tres), el
  título declara cuántos más hay (`+N MERCADOS MÁS`), sin
  inventar.
- `niveles` con tamaños adaptables y margen de seguridad: cada
  valor Entrada/Objetivo/Stop se reduce hasta entrar dentro de su
  columna sin salirse por los lados.
- Noticia/impacto: fila media con tope de alto y línea de tono
  solo si no pisa la franja de niveles.
- Vista cerrada/flotante: titular en dos líneas adaptado en vez
  de una sola línea encogida.
- Persistente sin zorro grande a la derecha; sin icono grande a
  la derecha en ninguna tarjeta, una por una.

## Honesto

Android pone su marco, su icono pequeño de la izquierda, el
nombre de la aplicación y la hora en la cabecera de la
notificación, y un margen alrededor de la vista personalizada:
eso no lo quita la aplicación. Dentro de esa área la tarjeta va
completa, todo ancho y todo largo, sin contorno y sin zonas
grises ni negras fuera. No es perfecto ni 1:1; la captura de
Dujani en su RedMagic manda.

Versión 1.4.1-fase137, versionCode 138, rama
`fase137-notificacion` desde `fase136-velas`. Prueba
`Fase137Test` y pruebas heredadas de versión actualizadas.
