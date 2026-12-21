# Fase 65: Noticias universales de todo el mercado

Autorizada por Dujani el 2026-12-21. Capturas
1000514255_195_wzvp.jpg (Noticias con TODO/BTC/ETH/REGULAC/ETF)
y 1000514256_196_eebi.jpg (al abrir mandaba a Expediente BTC).

## Botones de mercados
Los botones TODO/BTC/ETH/REGULAC/ETF se sustituyen por la lista
de Mercados: los diez mercados (Cripto, Acciones, Forex,
Materias primas, Indices, Bonos, ETF, Derivados, REITs y
Mercado monetario), mismo diseno Chip43 industrial, en fila
con scroll. Tocar un mercado filtra las noticias que afectan
a ese mercado; tocarlo otra vez vuelve a todo el mercado.

## Abrir noticia: directo al que mas afecta
Causa: P011 usaba el primer activo enlazado y, si no habia,
caia en ACTIVOS[0] (BTC) aunque la noticia no hablara de BTC.
Ahora Fase65Core detecta afectados en todo el mercado
(cripto, acciones/empresas, forex/divisas, materias primas,
indices, bonos, ETF, derivados, REITs, monetario) por alias
ponderados: titular x3, resumen x1. Al abrir manda directo al
mercado/divisa/criptomoneda/materia prima/empresa que mas
afecte, con su precio, grafica y boton de abrir su apartado.
Si son varias, se ven los apartados de cada una con precio,
variacion y acceso. Sin afectado detectado se declara
MERCADO POR IDENTIFICAR, nunca BTC al azar.

## Semaforo, quien publico y resumen extenso
Semaforo: rojo el que mas afecta, amarillo los que afectan
menos (en la lista y en el detalle). Etiqueta PUBLICO con la
fuente y quien declara si se detecta. Resumen IA extenso y
especifico construido solo con datos reales del expediente:
que paso, detalle de las fuentes, mercado que mas afecta,
tambien afecta, quien lo publico, verificacion, tono y cifras
en contraste. No inventa hechos.
