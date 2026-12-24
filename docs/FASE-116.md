# Fase 116 — Fuentes: barras de tamaño y catálogo alfabético

Capturas de Dujani `1000517236_5_68yi.jpg` (FUENTES: tamaño
principal 40/100 y descripción 18/100 sin cambiar nada) y
`1000517132_6_tu1r.jpg` (DESCARGAR FUENTES sin orden).

1. Causa: la fase 114 dejó las barras sin efecto en el texto
   central (`temaSinEscala`) para forzar dos tamaños exactos.
   Ahora cada etiqueta usa su barra: principal (títulos y
   botones) con TAMAÑO PRINCIPAL y descripción, etiquetas y
   números con TAMAÑO DE DESCRIPCIÓN. Con 50/50 quedan los
   tamaños de la captura de Noticias (16 y 13); escala
   0 = 0.6, 50 = 1.0, 100 = 1.4. Se aplica al momento en
   toda la app porque el tema sale de `state.ajustes`, que
   `guardarAjustes` actualiza en la UI antes de persistir.
2. DESCARGAR FUENTES organizado alfabético A-Z completo:
   catálogo en red, caché guardada y respaldo sin red, sin
   duplicados y sin quitar ninguna de las 1000 fuentes
   (primero se eligen las 1000 de siempre, después se
   ordenan). Cada nombre sigue con su propia fuente y el
   diseño en dos columnas no cambia.
3. Solución de patrones (añadido): compilar una vez y
   reutilizar. Los patrones fijos del camino de noticias
   viven en `Patrones116` compilados una sola vez; buscar
   palabras y entidades con frontera [a-z0-9] ya no
   compila un patrón por alias (indexOf con la misma
   regla), y ordenar por impacto calcula grupo e impacto
   una sola vez por expediente en vez de en cada
   comparación. Memoria estable cargando noticias.
4. Listado de 16 puntos (añadido), estado de cada uno:
   1 patrones una vez y reutilizar (Patrones116);
   2 lotes (guardadas 60 primero, fuentes por lote);
   3 tope de lectura 2 MB por fuente;
   4 importante primero (orden por impacto);
   5 resultados reutilizados (cache afectados e impacto
     acotadas, catalogo de entidades una sola vez);
   6 vigilancia con el mismo impacto cacheado;
   7 guardadas primero al abrir;
   8 nuevas entran por lote sin esperar a la mas lenta;
   9 importante de impacto alto junto a confirmadas;
   10 prefetch en fondo de afectados e impacto;
   11 iconos vectoriales con remember, sin red;
   12 visible primero (12 tarjetas y VER MAS);
   13 duplicadas fuera por enlace y titular;
   14 indice por token para agrupar;
   15 fondo (Dispatchers.Default/IO, nunca pantalla);
   16 paralelo con semaforo 8 y actualizacion por fuente
     sin recargar todo ni cerrar si una falla.
5. INVÍTAME UNA CARIÑOSA (añadido): tamaños principal y
   descripción también ahí por el texto central y el
   campo de monto libre con la barra de descripción;
   mismo diseño industrial del tema en sus placas
   (textura y marco de metal, relieve) y contornos con
   el grosor y la brocha de color del tema elegido, sin
   cambiar su diseño ni sus funciones.
6. Cierre modelos IA e imagen gigante (añadido): la
   rejilla de modelos limita lo visible a 30 y carga por
   partes con VER MÁS MODELOS, con la selección guardada
   intacta; la imagen del zorro de notificaciones se
   decodifica una vez, muestreada a su tamaño visible y
   guardada para reutilizar, sin decodificarla entera en
   cada aviso.
