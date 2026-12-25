<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 154 — Reglas de riesgo que faltan y alertas del plan completas

Versión 1.5.8 Alfa, versionCode 155. Rama
`fase154-riesgo-alertas` desde fase 153 (`9d25907`).

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

5. **Reglas de riesgo que faltan y alertas del plan
   completas en Auto Trading y Alertas, complementadas
   con la IA y con todos los algoritmos** — Al motor de
   riesgo que ya bloquea con el motivo escrito se le van
   a sumar las reglas concretas que faltan, el límite de
   operaciones por día contando las ya colocadas hoy en
   papel, la ventana horaria de entrada con las horas
   antes y después de las cuales no se entra, el
   calendario de mercado cerrado con feriados y cierres
   tempranos de la bolsa de Nueva York y de cada bolsa
   que la aplicación siga donde aplique, la lista de
   activos bloqueados por Dujani, la relación recompensa
   y riesgo mínima como bloqueo y la guarda de patrón
   day trader declarada solamente para acciones de
   Estados Unidos, y en Alertas se van a crear juntas
   desde la señal las tres alertas del plan de stop,
   objetivo y cierre plano a la hora elegida, además de
   la alerta por hora del día, la campana de apertura,
   el porcentaje desde el cierre anterior y la opción de
   que cada alerta suene una sola vez y no vuelva, cada
   tipo con su interruptor como los demás,
   complementándose cada alerta con la IA y con todos
   los algoritmos para mostrar qué cambió en el consenso
   completo cuando sonó, qué algoritmos cambiaron de
   voto, qué noticia apareció, qué indicador se movió y
   qué riesgo nuevo se detectó, pero manteniendo firmes
   las reglas de bloqueo con su motivo, porque la IA
   puede explicar el bloqueo y los algoritmos pueden
   aportar evidencia, pero ninguno puede convertir un
   BLOQUEA en un PASA ni hacer sonar una alerta como si
   hubiera ocurrido algo que los datos reales no
   confirman, y el cierre plano automático a la hora
   elegida será únicamente sobre posiciones en papel.

Dónde quedó, sin resumir:

- `trading/Riesgo154.kt`: núcleo y panel industrial de
  placas con relieve y colores existentes (Placa43,
  Boton43/Chip43, Verde43/Rojo43/Ambar41/Crema42/
  Suave43), títulos 15 y descripciones/números 12,
  dentro de Auto Trading justo debajo del ticket de la
  fase 150, con cada regla en PASA/BLOQUEA, su motivo
  escrito, interruptores de ventana, calendario y
  guarda day trader, campos editables con defectos
  declarados y el complemento con la IA y todos los
  algoritmos (consenso por grupos de `Complemento128`
  en segundo plano, señal IA39 y máquina del tiempo)
  explicando el bloqueo sin poder convertirlo en PASA.
- Las reglas se suman de verdad a
  `Motor52.motivosRiesgo` en `trading/AutoTradingCore.kt`
  (con objetivo, símbolo, categoría y hora), así que
  bloquean igual en el ticket de la fase 150
  (`TamanoTicket150.evaluar150` pasa símbolo, categoría
  y objetivo del plan), en `ejecutarPaper` y en copiar
  señales: límite de operaciones por día contando las
  ya colocadas hoy en papel (ejecutadas, parciales y
  pendientes del día CDMX; rechazadas y canceladas no
  cuentan; defecto 5, 0 apaga), ventana horaria de
  entrada editable (defecto 09:35–15:30, apagada por
  defecto hasta que Dujani la encienda porque cripto
  opera 24/7 y no se le impone un horario sin su orden;
  zona America/New_York en bolsa y America/Mexico_City
  en el resto; mal escrita bloquea con motivo),
  calendario de mercado cerrado NYSE, lista de activos
  bloqueados por Dujani editable por comas (defecto
  vacía), relación recompensa/riesgo mínima como
  bloqueo (defecto 1,0 a 1, 0 apaga; sin entrada, stop
  u objetivo real bloquea por SIN DATO, no se inventa
  la relación) y guarda de patrón day trader solamente
  para acciones de Estados Unidos (cuenta operaciones
  del mismo día en papel de los últimos 5 días hábiles
  de bolsa desde los cierres paper registrados al
  cerrar posición, persistidos en `AlmacenTrading`;
  bloquea desde la cuarta, encendida por defecto y
  apagable quedando declarado).
- Calendario NYSE honesto: feriados y cierres tempranos
  13:00 America/New_York de 2026 y 2027 del calendario
  oficial de NYSE Group
  (nyse.com/markets/hours-calendars, anuncio NYSE Group
  2026–2028 verificado el 2026-12-25), declarado en
  código y en pantalla; sesión regular 09:30–16:00,
  fin de semana cerrado y feriado con su nombre. Fuera
  de 2026–2027 los feriados quedan PRÓXIMAMENTE sin
  verificar y solo se aplican fin de semana y horario
  regular, declarándolo. De cada bolsa que la
  aplicación siga donde aplique: solo acciones de
  Estados Unidos tienen calendario verificado propio;
  índices, futuros y demás bolsas tienen horarios
  distintos, así que ahí el calendario no bloquea y se
  declara SIN CALENDARIO VERIFICADO PROPIO, sin inventar
  otro.
