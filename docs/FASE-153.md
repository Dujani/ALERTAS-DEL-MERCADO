<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 153 — Escáner de los tres setups con nombre propio

Versión 1.5.7 Alfa, versionCode 154. Rama
`fase153-escaner-setups` desde fase 152 (`c161d16`).

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

4. **Escáner de los tres setups con nombre propio sobre
   todo el mercado por lotes en Mercado y Señales,
   complementado con la IA y con todos los algoritmos** —
   Se van a detectar con definición cerrada y nombre
   propio la ruptura del rango de apertura, la bandera
   alcista y el rebote de sobreventa, además de los
   setups de premercado donde la fuente dé datos de
   premercado reales, adaptados a todo el mercado que
   FĒNXĪ sigue sin excepción y no solamente a acciones
   de Estados Unidos, trabajando por lotes y bajo
   demanda y declarando la cobertura real y cuántos
   mercados tienen cotización real en ese momento, con
   los filtros de precio mínimo y volumen mínimo
   declarados en pantalla, mostrando la lista de
   candidatos del día en Mercado con cada candidato
   identificado por su setup con nombre, su señal
   completa, el voto de los treinta y un algoritmos de
   mercado, el voto de los cincuenta algoritmos de
   noticias, los indicadores visibles, el aprendizaje,
   las noticias relevantes, la entrada, el objetivo y el
   stop ya calculados, la probabilidad de la máquina del
   tiempo cuando haya velas reales suficientes y el
   acceso directo a su gráfica con las mini ventanas,
   complementándose con la IA disponible para explicar
   qué apoya y qué contradice cada candidato, sin
   repetir la puntuación general que ya existe como si
   el setup y el consenso fueran exactamente la misma
   información, y usando el universo de acciones de los
   directorios públicos de Nasdaq Trader como fuente
   nueva declarada sin clave y verificada respondiendo
   antes de prometerla.

Dónde quedó, sin resumir:

- `trading/EscanerSetups153.kt`: núcleo y panel
  industrial de placas con relieve y colores existentes
  (Placa43, Boton43/Chip43, Verde43/Rojo43/Ambar41/
  Crema42/Suave43), títulos 15 y descripciones/números
  12, conectado en Mercado (`pantallas/
  PantallasPrincipales.kt` P003, lista de candidatos del
  día) y en Señales (P005, mismo panel con el mismo
  estado y la misma caché compartida entre las dos
  pantallas, sin escanear dos veces lo mismo).
- Los tres setups con nombre propio y definición
  cerrada, adaptados a todo el mercado que FĒNXĪ sigue
  sin excepción (cripto, acciones, índices, metales,
  energía, divisas y el resto del universo seguido, no
  solamente acciones de Estados Unidos): RUPTURA DEL
  RANGO DE APERTURA es el primer cierre completo de vela
  de cinco minutos sobre el máximo del rango de quince
  minutos, con sesión real de bolsa 09:30–09:45
  America/New_York o ventana equivalente declarada
  00:00–00:15 UTC en cripto 24/7 y mercados sin apertura
  diaria simple, tal cual la fase 152 sin fingir
  apertura; una mecha sobre el máximo sin cerrar encima
  no cuenta, y si el último cierre completo vuelve bajo
  el máximo el candidato se declara INVALIDADO en rojo,
  no vigente. BANDERA ALCISTA es subida mayor que diez
  por ciento en diez sesiones y luego cinco cierres
  dentro de un rango de cinco por ciento (máximo menos
  mínimo sobre la media de los cinco cierres), con el
  mástil y la bandera medidos con sus números en la
  evidencia. REBOTE DE SOBREVENTA es RSI de catorce
  Wilder menor que treinta ayer y hoy cierre al alza
  sobre el cierre de ayer, con el RSI de ayer y el de
  hoy declarados.
- Setups de premercado solo donde la fuente da
  premercado real, declarándolo: verificado en vivo el
  2026-12-25 que Yahoo Finance chart con
  `includePrePost=true` trae velas reales de premercado
  (04:00–09:30 America/New_York) y declara
  `hasPrePostMarketData` y el periodo pre en su propia
  respuesta. Solo con ese dato real se detectan
  PREMERCADO · RUPTURA DEL MÁXIMO DE 20 DÍAS (precio
  real de premercado sobre el máximo cierre de las
  veinte sesiones anteriores), PREMERCADO ·
  RECUPERACIÓN DE LA MEDIA DE 20 (ayer cerró bajo la
  media de veinte y el premercado ya está sobre ella) y
  PREMERCADO · REBOTE DE SOBREVENTA RSI 30 (RSI de
  catorce Wilder menor que treinta en la sesión
  anterior y premercado sobre el cierre anterior). Sin
  premercado real de la fuente —cripto 24/7, mercados
  sin premercado o un símbolo que Yahoo no declara— se
  declara SIN DATO/PRÓXIMAMENTE con el motivo, sin
  fingir premercado donde no hay.
