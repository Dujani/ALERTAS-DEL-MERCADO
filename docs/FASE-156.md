<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 156 — Mismo formato clasificado en Congreso y EDGAR

Versión 1.6.0 Alfa, versionCode 157. Rama
`fase156-formato-oficial` desde fase 155
(`050809a`). Autorizada por Dujani el 2026-12-25
19:08 CST («Sí, implementa el mismo formato en
Congreso y EDGAR») tras sus capturas donde el
rastreador del Congreso salía como pared de texto
sin el formato de las noticias clasificadas, y
autorización expresa 19:10 CST para procesar el
clon pese al aviso de seguridad.

1. Causa: el Congreso de la fase 155 entró como
bloque de texto corrido dentro de Noticias sin
reutilizar la tarjeta clasificada (peso mexicano,
China, impacto alto, análisis IA: contorno
industrial, icono del activo, titular, impacto
con decimales y barritas, variación, minigráfica,
publicado por, declara, correlación
noticia-precio, tono, fuentes, entrada, objetivo,
stop, verificada), pared de letras sin contorno
por operación, sin icono, sin impacto visual, sin
entrada/objetivo/stop y consenso repetido en cada
fila.
2. Cada operación del Congreso como tarjeta igual
a las demás noticias (`TarjetaOficial156`):
contorno industrial octogonal propio, icono
oficial del activo en su placa, encabezado ticker,
CONGRESO y fecha de presentación con SEGUIDO o
CONTEXTO, impacto con decimales y barritas por
importe declarado, atraso, activo seguido y
reacción real, titular quién compró o vendió qué
y rango, variación y minigráfica reales, publicado
por House Clerk, declara el miembro, correlación,
tono por compra/venta, una fuente primaria
oficial, entrada/objetivo/stop ya calculados, pie
verificada y botón de abrir informe dentro de la
tarjeta, sin quitar información.
3. Información completa ordenada dentro de la
tarjeta sin pared repetida: activo, titular de la
cuenta, importe, opciones con strike y
vencimiento, fecha de operación, fecha de
declaración, días de atraso hasta 45, contexto
nunca señal al instante, número de informe,
presentación y reacción medida en renglones
claros; el consenso IA/algoritmos se despliega al
tocar «VER CONSENSO IA Y ALGORITMOS», no repetido
idéntico por operación del mismo activo.
4. Fechas y datos sin mezclar: la fila siguiente
parcial (S (partial)) o con dos fechas corta la
continuación del parser PTR y solo baja el
ticker/tipo de la propia fila; el nombre del
activo se limpia de fechas, importes, tipos y
restos de filas vecinas (`limpiarActivo156`), y
lo no legible con seguridad queda sin dato.
5. Mismo formato EDGAR: cada 8-K en Noticias y
cada trimestre XBRL en la ficha como tarjeta
clasificada con icono, impacto (importancia del
apartado / resultados), publicado por SEC EDGAR,
declara la empresa, apartado e importancia,
correlación, entrada, objetivo, stop y
verificada; ninguna noticia nueva con formato
distinto.
6. Cierre: rama propia desde fase 155, compilación
y pruebas, firma en Termux sin leer ni mostrar la
contraseña, publicación automática como más
reciente con commit junto, APK entregada, nada
instalado y comprobación en el RedMagic comparando
la tarjeta del Congreso contra la de peso mexicano
e impacto alto. Sin declarar perfecto antes de esa
comprobación.
