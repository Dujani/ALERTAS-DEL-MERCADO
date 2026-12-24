# Fase 120 — Miedo y codicia propio (v1.2.4 Alfa, vc121)

Doce puntos autorizados por Dujani, sin resumir:

1. alternative.me tal cual: velocímetro, ayer, dato CDMX,
   actualización diaria y gráfica de meses 1 a 12, sin mezclar.
2. Deslizar izquierda/derecha (o botones ALTERNATIVE.ME /
   CÁLCULO PROPIO FĒNXĪ) al cálculo propio, mismo formato:
   mismo velocímetro, misma gráfica con meses ENE a DIC y
   misma información.
3. Declarado CÁLCULO PROPIO FĒNXĪ con su hora, nunca como
   dato de alternative.me.
4. Cada hora volatilidad real: variación horaria y dispersión
   de las cotizaciones reales.
5. Cada hora volumen real: volumenRatio frente a su media,
   con dirección del movimiento.
6. Cada hora dominancia BTC real: CoinGecko global sin clave,
   fuente declarada.
7. Cada hora tendencias reales: CoinGecko trending sin clave,
   fuente declarada.
8. Noticias relevantes: expedientes de 24 h por impacto
   (NoticiasImpacto92) y tono.
9. IA disponible (análisis reciente FreeLLMAPI/local, si lo
   hay) y algoritmos implementados (Algoritmos31 sobre serie
   real de BTC, conteo con dato/total) votan en un número
   0 a 100 con su nivel.
10. Sin inventar: componente sin dato real se declara
    SIN DATO con motivo y no vota; sin ningún componente el
    valor propio es SIN DATO, no un número inventado.
11. Aprendizaje horario: los pesos de cada componente se
    ajustan comparando su voto anterior con el movimiento
    real posterior de BTC; historial propio horario guardado
    en el teléfono (la gráfica propia crece con cálculos
    reales, sin velas inventadas).
12. Publicar la actualización en el repositorio como más
    reciente (Latest), según la orden vigente de publicar
    todas las actualizaciones; sin instalar por Muse.

Dónde: `pantallas/MiedoPropio120.kt` (cálculo, fuentes,
aprendizaje, historial y gráfica propia) y
`pantallas/PantallasPrincipales.kt` (deslizar y vista en
Inicio). Pruebas: `Fase120Test`.

Límite honesto: la IA solo vota si hay un análisis IA
reciente ya generado en la aplicación; si no, se declara
sin dato. El historial propio empieza vacío y se construye
hora a hora en el teléfono.