- Universo de acciones de los directorios públicos de
  Nasdaq Trader como fuente nueva declarada sin clave y
  verificada respondiendo antes de prometerla:
  verificado en vivo el 2026-12-25,
  `https://www.nasdaqtrader.com/dynamic/SymDir/
  nasdaqlisted.txt` respondió 200 sin clave (346.608
  bytes, 5.588 líneas) y `otherlisted.txt` respondió 200
  sin clave (544.897 bytes, 7.720 líneas). Son
  directorios de símbolos y nombres, no cotizaciones:
  fuera cabecera, pie con hora de creación y emisiones
  de prueba, clases con punto o barra convertidas a
  guion para la fuente de cotización declarándolo, y el
  precio y las velas de cada símbolo salen de las
  fuentes reales ya existentes; quien no traiga velas
  reales se declara fallado con su motivo. El catálogo
  de APIs (`apis/CatalogoApis.kt` y
  `apis/ApisGratuitas.kt`) deja de declarar Nasdaq
  Trader con clave/pago y lo declara directorios
  públicos sin clave, con el tiempo real de pago no
  usado ni prometido. Si los directorios no responden
  desde la red del teléfono, chip rojo PRÓXIMAMENTE
  pulsable con el motivo y el escáner sigue sobre el
  universo real seguido declarando esa cobertura.
- Por lotes y bajo demanda, sin descargar miles al
  abrir y sin congelar: nada se descarga hasta pulsar
  escanear; el lote es elegible de diez, veinticinco o
  cincuenta mercados (por defecto veinticinco), cuatro a
  la vez en segundo plano, con progreso real del lote en
  mercados procesados y porcentaje, botón de siguiente
  lote para seguir sobre todo el mercado y reinicio
  declarado al completar la vuelta al universo. Caché
  compartida de velas de cinco minutos entre Mercado y
  Señales y caché de un día de los directorios en el
  teléfono, declarada con su fecha.
- Cobertura real declarada en pantalla: escaneados
  sobre el total del universo (seguidos de todos los
  mercados que FĒNXĪ sigue sin excepción más el
  directorio Nasdaq Trader), cuántos tienen cotización
  real en ese momento, filtrados por precio mínimo,
  filtrados por volumen mínimo o sin volumen real, sin
  velas reales suficientes declarados, fallados con su
  motivo uno por uno y sin setup hoy. Un candidato sin
  velas reales suficientes se declara; no se inventa
  setup ni probabilidad.
- Filtros de precio mínimo y volumen mínimo editables y
  declarados en pantalla con sus valores por defecto
  (precio mínimo un dólar, volumen mínimo de sesión
  diez mil unidades de la fuente, declarando que las
  unidades de volumen son las de cada fuente y no son
  comparables entre mercados distintos); quien no pasa
  un filtro se cuenta y se declara filtrado, no
  desaparece en silencio.
- Cada candidato del día identificado por su setup con
  nombre y su definición cerrada, símbolo, nombre,
  categoría, fuente, precio y volumen de sesión reales,
  evidencia con los números que cumplieron la
  definición, entrada, objetivo en dos R exactos y stop
  ya calculados desde la definición del setup (ruptura:
  entrada en el cierre que rompió y stop en el punto
  medio del rango como la fase 152; bandera: entrada en
  el cierre de hoy y stop en el mínimo real de las cinco
  velas de la bandera; rebote: entrada en el cierre de
  hoy y stop en el mínimo real entre hoy y ayer;
  premercado: entrada en el precio real de premercado y
  stop en el nivel roto o recuperado o en el mínimo de
  las cinco sesiones anteriores, declarándolo en cada
  caso), su señal completa IA39 declarada por separado,
  el voto de los treinta y un algoritmos de mercado con
  cuántos tienen dato real, el voto de los algoritmos
  internos y de noticias del total de cincuenta (los
  diecinueve restantes, incluidos noticias impacto y
  noticias verificadas, declarándolo así porque el
  total real de la aplicación es cincuenta y no se
  inventan cincuenta de noticias aparte), los
  indicadores visibles con su voto, el aprendizaje, las
  noticias relevantes desde los expedientes reales, la
  probabilidad de la máquina del tiempo de la fase 149
  sobre la entrada, el objetivo y el stop del candidato
  cuando haya velas reales suficientes o su
  PRÓXIMAMENTE rojo con el motivo cuando no, y el acceso
  directo a su gráfica con las mini ventanas tocando su
  placa o su botón ABRIR SU GRÁFICA CON LAS MINI
  VENTANAS.
- Complemento con la IA disponible y todos los
  algoritmos reusando el consenso por grupos de
  `Complemento128` sin contar dos veces la misma
  evidencia: explica qué apoya y qué contradice cada
  candidato grupo por grupo, con evidencias, riesgos y
  faltantes, y declara en palabras que el setup con
  nombre sale solo de su definición cerrada con velas
  reales y el consenso es el voto conjunto, que no son
  la misma información y que no se repite la puntuación
  general como si fuera el setup. Sin análisis IA
  reciente de ese activo se declara; la IA no inventa el
  setup ni la probabilidad. Sin ejecutor de órdenes
  reales: esto detecta y explica, no compra ni vende
  nada.
