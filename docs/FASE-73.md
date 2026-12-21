# Fase 73: FONDO DE PUNTITOS, 50 BOTONES, MOVIMIENTO MAS
LENTO Y TODA LA APLICACION INDUSTRIAL

Orden de Dujani (2026-12-21):

1. Volver a implementar el diseno de fondo dentro del
   rectangulo del radar que la fase 72 quito: puntitos
   verdes en la mitad izquierda y puntitos rojos en la
   mitad derecha, en todos los radares.
2. 50 botones interactuando dentro del rectangulo, con el
   mismo diseno de los ya implementados (icono oficial en
   placa industrial, punto verde alcista o rojo bajista
   segun la variacion real, gris honesto sin cotizacion),
   de mercados aleatorios rotando por todo el mercado;
   cargar las cotizaciones reales de los diez mercados para
   que haya 50 sin repetir ni inventar; si hay menos,
   mostrar los que hay.
3. Movimiento 50 % mas lento que el actual (factor 0.5
   sobre la velocidad de la fase 72), rebote aleatorio en
   bucle sin detenerse, en todos los radares.

Se mantiene lo de la fase 72: sin circulo gris, lineas y
circulos abarcando todo el rectangulo, barrido a todos los
puntos, sin botones fijos laterales ni puntitos sueltos que
no sean botones (el fondo de puntitos es textura).

## Implementacion

- Componente compartido `PanelRadar51` + `Radar43`, usado
  por Radar en vivo, Contagio, Deteccion en vivo y
  Vigilancia: un solo cambio cubre todos los radares vivos.
- Causa de la perdida del fondo en la fase 72: la matriz de
  puntitos se dibujaba antes del rectangulo verde opaco del
  interior, que la tapaba entera. Ahora el interior se
  dibuja primero y la textura de puntitos encima, debajo de
  lineas, elipses, barrido y botones: verdes con
  `x < mitad`, rojos con `x >= mitad`, separacion 14 px,
  radio 2.6 px y alfa por semilla como el diseno original.
- `Fase73Core`: 50 botones, rotacion aleatoria cada 10 s,
  factor 0.5 sobre la fase 72 (absoluto 0.35 = 0.7 x 0.5),
  rebote rectangular de la fase 72 avanzando a la mitad de
  velocidad con reloj de fotogramas acumulando segundos
  reales (sin el salto al reiniciar un ciclo fijo), pool
  solo con cotizacion real y sin repetir simbolo ni clave
  de fuente (ORO/GC comparten GC=F y solo entra uno; BTC
  principal y BTC de Cripto solo entran una vez).
- Cotizaciones: al abrir un apartado con radar se cargan
  los diez mercados (82 simbolos) como en la fase 72, ahora
  aplicadas conforme llegan y con maximo 16 peticiones
  Yahoo a la vez para no disparar el limite de la fuente.
  Los diez mercados dan mas de 50 mercados unicos con
  cotizacion; si en un momento hay menos de 50 con
  cotizacion real se muestran los que hay, sin repetir ni
  inventar, con punto gris honesto si aun no hay dato.
- Version 1.1.58-fase73, versionCode 75, instalable encima
  de v1.1.57.

## Pruebas

`Fase73Test`: puntitos verdes/rojos por mitades y textura,
50 botones y rotacion 10 s con ventana sin repetir y pool
menor mostrando los que hay, pool sin repetir simbolo ni
clave y solo con cotizacion, universo de los diez mercados
con mas de 50 unicos, velocidad media medida la mitad que
la fase 72 (razon 0.45-0.55) y rebote de las 50 semillas
sin detenerse dentro del rectangulo. CI y comprobacion de
Dujani en su RedMagic pendientes al entregar; sin declarar
perfecto ni 1:1.

## Agregado: toda la aplicacion industrial

Diseno industrial, placas, relieve y colores en toda la
aplicacion, sin excepcion, sin inventar nuevas funciones o
apartados: solo capa visual sobre lo que ya existe en el
codigo, sin quitar funciones.

Auditoria de elementos genericos/planos: el MaterialTheme
raiz solo fijaba 11 roles de color y 3 formas, asi que los
demas roles (contenedores, superficies contenedor, tinte,
inversos, error contenedor) quedaban en el morado/gris por
defecto de Material. Eso pintaban los controles existentes
sin colores propios: Button x20, OutlinedButton x7,
TextButton x5, FilterChip x22, OutlinedTextField x23,
TextField x1, BasicTextField x1, Switch x16, Slider x6,
AlertDialog x3, Card x1 y progresos x8, en cualquier
apartado, menu, submenu, dialogo, lista o control. Los
Dialog x6 propios ya usan placa Placa43. No hay
DropdownMenu, Checkbox, RadioButton, TabRow, Snackbar ni
selectores de fecha/hora en el codigo.

Correccion (`Fase73Industrial`): esquema completo con los
tokens industriales existentes (Fase47Core grafito/acero +
naranja de contorno de Fase48Core, ambar, verde de estado
y rojo critico solo con significado) y radios mecanizados cortos
de placa en todos los tamanos (MaterialTheme solo acepta
CornerBasedShape; la placa octogonal forma42 sigue en
Placa43 y primitivas),
aplicado en el MaterialTheme raiz. Cubre toda la
aplicacion sin tocar logica, datos, navegacion ni
funciones. Prueba `todaLaAplicacionIndustrialSinDefectosMaterial`
en `Fase73Test`.