- `alertas/AlertasPlan154.kt`: núcleo y panel en
  Alertas (después de planes y temporizadores de la
  fase 152), persistencia en el teléfono, una alerta
  por activo y tipo sin duplicadas contradictorias.
  Desde la señal se crean juntas las tres alertas del
  plan —stop, objetivo y cierre plano a la hora
  elegida— usando el plan de salida elegible guardado
  de la fase 152 si Dujani lo eligió y si no la señal
  IA39, declarando la fuente; sin plan ni señal con
  dato real, PRÓXIMAMENTE en rojo y no se crea nada
  inventado. Además alerta por hora del día (CDMX),
  campana de apertura y porcentaje desde el cierre
  anterior, con la opción de que cada alerta suene una
  sola vez y no vuelva (persistente: al sonar se
  desactiva y queda guardado aunque se cierre la
  aplicación; las que pueden repetir llevan
  enfriamiento de 60 minutos en precio/porcentaje y
  una vez al día en hora/campana/cierre plano).
- Cada tipo con su interruptor como los demás: los seis
  tipos nuevos entran en el catálogo de
  `alertas/Alertas101.kt` (plan-stop, plan-objetivo,
  plan-cierre-plano, hora-del-dia, campana-apertura y
  porcentaje-cierre-anterior) y se muestran también con
  su interruptor en el panel nuevo; cada alerta creada
  lleva además su propio interruptor y su botón
  ELIMINAR.
- Campana de apertura solo en bolsas con apertura real
  (acciones e índices, 09:30–09:45 America/New_York en
  día hábil sin feriado NYSE); en cripto 24/7 y demás
  mercados PRÓXIMAMENTE en rojo con el motivo, sin
  fingir una campana. Porcentaje desde el cierre
  anterior real de velas diarias de la fuente
  (`Red.velasTemporalidad` 1D, última vela diaria
  anterior a hoy en su zona), no de la serie horaria;
  sin cierre anterior real no suena.
- Ciclo real en el segundo plano ya existente cada
  minuto (`alertas/SegundoPlano98.kt`, también sin
  cotizaciones para hora y campana, sin disparar
  stop/objetivo/cierre con datos viejos), con la
  aplicación abierta (`MainActivity.kt`) y en el worker
  (`alertas/MotoresVigilancia.kt`), sin duplicar
  servicios ni sonido por enfriamiento y una sola vez.
  El cierre plano automático a la hora elegida
  (ventana de 2 horas desde esa hora) es únicamente
  sobre posiciones en papel de ese símbolo y con precio
  real; sin precio real no cierra nada y queda
  declarado, y sin posiciones paper lo dice.
- Complemento al sonar con la IA y todos los
  algoritmos: al crear se guarda una foto en primer
  plano (consenso completo de `Complemento128`, votos
  de los algoritmos, indicadores, noticia más reciente
  de los expedientes, riesgos de las reglas nuevas e IA
  reciente) y al sonar se compara contra esa foto o la
  del sonido anterior mostrando qué cambió en el
  consenso completo, qué algoritmos cambiaron de voto
  (alcista/neutral/bajista), qué noticia apareció, qué
  indicador se movió más y qué riesgo nuevo se detectó;
  sin foto anterior se declara. En segundo plano el
  complemento usa indicadores, algoritmos y aprendizaje
  reales de las velas y declara que noticias e IA
  reciente no están cargados ahí. La notificación sale
  una por una con la tarjeta completa ya existente
  (`Alertas101.notificarAlerta154`) y el texto completo
  queda guardado en la alerta dentro de Alertas.
- Firmeza de las reglas: la IA puede explicar el
  bloqueo y los algoritmos aportar evidencia, pero
  ninguno convierte un BLOQUEA en un PASA ni hace sonar
  una alerta como si hubiera ocurrido algo que los
  datos reales no confirman; sin precio real, sin
  cierre anterior real o sin apertura real no suena.
  Sin ejecutor de órdenes reales.
- Atribución MIT: Jakeschincariol/day-trader-skill, MIT,
  copyright 2026 Jake Schincariol, en las licencias de
  terceros dentro de la app (`ajustes/AcercaDe.kt`,
  Ajustes → Acerca de → Licencias, ya desde la fase 149)
  y en este documento. El código es propio; la idea de
  las reglas de riesgo concretas y las alertas del plan
  se inspira en ese proyecto.
- Prueba nueva `Fase154Test` con cálculo real (límite
  por día contando colocadas y rechazadas fuera y
  apagado en 0; ventana apagada por defecto, fuera,
  dentro y mal escrita; calendario NYSE Navidad,
  víspera con cierre temprano, día hábil, fin de
  semana, 2027 y cripto sin calendario inventado;
  bloqueados y recompensa/riesgo 0,5 bloquea, 2 pasa,
  sin objetivo SIN DATO y apagada en 0; guarda day
  trader con 3 en 5 días hábiles, solo acciones,
  apagable y cierre de otro día fuera; motor integrado
  rechazando papel; stop/objetivo con precio real, sin
  precio no suena, una sola vez no vuelve y
  enfriamiento; cierre plano a su hora, sin precio no
  cierra, ya sonó hoy no repite, hora del día CDMX,
  campana en día hábil, feriado no y cripto
  PRÓXIMAMENTE; porcentaje desde cierre anterior de
  velas diarias encima y debajo y sin cierre no suena;
  complemento con consenso, votos, indicador, noticia
  y riesgo nuevo, sin foto declarado y catálogo con
  interruptores; cableado y versión). Pruebas heredadas
  que fijan versión actualizadas a versionCode 155 y
  `1.5.8-fase154`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic (reglas editadas y BLOQUEA/PASA en Auto
Trading con su red, calendario en horario de bolsa y en
feriado, crear las tres alertas juntas desde la señal,
hora del día, campana en apertura real, porcentaje
desde el cierre anterior, suena una sola vez cerrando y
abriendo la aplicación, cierre plano solo papel con
posición abierta, complemento al sonar en segundo plano
y con la aplicación abierta, y detección de la
actualización) y su captura manda. Sin ejecutor de
órdenes reales.
