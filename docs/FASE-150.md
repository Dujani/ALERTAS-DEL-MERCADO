<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 150 — Tamaño exacto de la posición y ticket en palabras claras

Versión 1.5.4 Alfa, versionCode 151. Rama
`fase150-tamano-ticket` desde fase 149 (`4ff6310`).

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

2. **Tamaño exacto de la posición y ticket en palabras
   claras dentro de Auto Trading en papel, complementado
   con la IA y con todos los algoritmos** — Dentro del
   ticket de Auto Trading que ya existe, antes de
   confirmar cualquier operación en papel, se va a
   calcular la cantidad exacta que cabe según el
   presupuesto, la pérdida máxima por operación en
   dólares, la entrada y el stop del plan, respetando al
   mismo tiempo los cuatro límites de pérdida máxima,
   tope de posición, orden máxima y efectivo disponible
   después de dejar el colchón en caja, diciendo en
   palabras claras qué límite fue el que decidió el
   tamaño, rechazando en claro el plan si el stop está
   demasiado lejos para la pérdida máxima permitida en
   vez de achicar la orden a algo inútil, y mostrando el
   ticket completo en palabras con la pérdida máxima en
   dólares si el precio toca el stop, guardando el sí
   expreso por cada orden, complementándose con la señal,
   la máquina del tiempo, la IA y todos los algoritmos
   para mostrar por qué ese plan tiene esa entrada, ese
   objetivo y ese stop, cuál es su probabilidad calculada
   y qué tan acompañado está por el mercado, las
   noticias, los indicadores y el aprendizaje, pero sin
   que la IA ni ningún algoritmo pueda saltarse un límite
   ni convertir un BLOQUEA en un PASA, todo únicamente en
   papel, sin enviar ninguna orden real a ningún exchange
   ni a Alpaca, porque el trading real sigue bloqueado
   hasta que existan backend desplegado, claves sin
   permiso de retiro, autorización expresa por exchange y
   modalidad y pruebas críticas.

Dónde quedó, sin resumir:

- `trading/TamanoTicket150.kt`: núcleo y panel industrial
  de placas con relieve y colores existentes (Placa43,
  Boton43/Chip43, Verde43/Rojo43/Ambar41/Crema42/Suave43),
  títulos 15 y descripciones/números 12. La cantidad
  exacta que cabe por pérdida máxima es la pérdida
  máxima en dólares entre la distancia de la entrada al
  stop, y el monto de esa cantidad compite contra el
  tope de posición, la orden máxima y el efectivo
  disponible después de dejar el colchón en caja; el
  menor de los cuatro decide el tamaño y el ticket dice
  en palabras claras qué límite fue el que decidió, con
  el monto que cabría por cada límite y los empates
  declarados. Si el stop está demasiado lejos para la
  pérdida máxima permitida y el monto que cabría queda
  por debajo del monto mínimo útil declarado, el plan se
  rechaza en claro con los números en vez de achicar la
  orden a algo inútil, diciendo qué puede cambiar Dujani
  (acercar el stop, subir su pérdida máxima o bajar su
  monto mínimo útil). El ticket completo en palabras
  muestra precio real, entrada, objetivo y stop con su
  fuente, distancia al stop en dólares y porcentaje,
  presupuesto, los cuatro límites, cantidad exacta en
  unidades del activo (fracciones donde el activo las
  admite en papel —criptomonedas y divisas— y unidades
  enteras redondeadas hacia abajo donde no —acciones,
  índices, metales y energía—, declarándolo), monto,
  pérdida máxima en dólares si el precio toca el stop
  más la comisión paper estimada de entrada y salida,
  ganancia si toca el objetivo con su relación
  objetivo/riesgo, y PASA o BLOQUEA con cada motivo. Si
  falta entrada, stop, objetivo o precio real:
  SIN DATO/PRÓXIMAMENTE en rojo pulsable con el motivo y
  BLOQUEA, nunca un tamaño inventado; stop u objetivo
  del lado equivocado también bloquean en claro.
- Presupuesto y pérdida máxima reusan lo ya existente sin
  duplicar ajustes contradictorios: el presupuesto es el
  capital total/virtual ya editable y la pérdida máxima
  en dólares es el riesgo por operación en porcentaje ya
  existente sobre ese presupuesto. Campos nuevos
  editables por Dujani dentro de la app con valores por
  defecto declarados en el propio panel: tope de
  posición 25 % del presupuesto, orden máxima 20 % del
  presupuesto, colchón en caja 10 % del presupuesto y
  monto mínimo útil 25 USD, editables en dólares en el
  ticket (pérdida máxima, tope, orden máxima, colchón y
  mínimo útil) y guardados en el registro paper
  existente (`trading/AlmacenTrading.kt`); guardados
  anteriores sin esos campos quedan con los valores por
  defecto declarados. Con apalancamiento efectivo mayor
  que 1 el efectivo tras el colchón limita el margen y
  el ticket lo declara.
