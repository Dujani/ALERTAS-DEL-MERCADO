# FĒNXĪ fase 134 · v1.3.8 Alfa

Tres puntos de la captura de Dujani del 2026-12-24: mini
cuadritos DEFIENDE SOPORTE, COMPRA MINORISTA, etcétera.

1. **Todos los mini cuadritos enlistados** — Verificado: los
   24 tipos están en `BotonesFlotantes130.Tipo` (compra y
   venta minorista, institucional y ballena; fondos/ETF;
   derivados; acumulación y distribución; liquidez barrida
   arriba y abajo; orden oculta compra y venta; compra y
   venta por noticia; ballena a exchange y sale de exchange;
   pánico y euforia minorista; defiende soporte y defiende
   resistencia). Los que exigen fuente externa que la gráfica
   no tiene (fondos/ETF, derivados, noticia del momento y
   ballena moviendo a exchange) solo se dibujan si esa fuente
   entrega la señal; sin fuente no se inventan. El resto se
   detecta de las velas OHLCV reales y del libro real.
2. **Apartados en todas las velas pasadas** — Causa de que
   solo aparecieran unos pocos: la interfaz recortaba a los
   últimos 6 botones, acumulación/distribución y la orden
   oculta solo miraban la última ventana, y una vela con
   volumen normal no generaba cuadrito. Ahora cada vela
   visible, también las pasadas, muestra quién compra o
   vende: tamaño por volumen real (minorista desde x1.3,
   institucional x2.5, ballena x4 o nivel grande del libro)
   y, si el volumen no alcanza, la dirección real de la vela
   en el cajón menor (minorista) declarando el volumen o
   «sin volumen», sin inventar tamaño institucional ni
   ballena. Acumulación/distribución y orden oculta se
   calculan en cada vela, no solo al final. Todo se calcula
   de las velas de la temporalidad elegida (15M, 30M, 1H y
   todas), sincronizado con ella, y la primera vela de la
   derecha siempre se muestra con quién compra o vende,
   aunque sea bajista. En pantalla van por tandas
   intermitentes de 6 velas (visibles 6 s, ocultos 4 s,
   repiten cada 10 s avanzando de tanda) para que los mini
   cuadritos de las 36 velas no se tapen entre sí.
3. **Mapa de calor arriba verde y abajo rojo** — El
   resplandor difuminado ahora va verde arriba (compras) y
   rojo abajo (ventas), tenue sin tapar las velas. Las filas
   del libro de órdenes real conservan su color real donde
   esté cada nivel (compra verde, venta roja); por eso un
   nivel de venta grande arriba se sigue viendo rojo en su
   fila: es el dato real del libro, no se pinta inventado.

Versión 1.3.8-fase134, versionCode 135, actualiza encima de
v1.3.7. Publicación automática como más reciente con commit
junto, resumen solamente en el commit, sin instalar nada.
