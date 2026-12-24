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
