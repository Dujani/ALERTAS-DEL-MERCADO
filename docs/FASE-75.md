# Fase 75 — Fondo negro brillante dentro de contornos

- Todo lo que esta dentro de un contorno: fondo negro, negro
  brillante, sin excepcion, en toda la aplicacion (botones,
  opciones, tarjetas, menus, submenus y dialogos).
- Shader AGSL compartido: base gris azulada sustituida por negro
  puro con banda especular, fresnel y borde superior reforzados
  para el brillo; alfa 1.0. Contornos naranja intactos.
- 45 fondos interiores oscuros heredados (degradados cobre y
  superficies) en lineas background/gradient pasan a negro.
- Tokens centrales ya negros desde fase 74; Fase75Core los fija
  y Fase75Test los verifica.

- Excepcion: los radares conservan su fondo (verde con puntitos
  verde/rojo); PanelRadar51/Radar43 no se tocaron.

- Sistema global de contornos: Contornos75 administrador
  central; CONTORNO y ALTURA globales e independientes,
  persistidos en DataStore, aplicados en tiempo real via
  LocalTema48. Sin redondez: formas Material CutCornerShape
  octogonales aplicadas en la raiz (antes RoundedCornerShape
  y nunca se aplicaban: auditoria fase 75).

- Radares sin lineas: fuera circulos verdes, lineas verdes
  (rejilla y radios) y linea/sector que escanea, en todos los
  radares (Radar43 compartido). Conservan fondo de puntitos
  verde/rojo y 50 botones en movimiento.

- Sistema universal de graficos: Graficos75 motor OHLC unico,
  temporalidades 15S 30S 1M 5M 15M 30M 1H 4H 12H 1D 1S 1MES
  en los botones de Grafico43 (scroll horizontal), velas
  japonesas desde datos reales Kraken/Yahoo/CoinGecko/ticks;
  15S/30S con ticks en vivo (sin historico de segundos en
  fuentes gratuitas, declarado). Otros graficos intactos.
