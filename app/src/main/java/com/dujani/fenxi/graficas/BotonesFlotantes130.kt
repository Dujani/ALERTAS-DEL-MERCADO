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
        val tipo: Tipo, val indiceVela: Int, val fuente: String)

    data class Boton130(
        val indiceVela: Int, val tipo: Tipo,
        val evidencia: String)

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
                        "fuente ${it.fuente}") else null
            }).distinctBy { it.indiceVela to it.tipo }
        }
        val botones = mutableListOf<Boton130>()
        val fib = Indicadores121.fibonacci(velas.takeLast(36))
            .map { it.second }
        for (i in velas.indices) {
            val v = velas[i]
            val rango = v.maximo - v.minimo
            if (rango <= 0) continue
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
                    "fuente ${it.fuente}") else null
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
                    if (it.tipo == Tipo.COMPRA_MINORISTA ||
                        it.tipo == Tipo.VENTA_MINORISTA) 1
                    else 0 }.take(8) }
            .sortedBy { it.indiceVela }
    }

    /** Fase 136: colocacion organizada de una mini ventana. */
    data class Colocacion136(
        val boton: Boton130, val x: Float, val y: Float,
        val ancho: Float, val alto: Float, val tanda: Int,
        val anclaX: Float, val anclaY: Float)

    /**
     * Fase 136: organiza TODAS las mini ventanas sin
     * amontonarlas ni encimarlas. Cada una lleva su linea
     * hasta la vela a la que pertenece (anclaX/anclaY).
     * Si en una tanda no cabe sin solapar otra, pasa a la
     * siguiente tanda intermitente; las de la vela de la
     * derecha (siempre visibles) bloquean su hueco en
     * todas las tandas para que nada se les encime.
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
            b.indiceVela == indiceSiempre -> 0
            b.tipo in requierenFuenteExterna -> 1
            b.tipo == Tipo.ALGORITMOS_COMPRA ||
                b.tipo == Tipo.ALGORITMOS_VENTA ||
                b.tipo == Tipo.IA_COMPRA ||
                b.tipo == Tipo.IA_VENTA ||
                b.tipo == Tipo.APRENDIZAJE_COMPRA ||
                b.tipo == Tipo.APRENDIZAJE_VENTA -> 1
            b.tipo == Tipo.COMPRA_BALLENA ||
                b.tipo == Tipo.VENTA_BALLENA ||
                b.tipo == Tipo.COMPRA_INSTITUCIONAL ||
                b.tipo == Tipo.VENTA_INSTITUCIONAL -> 2
            b.tipo == Tipo.COMPRA_MINORISTA ||
                b.tipo == Tipo.VENTA_MINORISTA -> 4
            else -> 3
        }
        val ordenados = botones.sortedWith(
            compareBy<Boton130> { prioridad(it) }
                .thenByDescending { it.indiceVela })
        val colocadas = mutableListOf<Colocacion136>()
        val siempre = mutableListOf<Colocacion136>()
        fun solapa(x: Float, y: Float, ancho: Float,
                   otra: Colocacion136): Boolean {
            val margen = 6f
            return x < otra.x + otra.ancho + margen &&
                x + ancho + margen > otra.x &&
                y < otra.y + otra.alto + margen &&
                y + alto + margen > otra.y
        }
        for (boton in ordenados) {
            val ancho = anchoDe(boton).coerceAtMost(
                anchoGrafico - 8f)
            val cx = centroX(boton.indiceVela)
            val ay = anclaY(boton)
            val xBase = (cx - ancho / 2f).coerceIn(4f,
                maxOf(4f, anchoGrafico - ancho - 4f))
            // Fase 138: todas las verdes (compra) arriba,
            // en la mitad superior de la grafica, y todas
            // las rojas (venta) abajo, en la mitad
            // inferior, organizadas sin amontonar ni
            // encimar; la linea senala su vela.
            val mitad138 = (arriba + abajo) / 2f
            val zonaArriba138 = arriba + 4f
            val zonaAbajo138 = maxOf(zonaArriba138,
                abajo - alto - 4f)
            val yMin138 = if (boton.tipo.compra) zonaArriba138
                else maxOf(zonaArriba138, mitad138)
            val yMax138 = if (boton.tipo.compra)
                maxOf(yMin138, mitad138 - alto)
                else zonaAbajo138
            // Posicion preferida: compra arriba de la mecha,
            // venta abajo, dentro de su mitad; luego
            // carriles alejandose dentro de la misma
            // mitad, sin cruzar al lado contrario.
            val yPreferida = (if (boton.tipo.compra)
                ay - alto - 16f else ay + 16f)
                .coerceIn(yMin138, yMax138)
            val carriles = listOf(0, -1, 1, -2, 2, -3, 3,
                -4, 4, -5, 5, -6, 6, -7, 7, -8, 8,
                -9, 9, -10, 10, -11, 11, -12, 12)
            val desplazamientosX = listOf(0f, -ancho * .35f,
                ancho * .35f, -ancho * .7f, ancho * .7f)
            var puesta: Colocacion136? = null
            var tanda = 0
            while (puesta == null && tanda < 40) {
                for (carril in carriles) {
                    if (puesta != null) break
                    val y = (yPreferida +
                        carril * (alto + 6f))
                        .coerceIn(yMin138, yMax138)
                    for (dx in desplazamientosX) {
                        val x = (xBase + dx).coerceIn(4f,
                            maxOf(4f,
                                anchoGrafico - ancho - 4f))
                        val choca = colocadas.any {
                            (it.tanda == tanda ||
                                it in siempre) &&
                                solapa(x, y, ancho, it) }
                        if (!choca) {
                            puesta = Colocacion136(boton, x, y,
                                ancho, alto, tanda, cx, ay)
                            break
                        }
                    }
                }
                if (puesta == null) tanda++
            }
            val definitiva = puesta ?: Colocacion136(boton,
                xBase, yPreferida, ancho, alto, tanda, cx, ay)
            colocadas += definitiva
            if (boton.indiceVela == indiceSiempre)
                siempre += definitiva
        }
        return colocadas
    }
}
