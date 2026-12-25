// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import kotlin.math.abs

/**
 * Fase 130: mini botones flotantes de compra y venta sobre
 * la vela donde se detecto el movimiento. Cada deteccion
 * sale de datos reales: velas OHLCV de la temporalidad
 * elegida y libro de ordenes real donde la fuente lo da.
 * Lo que exige una fuente externa que la grafica no tiene
 * (flujo de fondos/ETF, derivados, noticia del momento,
 * ballena moviendo a exchange) solo se dibuja si esa fuente
 * entrega la senal por [SenalExterna130]; sin fuente se
 * declara sin dato, nunca se inventa el boton.
 */
object BotonesFlotantes130 {

    enum class Tipo(val etiqueta: String, val compra: Boolean) {
        COMPRA_MINORISTA("COMPRA MINORISTA", true),
        COMPRA_INSTITUCIONAL("COMPRA INSTITUCIONAL", true),
        COMPRA_BALLENA("COMPRA BALLENA", true),
        VENTA_MINORISTA("VENTA MINORISTA", false),
        VENTA_INSTITUCIONAL("VENTA INSTITUCIONAL", false),
        VENTA_BALLENA("VENTA BALLENA", false),
        FONDOS_ETF_COMPRA("FONDOS/ETF COMPRA", true),
        FONDOS_ETF_VENTA("FONDOS/ETF VENTA", false),
        DERIVADOS_COMPRA("DERIVADOS COMPRA", true),
        DERIVADOS_VENTA("DERIVADOS VENTA", false),
        ACUMULACION("ACUMULACION", true),
        DISTRIBUCION("DISTRIBUCION", false),
        LIQUIDEZ_BARRIDA_ARRIBA("LIQUIDEZ BARRIDA", false),
        LIQUIDEZ_BARRIDA_ABAJO("LIQUIDEZ BARRIDA", true),
        ORDEN_OCULTA_COMPRA("ORDEN OCULTA COMPRA", true),
        ORDEN_OCULTA_VENTA("ORDEN OCULTA VENTA", false),
        NOTICIA_COMPRA("COMPRA POR NOTICIA", true),
        NOTICIA_VENTA("VENTA POR NOTICIA", false),
        BALLENA_A_EXCHANGE("BALLENA A EXCHANGE", false),
        BALLENA_SALE_EXCHANGE("BALLENA SALE EXCHANGE", true),
        PANICO("PANICO MINORISTA", false),
        EUFORIA("EUFORIA MINORISTA", true),
        DEFIENDE_SOPORTE("DEFIENDE SOPORTE", true),
        DEFIENDE_RESISTENCIA("DEFIENDE RESISTENCIA", false),
        // Fase 136: cartera fria solo si la fuente real lo
        // declara; algoritmos, IA y aprendizaje sincronizados
        // con la vela activa, sin inventar direccion.
        BALLENA_A_CARTERA_FRIA("BALLENA A CARTERA FRIA", true),
        BALLENA_SALE_CARTERA_FRIA(
            "BALLENA SALE CARTERA FRIA", false),
        ALGORITMOS_COMPRA("ALGORITMOS COMPRA", true),
        ALGORITMOS_VENTA("ALGORITMOS VENTA", false),
        IA_COMPRA("IA COMPRA", true),
        IA_VENTA("IA VENTA", false),
        APRENDIZAJE_COMPRA("APRENDIZAJE COMPRA", true),
        APRENDIZAJE_VENTA("APRENDIZAJE VENTA", false)
    }

    /** Senal que solo puede dar una fuente externa real. */
    data class SenalExterna130(
        val tipo: Tipo, val indiceVela: Int, val fuente: String,
        // Fase 151: segunda linea visible en la mini
        // ventana (fuente, dato real y antiguedad).
        val segundaLinea151: String = "")

    data class Boton130(
        val indiceVela: Int, val tipo: Tipo,
        val evidencia: String,
        val segundaLinea151: String = "")

    /** Tipos que sin fuente externa quedan sin dato. */
    val requierenFuenteExterna = listOf(
        Tipo.FONDOS_ETF_COMPRA, Tipo.FONDOS_ETF_VENTA,
        Tipo.DERIVADOS_COMPRA, Tipo.DERIVADOS_VENTA,
        Tipo.NOTICIA_COMPRA, Tipo.NOTICIA_VENTA,
        Tipo.BALLENA_A_EXCHANGE, Tipo.BALLENA_SALE_EXCHANGE,
        Tipo.BALLENA_A_CARTERA_FRIA,
        Tipo.BALLENA_SALE_CARTERA_FRIA)

