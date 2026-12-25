<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 147 — Persistente una vez, vigilancia al instante, temporalidad arriba

Versión 1.5.1 Alfa, versionCode 148. Rama
`fase147-persistente` desde fase 146.

Nueve puntos autorizados por Dujani el 2026-12-25, todo
detallado sin resumir nada:

1. **Persistente una vez aviso** — Notificación persistente
   solamente aparezca una vez, al quitarla ya no vuelve,
   solo aviso.
   - El aviso de atraso (la tarjeta NOTIFICACIÓN
     PERSISTENTE de su captura) sale una sola vez en la
     vida de la instalación
     (`Alertas101.avisoPersistenteUnaVez147`); al quitarlo
     no vuelve a aparecer y solo queda registrado dentro
     de Alertas. El aviso mínimo del servicio en primer
     plano que Android exige sigue minimizado y silencioso
     en su canal de importancia mínima.
2. **Vigilancia 459 minutos corregir instante** — Por qué
   tardó 459 minutos, segundo plano activo siempre
   persistente, notificaciones vigilancia al instante sin
   detenerse.
   - Causa: el aviso contaba desde el último ciclo
     guardado, incluyendo las horas con la app cerrada o
     el teléfono dormido, como si la vigilancia hubiera
     estado corriendo y tardado. Ahora el reloj se
     reinicia al arrancar el servicio
     (`reiniciarReloj147`), el ciclo baja de 5 minutos a
     cada minuto, con wakelock parcial renovado cada
     ciclo para que Android no lo duerma entre revisiones,
     y al encender el teléfono la vigilancia vuelve sola
     si quedó encendida (`ArranqueVigilancia147`,
     BOOT_COMPLETED). Sin servidor sigue sin vigilar con
     el teléfono apagado; eso se declara, no se finge.
3. **Tamaño megas real aplicación** — Tamaño 123.8 MB sea
   real aplicación pesa más, mostrar peso verdadero.
   - Causa: 123,8 era el tamaño en MiB disfrazado de MB
     (129.847.717 bytes ÷ 1.048.576). Ahora MB real de
     descarga (÷ 1.000.000 = 129,8 MB) y en la ventana de
     actualización se muestra además el tamaño instalado
     real medido por Android (APK + librerías + datos +
     caché, `tamanoInstalado147`).
4. **Temporalidad arriba botones pequeños** — Temporalidad
   arriba abajo cálculo propio Alternative Me, botones
   pequeños ajustados tamaño 15S 30S, números no
   pequeñitos.
   - El selector vive justo abajo de ALTERNATIVE.ME /
     CÁLCULO PROPIO FĒNXĪ, antes del velocímetro, con
     botones ajustados al tamaño de su texto, alto 28 dp
     y letra 12 sp legible (`altoDp147` en Chip43).
5. **Verificar temporalidad aplique miedo codicia** —
   Probando 15S 30S no cambió miedo codicia, verificar
   realmente funcione.
   - Causa: el cálculo se repetía con la cadencia elegida
     pero volatilidad y volumen usaban siempre la
     variación de 1 h/24 h, así que el resultado casi no
     cambiaba. Ahora volatilidad y dirección del volumen
     miden la variación real de cada activo dentro de la
     temporalidad elegida con sus velas reales
     (`variacionVentana147`); sin velas que cubran la
     ventana ese activo no vota, sin inventar.
6. **Dominancia todo mercado sin BTC** — Dominancia BTC
   estudia todo mercado no solo Bitcoin, decir solo
   dominancia.
   - Ahora dice DOMINANCIA y mide la concentración de
     todo el mercado con todos los porcentajes reales de
     capitalización de CoinGecko global
     (`dominanciaTodo147`), no solo el de BTC.
7. **Aprendizaje IA sin dato corregir** — Todas noticias
   algoritmos aprendizaje IA disponible por qué sin dato,
   corregir fuentes.
   - Algoritmos, indicadores 121 y aprendizaje ya no
     miran solo BTC: votan todos los mercados con serie o
     velas reales (aprendizaje baja el mínimo de 30 a 15
     puntos). IA DISPONIBLE sin análisis reciente usa la
     IA local de la app sobre todo el mercado con datos
     reales en ese momento. Sin dato real sigue sin
     inventar.
8. **Quitar números derecha mover barras** — Quitar 49 55
   80 50 derecha, mover barras derecha, quitar sin dato
   texto barra sin color contorno así.
   - Fuera los números de la derecha y el texto SIN DATO;
     la barra ocupa todo el espacio hasta la derecha y
     sin dato queda sin color, solo su contorno.
9. **Notificación abajo zonas grises YouTube** — Abajo
   persistente zonas grises no completa largo ancho
   YouTube, por qué no corregido, corregir completo.
   - Causa: la imagen grande del sistema tiene un alto
     máximo; la tarjeta casi cuadrada 1440×1024 se
     encogía hasta ese alto y sobraba gris a los lados.
     YouTube llena el ancho porque su miniatura es 16:9.
     La tarjeta se entrega ahora en 1440×810 (16:9) y
     ocupa todo el ancho y todo el largo que el sistema
     da a la imagen. Queda solo la cabecera del sistema
     (icono, nombre y hora), que ninguna aplicación puede
     quitar; declarado sin fingir.

Dónde: `alertas/Alertas101.kt`,
`alertas/SegundoPlano98.kt`, `alertas/Notificaciones111.kt`,
`actualizacion/ActualizacionUi.kt`,
`radar/RadarSinContornoCore.kt`,
`pantallas/PantallasPrincipales.kt`,
`pantallas/MiedoPropio120.kt`,
`diseno/PrimitivasPantallasUi.kt`, `AndroidManifest.xml`.
Prueba nueva `Fase147Test`; heredadas 51/143/144/145/146
actualizadas.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic y su captura manda.
