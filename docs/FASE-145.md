<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 145 — Temporalidad del cálculo propio, la misma de las gráficas

Versión 1.4.9 Alfa, versionCode 146. Rama
`fase145-temporalidad` desde fase 144.

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

1. **Temporalidad cálculo elegir** — Cálculo propio
   tendrá temporalidad elegir cada cuánto analiza,
   misma temporalidad puesta gráficas.
   - Antes: el cálculo propio FĒNXĪ de miedo/codicia
     se analizaba fijo cada hora (cubeta por hora y
     etiqueta «CADA HORA»), sin poder elegirlo y sin
     relación con la temporalidad de las gráficas.
   - Ahora: la cadencia del cálculo propio es la
     misma temporalidad que se le puso a las gráficas
     (15S, 30S, 1M, 5M, 15M, 30M, 1H, 4H, 12H, 1D,
     1S o 1MES). La elección es una sola y
     persistente (`TemporalidadPersistente143`, fase
     143): la que se elige en la gráfica manda en el
     cálculo propio y la que se elige en el selector
     nuevo del cálculo propio (mismo diseño industrial
     de botones) queda también en las gráficas, y
     persiste al salir, volver y reabrir la
     aplicación.
   - El análisis se repite al entrar en cada cubeta
     de esa temporalidad y la primera vez al llegar
     las primeras cotizaciones y expedientes reales,
     sin inventar. La etiqueta dice «CADA» seguida de
     la temporalidad elegida. El historial y el
     aprendizaje de pesos siguen la misma cadencia
     elegida: un punto y una comparación por cubeta,
     con el tope de historial ya existente, así que
     en temporalidades cortas el historial guardado
     cubre menos tiempo, declarado sin fingir.
   - Dónde: `CalculoPropio145` en
     `pantallas/MiedoPropio120.kt` y cadencia,
     selector y etiqueta en
     `pantallas/PantallasPrincipales.kt`. Prueba nueva
     `Fase145Test`; pruebas heredadas de versión
     actualizadas.
   - Honesto: sin dato real un componente sigue
     declarando SIN DATO con su barra vacía en rojo
     (fase 144), sin inventar. No perfecto ni 1:1;
     su comprobación en el RedMagic manda.
