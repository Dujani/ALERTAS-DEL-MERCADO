<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 152 — Plan de salida elegible y temporizador de entrada

Versión 1.5.6 Alfa, versionCode 153. Rama
`fase152-salida-entrada` desde fase 151 (`1bdcde9`).

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

3. **Plan de salida elegible y temporizador de entrada
   esperando, disparado o expirado en Señales y Alertas,
   complementado con la IA y con todos los algoritmos** —
   En la tarjeta de la señal el plan va a quedar guardado
   como un solo objeto completo que luego usan la máquina
   del tiempo, el tamaño, el riesgo y las alertas, con el
   stop elegible con nombre propio entre punto medio del
   rango de apertura, mínimo del rango, precio propio,
   porcentaje bajo la entrada o múltiplo del ATR de
   catorce velas, con el objetivo en uno o dos R exactos
   medidos desde la entrada real del plan, con los
   rechazos explicados en palabras cuando el stop quede
   del lado equivocado, el objetivo quede por debajo o el
   stop quede demasiado pegado para sobrevivir al
   diferencial entre compra y venta, y con la hora de
   cierre plano elegible, y el temporizador de entrada va
   a vigilar ese mismo setup vela a vela diciendo
   esperando y a qué distancia está el último cierre del
   nivel, disparado con la hora y el precio del primer
   cierre completo de vela que supere el rango de
   apertura de quince minutos o el nivel elegido, con
   comprobación opcional de volumen, o expirado, sin
   contar nunca una mecha que pinche el nivel sin cerrar
   encima, sincronizado con la temporalidad elegida y
   persistente, complementándose en ese mismo momento con
   la IA, los treinta y un algoritmos de mercado, los
   cincuenta algoritmos de noticias, los indicadores, el
   aprendizaje y las noticias relevantes para decir si el
   volumen acompaña, si hay una noticia que pueda mover
   el activo y si el consenso completo apoya, contradice
   o todavía no tiene datos suficientes, avisando con la
   notificación completa ya existente una por una y solo
   con avisos de importancia, sin convertir una mecha,
   una noticia o una opinión de la IA en una confirmación
   inventada.

Dónde quedó, sin resumir:

- `trading/PlanSalidaEntrada152.kt`: núcleo y panel
  industrial de placas con relieve y colores existentes
  (Placa43, Boton43/Chip43, Verde43/Rojo43/Ambar41/
  Crema42/Suave43), títulos 15 y descripciones/números
  12. El plan se guarda como un solo objeto completo por
  activo en el teléfono (persistente, reemplaza el
  anterior de ese activo sin duplicar planes
  contradictorios): activo, dirección, entrada real que
  es el nivel de disparo, fuente del nivel, máximo y
  mínimo del rango de quince minutos con su ventana
  declarada, stop elegible con nombre propio, objetivo
  en uno o dos R exactos, hora y zona de cierre plano,
  temporalidad, comprobación opcional de volumen con su
  ratio mínimo, ATR de catorce velas, diferencial real,
  fechas de creación y expiración, estado esperando,
  disparado o expirado con hora y precio reales del
  cierre que confirmó, último cierre completo y si
  Dujani eligió usarlo en todo.
- Stop elegible con nombre propio entre los cinco:
  PUNTO MEDIO DEL RANGO DE APERTURA, MÍNIMO DEL RANGO DE
  APERTURA, PRECIO PROPIO QUE TÚ ESCRIBES, PORCENTAJE
  BAJO LA ENTRADA y MÚLTIPLO DEL ATR DE CATORCE VELAS,
  cada uno con su descripción en pantalla y su campo
  editable cuando lo necesita (precio propio, porcentaje
  o múltiplo). En bajista el mínimo del rango y el
  porcentaje bajo la entrada se espejan declarados
  (máximo del rango y porcentaje sobre la entrada),
  porque un stop bajista va arriba; un precio propio del
  lado equivocado se rechaza en palabras. La entrada
  real es el nivel que Dujani escribe o, si lo deja
  vacío, el extremo del rango de quince minutos en la
  dirección del plan. El objetivo sale en uno o dos R
  exactos medidos desde esa entrada real: entrada más
  dirección por R por la distancia entrada-stop, con el
  riesgo 1R declarado en dólares.
