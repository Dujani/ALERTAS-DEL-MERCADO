<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 146 — Mapa de calor preciso, neutro amarillo

Versión 1.5.0 Alfa, versionCode 147. Rama
`fase146-mapa` desde fase 145.

Tres puntos autorizados por Dujani el 2026-12-25, todo
detallado sin resumir nada:

1. **Neutro amarillo resplandor** — Neutro amarillo no
   negro, colores mapa calor con resplandor difuminado
   sin tapar velas.
   - Antes: el neutro era oscuro/negro en el marcador
     y había un resplandor fijo verde arriba y rojo
     abajo (fase 134), como si arriba siempre hubiera
     compra y abajo venta.
   - Ahora: el color depende de la liquidez real de
     cada precio, no de estar arriba o abajo. Verde
     donde domina la compra, rojo donde domina la
     venta y amarillo neutro donde compra y venta
     están equilibradas (compra entre 41 % y 59 % de
     la fila). Donde no hay liquidez del libro no se
     pinta nada: el vacío no es neutro. Cada fila
     lleva halo radial y degradado vertical de cinco
     filas (resplandor) con pico según su liquidez,
     tenue para que las velas se distingan encima, y
     el marcador junto al nombre es verde, amarillo
     y rojo como el mapa.
2. **Preciso libro real precio** — Niveles compra venta
   libro real cerca precio, intensidad por cantidad
   relativa, refresco sincronizado velas, sin libro
   sin inventar.
   - La liquidez se agrupa por precio en 36 filas del
     tramo visible de la temporalidad elegida. La
     intensidad es logarítmica frente a la fila mayor
     (un muro enorme no apaga el resto) y se atenúa
     con la lejanía al precio actual. El porcentaje
     junto a MAPA DE CALOR y el voto interno del
     indicador usan el desequilibrio ponderado por
     cercanía: manda la liquidez que el precio puede
     tocar ya, no la lejana. El libro se sigue
     refrescando cada 5 s sincronizado con las velas
     (precio 3 s, velas 15 s). Sin libro real en ese
     mercado no hay mapa y el nombre va en rojo,
     declarado, nunca calor inventado.
3. **Cómo más aplicar preciso** — Liquidez por precio,
   muros compra venta, desequilibrio, absorción,
   cambio niveles, temporalidad elegida, todo mercado
   fuente real declarada.
   - Liquidez por precio y desequilibrio por fila y
     total ponderado, como arriba. Muros: fila con
     liquidez muy superior al resto (≥2,2× el
     percentil 75 y intensidad alta) con núcleo
     brillante en su precio exacto. Cambio de
     niveles y absorción probable: se guarda la foto
     anterior del mismo libro y se compara cada fila;
     un nivel cercano que pierde la mitad o más de su
     liquidez entre fotos se marca con rombo amarillo
     como absorción probable (declarada probable: sin
     operaciones ejecutadas de la fuente no se puede
     distinguir absorción de retiro). Temporalidad
     elegida: el tramo visible y las filas siguen a
     las velas de esa temporalidad. Todo el mercado
     sin excepción donde la fuente da libro real
     (Kraken Depth público sin clave donde el activo
     tiene par); donde no lo da, sin dato declarado
     en rojo, sin inventar.

Dónde: `graficas/MapaCalor146.kt` (núcleo),
`diseno/GraficoIndicadores121.kt` (dibujo y
resplandor), `diseno/PrimitivasPantallasUi.kt` (foto
anterior del libro), voto ponderado en
`graficas/Indicadores121.kt` y
`graficas/Sincronia129.kt`. Prueba nueva
`Fase146Test`; pruebas heredadas de versión y del
resplandor fijo anterior actualizadas.

Honesto: no perfecto ni 1:1; falta su comprobación en
el RedMagic y su captura manda.
