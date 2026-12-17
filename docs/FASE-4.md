# Fase 4 (0.4.0-fase4): intermercado y grafo

## Series históricas reales

- Kraken OHLC diario (`interval=1440`) para BTC, ETH, XRP, XLM y HBAR;
  Yahoo Finance chart `range=6mo&interval=1d` para oro, plata, petróleo
  (futuros), Nasdaq, S&P 500, índice dólar y USD/MXN. Reverificado en
  vivo el 2026-12-17: ambos responden 200 con serie diaria.
- Se guardan en Room (base v4, migración desde v3 conservando reglas,
  alertas, expedientes, ajustes y caché) con fuente y hora de descarga;
  se refrescan si tienen más de 6 horas. Sin conexión se calcula con la
  caché guardada diciendo su antigüedad.
- Activo sin serie suficiente: se dice en pantalla y sus pares no
  muestran coeficiente. Nada se rellena con datos inventados.

## Correlaciones calculadas

- Rendimientos logarítmicos diarios alineados por día UTC; un
  rendimiento solo se calcula si el punto anterior está a 4 días o
  menos (fin de semana/festivos), sin inventar tramos con huecos.
- Pearson por ventanas de 7, 30 y 90 días entre los 12 activos, con
  muestras mínimas (4 / 12 / 35), número de muestras, fuerza, hora de
  cálculo y cambio frente a la ventana anterior de igual longitud.
- Explicación visible: correlación no es causalidad.

## Grafo, matriz y divergencias

- Grafo tocable con los 12 activos y las entidades más citadas con
  ellos en los expedientes actuales. Aristas tipificadas y
  distinguibles por color: correlación calculada 30 días (|r| ≥ 0,35),
  co-mención en expedientes (con enlace a cada expediente) y relación
  estructural conocida con explicación. Cada arista: intensidad,
  evidencia, confianza, vigencia y actualización.
- Matriz/mapa de calor por ventana; «—» sin muestras suficientes.
- Relaciones positivas y negativas más fuertes con Δ frente a la
  ventana anterior.
- Divergencias: pares con |r30| ≥ 0,50 moviéndose hoy contra lo
  esperado sobre un umbral % editable. A investigar, no oportunidad
  confirmada.

## Contagio y ruptura

- Cadena de contagio desde un expediente elegido: activos conectados
  por aristas con evidencia, dirección potencial solo como hipótesis
  con evidencias e invalidación, sin señal de compra o venta. El
  propio expediente no cuenta como evidencia de contagio.
- Alerta opcional de ruptura de correlación (apagada por defecto):
  avisa si un par cambia su r de 30 días frente a la ventana anterior
  más que el umbral elegido (Δ ≥ 0,25 / 0,35 / 0,50), con
  enfriamiento de 24 h por par, al actualizar y en segundo plano si
  está activa. La notificación abre Intermercado.

## Límites honestos

- Yahoo puede dar el último cierre de mercado cerrado; la serie diaria
  de futuros e índices solo tiene días de cotización.
- La co-mención depende de los expedientes cargados y de su estado de
  verificación; no prueba relación económica.
- Las relaciones estructurales son contexto conocido, no medición; su
  fuerza real la dice la correlación calculada de cada ventana.
