<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 149 — Máquina del tiempo entrada, objetivo y stop

Versión 1.5.3 Alfa, versionCode 150. Rama
`fase149-maquina-tiempo` desde fase 148 (`d533912`).

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

1. **Máquina del tiempo que agarra la entrada, el objetivo
   y el stop ya implementados para simular esos tres,
   complementada con la IA y con todos los algoritmos** —
   La máquina del tiempo no va a inventar otros números ni
   va a simular solamente el stop: va a agarrar exactamente
   la entrada, el objetivo y el stop que FĒNXĪ ya tiene
   implementados y que ya se muestran en las tarjetas, en
   las notificaciones y en el simulador, y con esos tres
   precios reales del plan va a reconstruir el resto de la
   sesión miles de veces usando las velas reales del propio
   activo a la misma hora en sus sesiones anteriores, para
   decir con porcentajes claros qué probabilidad hay de que
   primero toque el objetivo, qué probabilidad hay de que
   primero toque el stop y qué probabilidad hay de que no
   toque ninguno de los dos y quede abierta al cierre,
   además del historial real de esa misma regla sesión por
   sesión, cuántas veces disparó, cuántas tocaron objetivo,
   cuántas tocaron stop y cuántas quedaron abiertas, con el
   R promedio y un veredicto en palabras claras y honesto,
   mostrándose no solamente en el simulador, también en la
   tarjeta de Señales, en la gráfica, en la notificación y
   en el apartado de Análisis IA, sincronizado con la
   temporalidad elegida, y complementándose con la IA
   disponible en modo local, online, nube o automático
   según lo elegido y disponible en ese momento, los
   treinta y un algoritmos de mercado, los cincuenta
   algoritmos de noticias, los indicadores visibles con su
   voto interno, el aprendizaje y las noticias relevantes,
   para explicar si el resto del mercado acompaña o
   contradice ese plan, con evidencias, confianza, riesgos
   y faltantes, sin que la IA invente la probabilidad, sin
   contar dos veces la misma evidencia y declarando siempre
   que es una simulación construida con velas recientes,
   nunca una predicción ni una certeza de compra o venta.

Dónde quedó, sin resumir:

- `analisis/MaquinaTiempo149.kt`: núcleo y panel industrial
  de placas con relieve y colores existentes (Placa43,
  Boton43/Chip43, Verde43/Rojo43/Ambar41/Crema42/Suave43),
  títulos 15 y descripciones/números 12. Agarra el plan
  exacto de `senalIA39` (entrada, objetivo, stop y precio
  de referencia), lo traslada en proporción a cada sesión
  anterior a la misma hora (día real America/Mexico_City)
  y recorre vela por vela: primero tiene que tocarse la
  entrada para disparar, después manda el primer toque
  objetivo/stop, si una vela toca ambos cuenta el stop
  primero declarándolo, y si no toca ninguno queda abierta
  al cierre con su R real. Miles de repeticiones (3000)
  remuestreando las sesiones reales con semilla fija
  repetible en segundo plano (Dispatchers.Default vía
  `calculoSegundoPlano92`, caché por activo +
  temporalidad + plan). Objetivo + stop + abierta suman
  100 sobre los disparos y el porcentaje de no disparo se
  declara aparte. Historial real sesión por sesión,
  disparos, objetivo, stop, abiertas, sin disparo, R
  promedio histórico y simulado y veredicto honesto en
  palabras (casi un volado si está parejo). Si el
  histórico real es corto para agrupar por día usa las
  ventanas reales disponibles declarando cuántas entraron
  y cuántas repeticiones se hicieron de verdad. Sin velas
  reales suficientes: PRÓXIMAMENTE en rojo pulsable con el
  motivo, nunca porcentajes inventados. Complemento con
  IA y todos los algoritmos reusando el consenso por
  grupos de `Complemento128` (indicadores visibles con
  voto interno, 31 algoritmos de mercado, algoritmos
  internos y de noticias hasta 50, noticias relevantes,
  IA disponible en el modo elegido local/online/nube/
  automático, aprendizaje y miedo/codicia) sin contar dos
  veces la misma evidencia, explicando si el mercado
  acompaña o contradice el plan con evidencias, confianza,
  riesgos y faltantes; la IA no inventa la probabilidad.
- `datos/BaseDatosLocal.kt`: `Red.velasMaquina149`
  descarga el histórico real largo de la temporalidad
  elegida (rango largo de Yahoo ya probado en la fase 77
  sin truncar a las 240 velas de la gráfica, y si no trae
  suficiente la cadena normal de fuentes con límite
  amplio), con caché de 5 minutos por activo y
  temporalidad en el panel. Si la resolución real de las
  velas es más gruesa que la temporalidad elegida se
  declara la resolución real usada, nunca se inventan
  velas más finas.
- Mostrado en el simulador (`analisis/Simulador.kt`, panel
  completo bajo CAPITAL/ENTRADA/OBJETIVO/STOP), en la
  tarjeta de Señales de Inicio y en la pantalla de Señales
  (`pantallas/PantallasPrincipales.kt`), en la gráfica
  (`diseno/PrimitivasPantallasUi.kt`, versión compacta bajo
  la gráfica con las velas reales de esa temporalidad, se
  recalcula y se declara al cambiarla), en Análisis IA
  (`analisis/Algoritmos31.kt`, panel completo con el
  complemento conjunto ya calculado) y en la notificación
  (`alertas/Notificaciones111.kt`, `alertas/Alertas101.kt`,
  `alertas/MotoresVigilancia.kt`: línea con el último
  resultado ya calculado o su PRÓXIMAMENTE sin dato, sin
  bloquear el envío).
- Atribución MIT obligatoria desde esta fase:
  Jakeschincariol/day-trader-skill, MIT, copyright 2026
  Jake Schincariol, en las licencias de terceros dentro de
  la app (`ajustes/AcercaDe.kt`, Ajustes → Acerca de →
  Licencias) y en este documento. El código es propio; la
  idea de simular el plan entrada/objetivo/stop contra
  sesiones anteriores se inspira en ese proyecto.
- Prueba nueva `Fase149Test` con cálculo real (desenlaces
  objetivo/stop/abierta/no disparo, misma vela ambos =
  stop, bajista, porcentajes que suman 100, historial,
  R promedio, semilla repetible, sin dato honesto,
  veredicto volado, complemento sin duplicar y conexión
  en simulador, Señales, gráfica, Análisis IA,
  notificación y licencias). Pruebas heredadas que fijan
  versión actualizadas a versionCode 150 y
  `1.5.3-fase149`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic (porcentajes, historial y veredicto en Señales,
gráfica, simulador, Análisis IA y notificación con datos
reales de su teléfono, cambiando la temporalidad) y su
captura manda. Sin ejecutor de órdenes reales.
