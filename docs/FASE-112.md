# Fase 112 — Notificaciones igual que las tres imágenes

Captura de Dujani (2026-12-24 00:34 CST, imagen 4): las
notificaciones no tenían el formato de sus imágenes 1, 2 y 3;
salían agrupadas en un bloque de texto plano y la persistente
con una placa genérica de sentimiento. Orden: copiar diseño,
formato, funciones e información píxel por píxel, sin perder
información ni diseño, y abrir cada notificación una por una
para elegir cuál abrir.

Android no permite Compose dentro de una notificación: la
tarjeta se dibuja como imagen con los datos reales del aviso
y se adjunta expandida (BigPictureStyle); el texto completo
queda en título, cuerpo y resumen. Sin dato real se declara
SIN DATO, nunca se inventa.

Tres tarjetas (`Notificaciones111.Datos112`):
1. NOTICIA tipo XRP: punto y activo con hora CDMX, barras de
   impacto con x/10, icono octogonal, titular, variación con
   mini gráfica de la serie real, PUBLICÓ/DECLARA, correlación
   noticia-precio con barras, tono y fuentes,
   Entrada/Objetivo/Stop en tres columnas y pie con estado.
2. IMPACTO ALTO tipo BTC: pastilla roja, descripción, TAMBIÉN
   AFECTA e IMPACTO y CORRELACIÓN en dos columnas con barras.
3. ANÁLISIS IA · SENTIMIENTO: cabecera azul, tono, barra
   NEGATIVO/NEUTRAL/POSITIVO, MERCADOS AFECTADOS con icono,
   variación y niveles de cada mercado, IA UNIVERSAL · 50
   ALGORITMOS y barra de cálculo en segundo plano.

La noticia real lleva los campos del expediente y la
cotización guardada del mercado afectado (impacto, correlación,
variación, serie y señal Entrada/Objetivo/Stop). La persistente
ya no se disfraza de sentimiento: placa industrial propia con
el zorro del icono y su detalle real.

Una por una: fuera el grupo y el resumen de grupo de las
alertas; cada aviso va solo, sin grupo y con id propio (los
de ballenas, anomalías y calendario ya no se pisan entre sí).

Sin release, sin instalar; pendiente comprobación de Dujani
en su RedMagic. Su captura manda; no es 1:1 demostrado.

Añadido tamaños (captura 1000517067_198_koeo.jpg): títulos al
tamaño del titular de la tarjeta y descripción, números y
etiquetas al tamaño de su descripción, sin excepción. Solo dos
tamaños en el Text central; fuera los escapes que se lo
saltaban (import directo de Material en 8 archivos, autoSize,
tamaño en spans, texto sin tamaño declarado y alto de línea
menor que el tamaño unificado). Cabecera de pantalla conserva
su tamaño de título de pantalla.

Añadido memos (captura 1000517076_199_b01v.jpg): XRP salía
«FALTA TU MEMO XRP DE BINANCE» pese a que Dujani ya pasó los
memos XRP/HBAR/XLM en la fase 110. Causa: el reconocimiento
de la red nativa exigía el nombre exacto «XRP» o «RIPPLE» y
Binance la nombra «XRP Ledger», así que el memo de dentro no
se aplicaba y el QR quedaba PRÓXIMAMENTE. Ahora cualquier
nombre nativo (XRP Ledger, Ripple, Hedera Hashgraph, Stellar
Lumens) lleva su memo automático en el QR; en otra cadena
(BEP20, ERC20...) el memo nativo no se aplica.

Añadido modelos: encima de la rejilla de modelos del
repositorio, contorno propio con «ELEGIDOS: N DE M MODELOS»
y «ELEGIDO: nombre» siempre visible; cada modelo en su
contorno con su número (N DE M), su nombre y «ELEGIDO ✓» en
verde si está elegido; el botón ELEGIR lleva su propio
contorno y va al 80 % del ancho de la celda, más chico que
antes (ocupaba todo el ancho).