    private fun mediana(valores: List<Double>): Double {
        if (valores.isEmpty()) return 0.0
        val ordenados = valores.sorted()
        val mitad = ordenados.size / 2
        return if (ordenados.size % 2 == 1) ordenados[mitad]
        else (ordenados[mitad - 1] + ordenados[mitad]) / 2
    }

    fun detectar(
        velas: List<VelaOHLCV>,
        libro: List<Indicadores121.NivelLibro> = emptyList(),
        externas: List<SenalExterna130> = emptyList()
    ): List<Boton130> {
        if (velas.size < 12) {
            // Fase 136: tambien con pocas velas, compra o
            // venta en TODAS, pasadas y principal.
            val pocas = velas.mapIndexed { i, v ->
                val compraDir = if (v.cierre != v.apertura)
                    v.cierre > v.apertura
                else v.cierre >= (v.maximo + v.minimo) / 2
                Boton130(i, if (compraDir)
                    Tipo.COMPRA_MINORISTA
                    else Tipo.VENTA_MINORISTA,
                    "direccion vela, serie corta")
            }
            return (pocas + externas.mapNotNull {
                if (it.indiceVela in velas.indices &&
                    it.fuente.isNotBlank())
                    Boton130(it.indiceVela, it.tipo,
                        "fuente ${it.fuente}",
                        it.segundaLinea151) else null
            }).distinctBy { it.indiceVela to it.tipo }
        }
        val botones = mutableListOf<Boton130>()
        val fib = Indicadores121.fibonacci(velas.takeLast(36))
            .map { it.second }
        for (i in velas.indices) {
            val v = velas[i]
            val rango = v.maximo - v.minimo
            if (rango <= 0) {
                // Fase 139: ni la vela activa plana se
                // queda sin su aviso de compra o venta.
                botones += Boton130(i,
                    if (v.cierre >= v.apertura)
                        Tipo.COMPRA_MINORISTA
                    else Tipo.VENTA_MINORISTA,
                    "direccion vela activa")
                continue
            }
            val cuerpo = v.cierre - v.apertura
            val fuerzaCuerpo = abs(cuerpo) / rango
            val cierreEnRango = (v.cierre - v.minimo) / rango
            val volumenesPrevios = velas
                .subList(maxOf(0, i - 20), i)
                .mapNotNull { it.volumen }.filter { it > 0 }
            val vol = v.volumen?.takeIf { it > 0 }
            val baseVol = mediana(volumenesPrevios)
            val ratioVol = if (vol != null && baseVol > 0)
                vol / baseVol else null
            val rangosPrevios = velas
                .subList(maxOf(0, i - 14), i)
                .map { it.maximo - it.minimo }.filter { it > 0 }
            val ratioRango = mediana(rangosPrevios)
                .takeIf { it > 0 }?.let { rango / it }
            val compra = cuerpo > 0 && cierreEnRango >= .55
            val venta = cuerpo < 0 && cierreEnRango <= .45
            val ev = "vol x${"%.1f".format(ratioVol ?: 0.0)}"

            if (ratioVol != null && (compra || venta) &&
                fuerzaCuerpo >= .45) {
                val tipo = when {
                    ratioVol >= 4.0 && compra ->
                        Tipo.COMPRA_BALLENA
                    ratioVol >= 4.0 -> Tipo.VENTA_BALLENA
                    ratioVol >= 2.5 && compra ->
                        Tipo.COMPRA_INSTITUCIONAL
                    ratioVol >= 2.5 ->
                        Tipo.VENTA_INSTITUCIONAL
                    ratioVol >= 1.3 && compra ->
                        Tipo.COMPRA_MINORISTA
                    ratioVol >= 1.3 -> Tipo.VENTA_MINORISTA
                    else -> null
                }
                if (tipo != null) botones +=
                    Boton130(i, tipo, ev)
            }
            // Fase 134: todas las velas, tambien las
            // pasadas y la primera de la derecha aunque sea
            // bajista, muestran quien compra o vende. Si el
            // volumen no alcanza minorista (x1.3) o el cuerpo
            // es debil, la direccion real de la vela se
            // clasifica en el cajon menor (minorista) y la
            // evidencia declara el volumen real; sin volumen
            // se declara sin volumen, no se inventa tamano
            // institucional ni ballena.
            if (botones.none { it.indiceVela == i }) {
                val compraDir = if (cuerpo != 0.0) cuerpo > 0
                    else cierreEnRango >= .5
                botones += Boton130(i,
                    if (compraDir) Tipo.COMPRA_MINORISTA
                    else Tipo.VENTA_MINORISTA,
                    if (ratioVol != null) ev
                    else "direccion vela, sin volumen")
            }
            // Panico / euforia: volumen y rango extremos con
            // cierre pegado al extremo de la vela.
            if (ratioVol != null && ratioVol >= 2.5 &&
                (ratioRango ?: 0.0) >= 2.0) {
                if (venta && cierreEnRango <= .15)
                    botones += Boton130(i, Tipo.PANICO, ev)
                if (compra && cierreEnRango >= .85)
                    botones += Boton130(i, Tipo.EUFORIA, ev)
            }
            // Liquidez barrida: mecha que supera el maximo o
            // minimo de las 10 velas previas y cierra dentro.
            if (i >= 10) {
                val previas = velas.subList(i - 10, i)
                val maxPrevio = previas.maxOf { it.maximo }
                val minPrevio = previas.minOf { it.minimo }
                if (v.maximo > maxPrevio &&
                    v.cierre < maxPrevio &&
                    (v.maximo - maxOf(v.apertura, v.cierre)) /
                        rango >= .4)
                    botones += Boton130(i,
                        Tipo.LIQUIDEZ_BARRIDA_ARRIBA,
                        "barrio maximo previo")
                if (v.minimo < minPrevio &&
                    v.cierre > minPrevio &&
                    (minOf(v.apertura, v.cierre) - v.minimo) /
                        rango >= .4)
                    botones += Boton130(i,
                        Tipo.LIQUIDEZ_BARRIDA_ABAJO,
                        "barrio minimo previo")
            }
            // Institucional defendiendo nivel Fibonacci:
            // rechazo con mecha en el nivel y volumen alto.
            if (ratioVol != null && ratioVol >= 1.5 &&
                fib.isNotEmpty()) {
                val cerca = fib.minByOrNull {
                    abs(it - v.cierre) }
                val tolerancia = rango * 1.5
                if (cerca != null &&
                    abs(cerca - v.minimo) <= tolerancia &&
                    cierreEnRango >= .65)
                    botones += Boton130(i,
                        Tipo.DEFIENDE_SOPORTE, ev)
                else if (cerca != null &&
                    abs(cerca - v.maximo) <= tolerancia &&
                    cierreEnRango <= .35)
                    botones += Boton130(i,
                        Tipo.DEFIENDE_RESISTENCIA, ev)
            }
        }
        // Acumulacion / distribucion: 10 velas de rango
        // estrecho, volumen creciente y cierres cargados a
        // un lado (compra silenciosa o venta distribuyendo).
        // Fase 134: acumulacion/distribucion en cada vela
        // pasada, no solo en la ultima ventana.
        for (fin in 9 until velas.size) {
        val ultimas = velas.subList(fin - 9, fin + 1)
        val vols = ultimas.mapNotNull { it.volumen }
        if (ultimas.size == 10 && vols.size == 10) {
            val rangoTotal = ultimas.maxOf { it.maximo } -
                ultimas.minOf { it.minimo }
            val precioMedio = ultimas.map { it.cierre }.average()
            val estrecho = precioMedio > 0 &&
                rangoTotal / precioMedio <= .03
            val volumenCrece = vols.takeLast(5).average() >
                vols.take(5).average() * 1.3
            val cierresArriba = ultimas.count {
                it.cierre >= it.apertura }
            if (estrecho && volumenCrece) {
                val indice = fin
                if (cierresArriba >= 7) botones += Boton130(
                    indice, Tipo.ACUMULACION,
                    "volumen crece, precio estrecho")
                else if (cierresArriba <= 3) botones += Boton130(
                    indice, Tipo.DISTRIBUCION,
                    "volumen crece, precio estrecho")
            }
        }
        }
        // Orden grande oculta (iceberg): volumenes casi
        // iguales repetidos en precio parecido sin avance.
        // Fase 134: iceberg en cada vela pasada, no solo
        // en la ultima ventana.
        for (fin in 11 until velas.size) {
        val ventana = velas.subList(fin - 11, fin + 1)
        val conVol = ventana.withIndex()
            .filter { (it.value.volumen ?: 0.0) > 0 }
        if (conVol.size >= 6) {
            val base = mediana(conVol.map {
                it.value.volumen!! })
            val repetidos = conVol.filter {
                base > 0 && abs(it.value.volumen!! - base) /
                    base <= .05 }
            val precios = repetidos.map { it.value.cierre }
            if (repetidos.size >= 3 && precios.isNotEmpty()) {
                val dispersion = (precios.max() - precios.min()) /
                    precios.average()
                if (dispersion <= .01) {
                    val indice = fin - 11 +
                        repetidos.last().index
                    val tipo = if (repetidos.last().value.alcista)
                        Tipo.ORDEN_OCULTA_COMPRA
                    else Tipo.ORDEN_OCULTA_VENTA
                    botones += Boton130(indice, tipo,
                        "volumen repetido x${repetidos.size}")
                }
            }
        }
        }
        // Ballena en el libro real: un solo nivel concentra
        // gran parte del valor total cerca del precio.
        if (libro.isNotEmpty() && velas.isNotEmpty()) {
            val total = libro.sumOf { it.valorUsd }
            val mayor = libro.maxByOrNull { it.valorUsd }
            val precio = velas.last().cierre
            if (total > 0 && mayor != null &&
                mayor.valorUsd / total >= .25 &&
                abs(mayor.precio - precio) / precio <= .02) {
                val tipo = if (mayor.compra)
                    Tipo.COMPRA_BALLENA else Tipo.VENTA_BALLENA
                botones += Boton130(velas.lastIndex, tipo,
                    "nivel libro ${"%.0f".format(
                        mayor.valorUsd / total * 100)}%")
            }
        }
        botones += externas.mapNotNull {
            if (it.indiceVela in velas.indices && it.fuente
                    .isNotBlank())
                Boton130(it.indiceVela, it.tipo,
                    "fuente ${it.fuente}",
                    it.segundaLinea151) else null
        }
        // Sin duplicar el mismo boton en la misma vela.
        // Fase 136: hasta ocho por vela (compra/venta,
        // noticia, ballena, algoritmos, IA y aprendizaje
        // sincronizados); la organizacion por tandas sin
        // amontonar ni encimar la hace organizar136.
        return botones.distinctBy { it.indiceVela to it.tipo }
            .groupBy { it.indiceVela }
            .values.flatMap { grupo ->
                // Fase 134/136: ballena, institucional y
                // fuente externa/sincronizada mandan sobre
                // el cuadrito minorista de direccion.
                grupo.sortedBy {
                    // Fase 139: el aviso principal de
                    // compra o venta de la vela nunca se
                    // pierde entre senales sincronizadas.
                    when (it.tipo) {
                        Tipo.COMPRA_MINORISTA,
                        Tipo.VENTA_MINORISTA,
                        Tipo.COMPRA_INSTITUCIONAL,
                        Tipo.VENTA_INSTITUCIONAL,
                        Tipo.COMPRA_BALLENA,
                        Tipo.VENTA_BALLENA -> 0
                        else -> 1
                    } }.take(8) }
            .sortedBy { it.indiceVela }
    }

    /** Fase 136/139: colocacion organizada de una mini
     * ventana. tanda -1 es la vela activa, intermitente
     * sin regla de tercios; las demas tandas rotan
     * derecha, medio, izquierda y luego la siguiente
     * subtanda en el mismo orden. */
    data class Colocacion136(
        val boton: Boton130, val x: Float, val y: Float,
        val ancho: Float, val alto: Float, val tanda: Int,
        val anclaX: Float, val anclaY: Float,
        val tercio139: Int = 0, val activa139: Boolean = false)

    /**
     * Fase 139: organiza TODAS las mini ventanas sin
     * amontonarlas ni encimarlas, dispersas uniformemente
     * por todo el espacio disponible. Las verdes van
     * arriba y las rojas abajo. Las velas pasadas aparecen
     * por tercios intercalando primero el tercio derecho,
     * luego el de en medio y luego el izquierdo; si un
     * tercio trae mas ventanas de las que caben sin
     * encimar, las restantes pasan a la siguiente vuelta
     * de ese mismo tercio. La vela activa de la derecha
     * no lleva la regla de tercios: su aviso de compra o
     * venta queda intermitente en cada ciclo, detectado
     * automaticamente de la vela actual de la temporalidad
     * elegida. Cada ventana lleva su linea hasta la vela
     * a la que pertenece (anclaX/anclaY) y el dibujo pone
     * las lineas detras de las ventanas para que ninguna
     * linea roja cruce encima de una ventana verde ni al
     * reves.
     */
    fun organizar136(
        botones: List<Boton130>,
        centroX: (Int) -> Float,
        anclaY: (Boton130) -> Float,
        anchoDe: (Boton130) -> Float,
        alto: Float, anchoGrafico: Float,
        arriba: Float, abajo: Float,
        indiceSiempre: Int
    ): List<Colocacion136> {
        if (botones.isEmpty() || anchoGrafico <= 0 ||
            abajo - arriba < alto) return emptyList()
        fun prioridad(b: Boton130): Int = when {
            b.tipo in requierenFuenteExterna -> 0
            b.tipo == Tipo.ALGORITMOS_COMPRA ||
                b.tipo == Tipo.ALGORITMOS_VENTA ||
                b.tipo == Tipo.IA_COMPRA ||
                b.tipo == Tipo.IA_VENTA ||
                b.tipo == Tipo.APRENDIZAJE_COMPRA ||
                b.tipo == Tipo.APRENDIZAJE_VENTA -> 0
            b.tipo == Tipo.COMPRA_BALLENA ||
                b.tipo == Tipo.VENTA_BALLENA ||
                b.tipo == Tipo.COMPRA_INSTITUCIONAL ||
                b.tipo == Tipo.VENTA_INSTITUCIONAL -> 1
            b.tipo == Tipo.COMPRA_MINORISTA ||
                b.tipo == Tipo.VENTA_MINORISTA -> 3
            else -> 2
        }
        val mitad = (arriba + abajo) / 2f
        fun yMin(compra: Boolean) =
            if (compra) arriba + 4f else maxOf(arriba + 4f, mitad + 3f)
        fun yMax(compra: Boolean) =
            if (compra) maxOf(yMin(true), mitad - alto - 3f)
            else maxOf(yMin(false), abajo - alto - 4f)
        fun solapa(x: Float, y: Float, ancho: Float,
                   otra: Colocacion136): Boolean {
            val margen = 6f
            return x < otra.x + otra.ancho + margen &&
                x + ancho + margen > otra.x &&
                y < otra.y + otra.alto + margen &&
                y + alto + margen > otra.y
        }
        fun lineaCruza(x: Float, y: Float, ancho: Float,
                       cx: Float, ay: Float,
                       otra: Colocacion136): Boolean {
            val bordeX = cx.coerceIn(x + 8f, x + ancho - 8f)
            val bordeY = if (ay >= y + alto) y + alto else y
            // Muestreo del segmento: si pasa por dentro de
            // otra ventana visible, ese hueco se castiga.
            for (i in 1 until 28) {
                val t = i / 28f
                val px = bordeX + (cx - bordeX) * t
                val py = bordeY + (ay - bordeY) * t
                if (px > otra.x + 2f &&
                    px < otra.x + otra.ancho - 2f &&
                    py > otra.y + 2f &&
                    py < otra.y + otra.alto - 2f) return true
            }
            return false
        }
        val colocadas = mutableListOf<Colocacion136>()
        val activas = mutableListOf<Colocacion136>()

        // Vela activa: unica intermitente sin tercios,
        // pegada a la derecha, verdes arriba y rojas
        // abajo, repartidas en filas sin encimarse.
        val botonesActivos = botones
            .filter { it.indiceVela == indiceSiempre }
            .sortedWith(compareBy<Boton130> { prioridad(it) }
                .thenBy { it.tipo.ordinal })
        var filaVerde = 0
        var filaRoja = 0
        for (boton in botonesActivos) {
            val ancho = anchoDe(boton).coerceAtMost(
                anchoGrafico - 8f)
            val cx = centroX(boton.indiceVela)
            val ay = anclaY(boton)
            val compra = boton.tipo.compra
            val filas = maxOf(1, ((yMax(compra) - yMin(compra)) /
                (alto + 6f)).toInt() + 1)
            val fila = if (compra) filaVerde++ else filaRoja++
            val columna = fila / filas
            val filaEnColumna = fila % filas
            val x = (anchoGrafico - ancho - 4f -
                columna * (ancho + 8f)).coerceAtLeast(4f)
            val y = if (compra)
                yMin(true) + filaEnColumna * (alto + 6f)
            else yMax(false) - filaEnColumna * (alto + 6f)
            val puesta = Colocacion136(boton, x,
                y.coerceIn(yMin(compra), yMax(compra)),
                ancho, alto, -1, cx, ay,
                tercio139 = 0, activa139 = true)
            colocadas += puesta
            activas += puesta
        }

        fun ordenTercio(cx: Float): Int = when {
            cx >= anchoGrafico * 2f / 3f -> 0 // derecho
            cx >= anchoGrafico / 3f -> 1 // medio
            else -> 2 // izquierdo
        }
        val pasadas = botones
            .filter { it.indiceVela != indiceSiempre }
            .sortedWith(
                compareBy<Boton130> {
                    ordenTercio(centroX(it.indiceVela)) }
                    .thenBy { prioridad(it) }
                    .thenByDescending { it.indiceVela }
                    .thenBy { it.tipo.ordinal })
        for (boton in pasadas) {
            val cx = centroX(boton.indiceVela)
            val ay = anclaY(boton)
            val orden = ordenTercio(cx)
            val fisico = 2 - orden
            val tercioX0 = anchoGrafico * fisico / 3f
            val tercioX1 = anchoGrafico * (fisico + 1) / 3f
            val ancho = anchoDe(boton).coerceAtMost(
                maxOf(40f, tercioX1 - tercioX0 - 8f))
            val compra = boton.tipo.compra
            val minimoY = yMin(compra)
            val maximoY = yMax(compra)
            val filas = maxOf(1, ((maximoY - minimoY) /
                (alto + 6f)).toInt() + 1).coerceAtMost(9)
            val ys = if (filas == 1)
                listOf((minimoY + maximoY) / 2f)
            else (0 until filas).map { fila ->
                minimoY + (maximoY - minimoY) *
                    fila / (filas - 1) }
            val xIzquierda = tercioX0 + 4f
            val xDerecha = maxOf(xIzquierda,
                tercioX1 - ancho - 4f)
            val xs = (listOf(
                (cx - ancho / 2f).coerceIn(xIzquierda, xDerecha),
                xIzquierda, xDerecha,
                (tercioX0 + (tercioX1 - tercioX0) / 3f -
                    ancho / 2f).coerceIn(xIzquierda, xDerecha),
                (tercioX0 + (tercioX1 - tercioX0) * 2f / 3f -
                    ancho / 2f).coerceIn(xIzquierda, xDerecha),
                (tercioX0 + (tercioX1 - tercioX0) / 2f -
                    ancho / 2f).coerceIn(xIzquierda, xDerecha)
            )).distinct()
            var puesta: Colocacion136? = null
            var subtanda = 0
            while (puesta == null && subtanda < 60) {
                val tanda = subtanda * 3 + orden
                val visibles = colocadas.filter {
                    it.tanda == tanda || it.activa139 }
                var mejorX = 0f
                var mejorY = 0f
                var mejorPuntos = Double.MAX_VALUE
                for (y in ys) for (x in xs) {
                    if (visibles.any { solapa(x, y, ancho, it) })
                        continue
                    val cruces = visibles.count {
                        lineaCruza(x, y, ancho, cx, ay, it) }
                    val centroVentanaX = x + ancho / 2f
                    val centroVentanaY = y + alto / 2f
                    val distancia =
                        (centroVentanaX - cx) *
                            (centroVentanaX - cx) +
                        (centroVentanaY - ay) *
                            (centroVentanaY - ay)
                    // Reparto uniforme: castiga amontonar
                    // en la misma fila o columna del tercio.
                    val mismaFila = visibles.count {
                        abs(it.y - y) < alto * 1.4f }
                    val mismaColumna = visibles.count {
                        abs((it.x + it.ancho / 2f) -
                            centroVentanaX) < ancho * .7f }
                    val puntos = cruces * 1_000_000.0 +
                        mismaFila * 18_000.0 +
                        mismaColumna * 9_000.0 + distancia
                    if (puntos < mejorPuntos) {
                        mejorPuntos = puntos
                        mejorX = x; mejorY = y
                    }
                }
                if (mejorPuntos != Double.MAX_VALUE) {
                    puesta = Colocacion136(boton, mejorX,
                        mejorY, ancho, alto, tanda, cx, ay,
                        tercio139 = orden, activa139 = false)
                } else subtanda++
            }
            colocadas += puesta ?: Colocacion136(boton,
                xIzquierda, minimoY, ancho, alto,
                subtanda * 3 + orden, cx, ay,
                tercio139 = orden, activa139 = false)
        }
        return colocadas
    }
}
