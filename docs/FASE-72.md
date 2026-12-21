# Fase 72: RADAR RECTANGULAR

Orden de Dujani (2026-12-21, captura Radar en vivo):

1. Quitar el circulo gris que rodea el radar.
2. Todas las lineas y circulos abarcan todo el interior del
   rectangulo, lineas verticales incluidas; el radar escanea
   todo el rectangulo y la linea llega a todos los puntos al
   dar vueltas, sin quitar el color de fondo fuera del radar.
3. Quitar los botones fijos laterales (PLATA, NVDA, NASDAQ,
   USD, XRP) y agregar unos 20 botones en total en movimiento
   con el mismo diseno de los que ya se movian, de diferentes
   mercados aleatoriamente.
4. Quitar los puntitos rojos y verdes sueltos que no son
   botones.
5. En todos los radares de la aplicacion.

## Implementacion

- Componente compartido `PanelRadar51` + `Radar43`, usado por
  Radar en vivo (002), Contagio (018), Deteccion en vivo
  (020) y Vigilancia (033): un solo cambio cubre todos los
  radares vivos. Los radares de pantallas heredadas
  (Fase20/24/35, UnoAUno, Ejemplo) no son alcanzables desde
  la navegacion actual.
- `Fase72Core`: 20 botones, rotacion 10 s, rebote rectangular
  normalizado sin recorte al disco (conserva el ritmo 30 %
  mas lento de la fase 71), radio de barrido = mitad de la
  diagonal para llegar a las esquinas, fracciones de circulos
  (elipses de borde a borde) y de lineas verticales y
  horizontales que cruzan todo el rectangulo.
- `Radar43` reescrito: fuera el aro metalico gris con
  remaches, fuera los 5 chips fijos laterales y fuera las
  luces/puntitos sueltos de la fase 53. Interior verde oscuro
  de todo el rectangulo, matriz de puntos de fondo y EN VIVO
  al pie como antes; grados 0/90/180/270 en los bordes del
  rectangulo.
- Botones: icono oficial de cada mercado en placa industrial
  con punto verde alcista o rojo bajista segun la variacion
  real (gris honesto si aun no hay cotizacion), rebotando por
  todo el rectangulo. Pool = todo el mercado con cotizacion
  real sin repetir; al abrir un apartado con radar se cargan
  las cotizaciones de los diez mercados con el mismo
  mecanismo de Inteligencia IA (`cargarMercado54`), para que
  haya 20 mercados reales. Si hubiera menos de 20 con
  cotizacion se muestran los que hay, sin repetir ni
  inventar.
- Version 1.1.57-fase72, versionCode 74.

## Pruebas

`Fase72Test`: sin aro gris ni fijos ni puntitos, 20 botones y
rotacion 10 s, barrido que alcanza las esquinas (mitad de la
diagonal), circulos/lineas de borde a borde, rebote
rectangular sin detenerse que alcanza esquinas, ventana de
20 sin repetir. CI y comprobacion de Dujani en su RedMagic
pendientes al entregar; sin declarar perfecto ni 1:1.
