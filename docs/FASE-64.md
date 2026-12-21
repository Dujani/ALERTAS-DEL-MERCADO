# Fase 64: tarjetas normales y radar clonado

Autorizada por Dujani el 2026-12-21 12:22 CST. Skill:
Clonacion pro universal.

## Tarjetas muy altas (capturas 1, 2 y 4)

Causa raiz verificada en codigo: `Spark43` llevaba
`Modifier.fillMaxWidth()` dentro de una `Row`
(`FilaActivo43`, usada en MOVIMIENTOS DETECTADOS y Mercados,
y la tarjeta de Seguimiento). El Canvas se quedaba con todo
el ancho, nombre y precio se apretaban a unos pocos dp y el
texto se partia letra por letra en vertical (NVDA, S&P 500,
$141.86 USD), estirando la tarjeta.

Correccion: la grafica ya no impone ancho; en fila lleva
ancho fijo de 92 dp y alto 38 dp, y nombre/precio/variacion
van en una linea. En las tarjetas de Inicio (columna) sigue
de extremo a extremo como pidio en la fase 59. Auditoria:
los unicos tres usos de `Spark43` quedan cubiertos.

## Radar (tercera imagen -> cuarta)

Forense de la tercera imagen (1008x659): panel oscuro con
matriz de puntos verdes a la izquierda y rojos a la derecha,
disco circular central verde oscuro con aro metalico grueso
y remaches, anillos concentricos y radios verdes, sector de
barrido verde brillante hacia la derecha, puntos verdes y
rojos con etiqueta T-01..., grados 0/90/180/270 en el aro,
etiqueta RADAR EN VIVO en cian arriba a la izquierda, EN VIVO
en verde arriba a la derecha, chips octagonales oscuros con
borde verde BTC/ETH/XRP/XLM/HBAR con su variacion, y pastilla
ALCANCE 360 verde al pie.

Reconstruido en `Radar43`/`PanelRadar51`, compartidos por
todos los radares (Radar en vivo, Contagio, Deteccion en
vivo, Vigilancia), con datos reales en chips y puntos y el
barrido animado. Sin quitar botones ni datos: MIEDO/CODICIA,
EN VERDE, VOLUMEN MEDIO y MOVIMIENTOS DETECTADOS quedan como
estaban, con las tarjetas ya de altura normal.

Medicion honesta: sin captura en su telefono no se declara
1:1; clase E hasta su comprobacion en el RedMagic.
