# Fase 54: radar 30 % menos, ajustes que se aplican y Modificar fuentes

Orden de Dujani (2026-12-21): altura/contorno del radar 30 % menos
ancho/alto en todos los radares, circulos mas coloridos, sin lineas
que conecten los puntos brillantes; Ajustes (tipo de fuente,
contorno, ancho, intervalo, sensibilidad IA) no se aplicaban:
corregido; debajo de los botones de fuentes, boton MODIFICAR
FUENTES para descargar fuentes o subirlas en TTF/OTF/ZIP y
aplicarlas a todas las letras de la aplicacion.

## Causa de que Ajustes no se aplicara
- Los controles de P038 usaban `remember` sin clave: capturaban los
  valores por defecto (SISTEMA, 60/100, 50/100, 5 min, 2.5) antes
  de que DataStore cargara y nunca se actualizaban; al guardar
  pisaban lo guardado con esos defectos.
- Solo se aplicaba al pulsar GUARDAR AJUSTES, el contorno/ancho
  solo tocaban unas pocas primitivas, REDONDA era casi identica a
  SISTEMA y el intervalo nuevo esperaba a que terminara la espera
  anterior del bucle.

## Correccion
- `remember(clave)` con el valor real de Ajustes en fuente,
  contorno, ancho, intervalo y sensibilidad.
- Aplicacion inmediata al mover/tocar cada control y persistencia
  en DataStore en orden (mutex en el ViewModel).
- Contorno en placas, chips, botones, buscador y panel radar;
  ancho en botones, interruptores y deslizadores; borde y escala
  con mas recorrido (0-100).
- Intervalo: el bucle comprueba cada 5 s, el nuevo intervalo
  manda al momento. Sensibilidad Z alimenta el detector de
  anomalias con el valor guardado.
- Fuente: LocalTextStyle + tipografia Material completa + texto
  Canvas (velocimetro e intermercado) + puerta de seguridad.

## Modificar fuentes
- Boton MODIFICAR FUENTES debajo de SISTEMA/SERIF/MONO/REDONDA.
- Descargar: catalogo Google Fonts (Orbitron, Rajdhani, Exo 2,
  Oswald, Montserrat, Roboto, Open Sans, Lato, Playfair Display,
  JetBrains Mono) en TTF real, guardado en el telefono.
- Subir: TTF/OTF/TTC directo o ZIP/comprimido con fuentes
  (prefiere Regular); valida cabecera y que Android la carga.
- Aplicar/quitar personalizada; persiste al reabrir.

## Radar
- Todos los radares (002/018/020/033, PanelRadar51+Radar43):
  70 % de ancho y alto (370 -> 259 dp), centrados.
- Circulos/anillos mas coloridos: naranja, ambar, verde, rojo,
  cian y cobre con halo, en todo el contorno.
- Sin lineas que conecten los puntos brillantes ni pulso
  recorriendolos; quedan barrido, anillos y luces aleatorias.

## Apartados faltantes y diez mercados
- 050 Vulnerabilidades, 051 Portafolio, 052 Bonos, 053 ETF,
  054 Derivados, 055 REITs, 056 Mercado monetario y 057 Diez
  mercados, todos con diseno industrial y precios reales Yahoo.
- Modulos completos: Cripto, Acciones, Forex, Materias primas,
  Indices, Bonos, ETF, Derivados, REITs y Monetario, con resumen,
  buscador, orden, senal IA por fila, seguir y detalle.
- Portafolio manual guardado en el telefono, valorado con
  precios reales, peso y P/L por posicion.
- IA y analisis de senales completos por activo con entrada,
  objetivo, stop, fuerza, evidencias e invalidacion;
  Oportunidades sin recorte y con entrada/objetivo/stop.
- Campanas con diseno industrial en cabecera, barra inferior,
  Secciones, Ajustes y filas de alertas.