- Rango de apertura de quince minutos honesto: solo se
  llama apertura donde la sesión tiene apertura real
  declarada (acciones e índices, bolsa de Estados Unidos
  09:30–09:45 America/New_York, sesión de hoy o la
  anterior si la de hoy aún no abre, declarándolo); en
  cripto 24/7 y en los demás mercados sin apertura
  diaria simple declarada en la aplicación se usa la
  ventana equivalente declarada 00:00–00:15 UTC sin
  fingir que es una apertura. El rango sale de velas
  reales de cinco minutos dentro de la ventana; sin
  velas reales dentro no hay rango y se declara SIN
  DATO/PRÓXIMAMENTE en rojo con el motivo. El ATR de
  catorce velas sale de velas reales completas de la
  temporalidad elegida (media simple del rango verdadero
  de las últimas catorce; la vela en curso no cuenta y
  sin quince velas completas no hay ATR inventado). El
  diferencial real entre compra y venta sale del libro
  real ya existente donde la fuente lo da; sin libro se
  declara SIN DATO y que no se pudo comprobar que el
  stop sobreviva al diferencial.
- Rechazos explicados en palabras antes de guardar, sin
  guardar un plan rechazado: stop del lado equivocado
  (por encima o igual que la entrada en alcista, por
  debajo o igual en bajista), objetivo por debajo o del
  lado equivocado, stop demasiado pegado para sobrevivir
  al diferencial real (distancia al stop menor o igual
  que el diferencial, con ambos números), aviso cuando
  la distancia es menos del doble del diferencial, sin
  rango y sin nivel, stop de rango sin rango, precio
  propio sin escribir, porcentaje sin valor, ATR sin
  velas completas y hora de cierre plano no válida.
  Chip rojo pulsable con el motivo, como todo lo que aún
  no tiene dato real suficiente.
- Hora de cierre plano elegible en HH:MM con su zona
  declarada (America/New_York en bolsas,
  America/Mexico_City en los demás), valores por defecto
  declarados en el panel junto a los demás (stop en el
  punto medio del rango, objetivo 1R, porcentaje 1,0 %,
  múltiplo ATR 1,0, cierre plano 15:55 en bolsas y 14:55
  en los demás, sin comprobación de volumen, ratio de
  volumen 1,0 y plan elegido para usarse en todo). El
  temporizador expira en ese cierre plano si antes no
  dispara; si la hora de hoy ya pasó, expira en la de
  mañana y se declara la fecha y hora exactas.
- Temporizador de entrada vela a vela sobre el mismo
  setup, sincronizado con la temporalidad elegida
  persistente de la fase 143 al guardar el plan (si
  luego cambia la temporalidad de la gráfica, el plan
  sigue vigilando en la suya y se declara, no se cambia
  solo): solo cuentan cierres completos de vela
  posteriores a guardar el plan y anteriores al cierre
  plano. Esperando dice el último cierre completo con su
  hora y a qué distancia en dólares y porcentaje está
  del nivel; disparado guarda y dice la hora y el precio
  reales del primer cierre completo que superó el rango
  de quince minutos o el nivel elegido; expirado dice el
  cierre plano al que llegó sin disparo. Una mecha que
  pincha el nivel sin cerrar encima nunca cuenta y se
  declara que pinchó sin cerrar. La vela en curso y un
  cierre anterior a guardar el plan nunca disparan.
- Comprobación opcional de volumen: si Dujani la
  enciende, el cierre que supera el nivel solo dispara
  si el volumen real de esa vela es al menos el ratio
  elegido por la media de volumen de hasta veinte velas
  completas previas con volumen real (mínimo cinco);
  si el volumen no acompaña o no hay volumen real
  suficiente, no se inventa la confirmación, sigue
  esperando y se explica con los números. Sin
  comprobación elegida el disparo es solo por cierre y
  aun así se dice si el volumen acompañó o no hay dato.
- Integración con lo existente sin duplicar planes
  contradictorios: si el plan elegible guardado difiere
  del plan ya implementado de `senalIA39` se declara en
  palabras con ambos planes, y cuando Dujani elige usar
  el guardado, la máquina del tiempo de la fase 149
  (`analisis/MaquinaTiempo149.kt`) simula ese objeto, el
  tamaño y el riesgo de la fase 150
  (`trading/AutoTradingUi.kt`, ticket en papel con sus
  cuatro límites y su PASA/BLOQUEA intactos) calculan
  con su entrada, objetivo y stop declarando la fuente,
  y las alertas vigilan ese mismo objeto. Sin plan
  elegido manda `senalIA39` como antes. Los campos que
  Dujani escribe a mano en Operaciones Paper siguen
  mandando sobre el plan guardado, declarándose.