- `trading/AutoTradingUi.kt`: el panel del ticket vive
  dentro de Operaciones Paper, antes de los botones de
  comprar/vender, con selector de lado del ticket; la
  entrada, el objetivo y el stop salen de los campos que
  Dujani escribió o, si están vacíos y el lado coincide
  con la señal, del plan ya implementado de `senalIA39`
  (el mismo de tarjetas, notificaciones y simulador),
  declarándose la fuente en el ticket. Antes de
  confirmar cualquier operación en papel, `ordenar()`
  calcula el tamaño exacto con los cuatro límites más
  los motivos de riesgo ya existentes
  (`Motor52.motivosRiesgo`); un BLOQUEA no abre
  confirmación y se dice en claro, y un PASA abre la
  ventana industrial de confirmación con el ticket
  completo en palabras desplazable sin recortar líneas
  y la probabilidad ya calculada de la máquina del
  tiempo. Al confirmar, el sí expreso queda guardado con
  el ticket (fecha, activo, cantidad, entrada, stop,
  objetivo, pérdida máxima, monto, límite decisivo y
  PASA) en el registro paper existente y en el registro
  de actividad, y la orden paper se ejecuta por el monto
  exacto calculado; el campo de monto manual queda solo
  como referencia declarada y ya no decide el tamaño.
  Reiniciar Paper también limpia los tickets guardados.
- Complemento con la señal, la máquina del tiempo, la IA
  y todos los algoritmos: el panel explica por qué el
  plan tiene esa entrada, ese objetivo y ese stop desde
  `senalIA39` (dirección, confianza informativa, fuerza
  y variación 24 h reales), muestra la probabilidad ya
  calculada por la máquina del tiempo de la fase 149
  reusando sus probabilidades sin recalcular otra cosa
  (línea ya calculada y panel completo
  `PanelMaquinaTiempo149` dentro del ticket) y qué tan
  acompañado está el plan por el mercado, las noticias,
  los indicadores y el aprendizaje reusando el consenso
  por grupos de `Complemento128` (indicadores visibles
  con voto interno, 31 algoritmos de mercado, algoritmos
  internos y de noticias hasta 50, noticias relevantes,
  IA disponible en el modo elegido
  local/online/nube/automático, aprendizaje y
  miedo/codicia) sin contar dos veces la misma
  evidencia, con evidencias, riesgos y faltantes. La IA
  y ningún algoritmo pueden saltarse un límite ni
  convertir un BLOQUEA en un PASA: el tamaño y el
  PASA/BLOQUEA salen solo de los cuatro límites y de los
  motivos de riesgo, y el ticket y la explicación lo
  declaran en palabras.
- Todo únicamente en papel: no se envía ninguna orden
  real a ningún exchange ni a Alpaca
  (`Motor52.EJECUCION_REAL_PERMITIDA` sigue en falso),
  porque el trading real sigue bloqueado hasta que
  existan backend desplegado, claves sin permiso de
  retiro, autorización expresa por exchange y modalidad
  y pruebas críticas.
- Atribución MIT: Jakeschincariol/day-trader-skill, MIT,
  copyright 2026 Jake Schincariol, en las licencias de
  terceros dentro de la app (`ajustes/AcercaDe.kt`,
  Ajustes → Acerca de → Licencias, ya desde la fase 149)
  y en este documento. El código es propio; la idea de
  calcular el tamaño exacto desde el presupuesto, la
  pérdida máxima y la distancia al stop, con ticket en
  palabras claras, se inspira en ese proyecto.
- Prueba nueva `Fase150Test` con cálculo real (cada uno
  de los cuatro límites decidiendo el tamaño, stop
  demasiado lejos rechazado en claro, sin dato honesto
  sin inventar, fracciones y unidades enteras, bajista,
  límites desde el estado con valores por defecto
  declarados y editables, motivos de riesgo existentes
  bloqueando, IA/algoritmos sin alterar tamaño ni
  BLOQUEA, sí expreso guardado y persistido, y conexión
  en el ticket de Auto Trading). Pruebas heredadas que
  fijan versión actualizadas a versionCode 151 y
  `1.5.4-fase150`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic (ticket con datos reales, los cuatro límites
editables, BLOQUEA por stop demasiado lejos, sí expreso
guardado al confirmar en papel y explicación con señal,
máquina del tiempo, IA y algoritmos) y su captura manda.
Sin ejecutor de órdenes reales.