- Atribución MIT: Jakeschincariol/day-trader-skill, MIT,
  copyright 2026 Jake Schincariol, en las licencias de
  terceros dentro de la app (`ajustes/AcercaDe.kt`,
  Ajustes → Acerca de → Licencias, ya desde la fase 149)
  y en este documento. El código es propio; la idea de
  los setups con nombre propio y definición cerrada se
  inspira en ese proyecto.
- Prueba nueva `Fase153Test` con cálculo real (ruptura
  del rango con ventana equivalente declarada, entrada,
  stop en punto medio y objetivo en dos R exactos,
  invalidado al volver bajo el máximo y mecha que no
  cuenta; bandera alcista con mástil mayor que diez por
  ciento y cinco cierres en rango, y la que no llega;
  RSI de catorce Wilder plano, en subida y sin cierres,
  rebote de sobreventa y el que sigue bajando;
  premercado real con ruptura del máximo de veinte,
  recuperación de la media de veinte y sobreventa RSI,
  y sin premercado de la fuente sin fingirlo; filtros de
  precio y volumen declarados, sin velas suficientes y
  fallo; parsers de los dos directorios Nasdaq Trader
  con su formato real, emisiones de prueba fuera y clase
  BRK.B a BRK-B; parser de premercado Yahoo con
  `hasPrePostMarketData` y sin él; complemento que apoya
  y contradice con voto de treinta y uno y del total de
  cincuenta sin repetir la puntuación general;
  cobertura declarada; conexión en Mercado y Señales,
  catálogo y versión). Pruebas heredadas que fijan
  versión actualizadas a versionCode 154 y
  `1.5.7-fase153`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic (escanear lotes en Mercado y Señales con su
red, descarga de los directorios Nasdaq Trader y su
cobertura real, candidatos con cada setup y su
evidencia, premercado real en horario de premercado de
bolsa o su SIN DATO declarado fuera de horario, filtros
editados, máquina del tiempo por candidato o su motivo,
acceso a la gráfica con mini ventanas y detección de la
actualización) y su captura manda. Sin ejecutor de
órdenes reales.

Corrección del cierre real leído del registro del
sistema (autorizado por Dujani el 2026-12-25 16:45,
«Sí, lee el registro y corrige el cierre»), incluida en
esta misma fase antes de publicar v1.5.7, sin quitar
funciones ni información:

- Lo que decía el registro: instalada
  `1.5.6-fase152`, versionCode 153, actualizada
  2026-12-25 16:42:06; `dumpsys activity exit-info`
  reason=4 (APP CRASH(EXCEPTION)) a las 16:42:08
  (pid 13134) y 16:45:55/16:45:57 (pid 13385), y
  `dumpsys dropbox --print data_app_crash` con el
  error exacto `java.lang.NullPointerException: null
  cannot be cast to non-null type kotlin.Any` en
  `CacheCalculo92Kt$calculoSegundoPlano92$1$1
  .invokeSuspend`, Foreground: Yes, hilo principal
  (Handler/Looper/ActivityThread.main), Process-Runtime
  657 ms en el primer cierre y 223231 ms en el
  segundo. No fue memoria agotada (rss 105–145 MB,
  reason de excepción, no de sistema matando el
  proceso), ni servicio en primer plano: fue error de
  código. Shizuku/rish dio timeout de conexión, así
  que la lectura se hizo con dumpsys directo desde
  Termux, sin adb emulator-5554, sin capturas y sin
  instalar nada.
- Causa real: un cálculo legítimo puede devolver null
  —la máquina del tiempo (`MaquinaTiempo149.kt`) sin
  plan guardado de la fase 152 y sin señal al arrancar
  sin cotización— y `calculoSegundoPlano92`
  (`analisis/CacheCalculo92.kt`) guardaba el resultado
  con `nuevo as Any`, que con null lanza exactamente
  ese NullPointerException en el hilo principal y
  cierra la app en primer plano, también desde Inicio.
- Corrección: `CacheCalculo92.guardarSiNoNulo92` no
  guarda un resultado null en caché y devuelve false
  sin lanzar nada; la pantalla sigue mostrando su
  estado sin dato declarado como ya hacía. Ninguna
  función ni información retirada: los resultados no
  nulos se guardan y reutilizan igual que antes.
- Prueba del camino que causaba el cierre:
  `Fase153Test.cierreCalculoNulo153` guarda un null
  (no se guarda, no lanza, la caché sigue sin dato) y
  un dato real (se guarda y se recupera tal cual).
- Pendiente su comprobación en el RedMagic: abrir la
  app actualizada a v1.5.7 sin plan guardado ni señal
  y confirmar que ya no se cierra; su captura manda.