- En Señales: panel completo en la pantalla de Señales
  bajo la máquina del tiempo y compacto en la tarjeta de
  la señal destacada, con editores, vista previa del
  plan con rechazos y advertencias, guardar y arrancar
  el temporizador, borrar el plan guardado y el estado
  esperando, disparado o expirado con su complemento.
  En Alertas: apartado de planes y temporizadores
  guardados con el mismo objeto y el mismo estado uno
  por activo. El temporizador es persistente en el
  teléfono y lo vigila también el segundo plano ya
  existente cada minuto (`alertas/SegundoPlano98.kt`,
  mismo ciclo, sin duplicar servicios), descargando
  velas reales de la temporalidad de cada plan esperando
  y guardando la transición.
- Complemento en ese mismo momento con la IA, los
  treinta y un algoritmos de mercado, los cincuenta
  algoritmos de noticias e internos, los indicadores
  visibles con su voto interno, el aprendizaje y las
  noticias relevantes, reusando el consenso por grupos
  de `Complemento128` sin contar dos veces la misma
  evidencia: dice si el consenso completo apoya,
  contradice o todavía no tiene datos suficientes o está
  parejo, si el volumen acompaña con sus números, y si
  hay una noticia relevante que pueda mover el activo
  con su titular, antigüedad, tono y estado desde los
  expedientes reales, con evidencias, riesgos y
  faltantes. En segundo plano el complemento usa
  indicadores, algoritmos y aprendizaje reales de las
  velas y declara que noticias e IA reciente no están
  cargadas ahí. Ni una mecha, ni una noticia, ni una
  opinión de la IA se convierte en confirmación
  inventada: el disparo sale solo del cierre completo de
  vela, y así se declara en pantalla y en el aviso.
- Avisos con la notificación completa ya existente una
  por una y solo con avisos de importancia: disparado y
  expirado avisan una vez cada uno con la tarjeta
  completa de `Notificaciones111` (entrada, objetivo y
  stop del plan guardado y la línea de la máquina del
  tiempo) mediante `Alertas101.notificarPlan152`;
  esperando no notifica. Nada instalado y sin ejecutor
  de órdenes reales: esto vigila y avisa, no compra ni
  vende nada.
- Atribución MIT: Jakeschincariol/day-trader-skill, MIT,
  copyright 2026 Jake Schincariol, en las licencias de
  terceros dentro de la app (`ajustes/AcercaDe.kt`,
  Ajustes → Acerca de → Licencias, ya desde la fase 149)
  y en este documento. El código es propio; la idea del
  plan de salida elegible y del temporizador de entrada
  por cierre completo de vela se inspira en ese proyecto.
- Prueba nueva `Fase152Test` con cálculo real (ventana
  equivalente cripto sin fingir apertura y apertura real
  de bolsa, ATR de catorce velas completas, los cinco
  stops elegibles con objetivo en uno y dos R exactos y
  espejo bajista, rechazos por lado equivocado, objetivo
  por debajo, stop demasiado pegado al diferencial, sin
  rango, sin ATR y sin diferencial declarado,
  temporizador esperando con distancia, mecha que no
  cuenta, disparo por primer cierre completo con hora y
  precio, vela en curso y cierre anterior que no
  disparan, comprobación de volumen que acompaña, que no
  acompaña y sin dato, expirado en el cierre plano,
  persistencia del objeto único y su paso a la máquina
  del tiempo, complemento que apoya, contradice y sin
  datos suficientes, y conexión en Señales, Alertas,
  segundo plano, máquina del tiempo y tamaño). Pruebas
  heredadas que fijan versión actualizadas a versionCode
  153 y `1.5.6-fase152`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic (guardar el plan en Señales con cada stop
elegible, rango de quince minutos con velas reales de su
red, ATR y diferencial reales o su SIN DATO declarado,
temporizador esperando con distancia, disparo solo por
cierre completo con su notificación, expirado en el
cierre plano, plan usado por máquina del tiempo, tamaño
y alertas, y detección de la actualización) y su captura
manda. Sin ejecutor de órdenes reales.
