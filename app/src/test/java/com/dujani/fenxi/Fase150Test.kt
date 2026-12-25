// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Complemento128
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.trading.EstadoTrading52
import com.dujani.fenxi.trading.Lado52
import com.dujani.fenxi.trading.Motor52
import com.dujani.fenxi.trading.TamanoTicket150
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase150Test {

    private fun datos(
        lado: Lado52 = Lado52.LONG,
        precio: Double? = 100.0,
        entrada: Double? = 100.0,
        stop: Double? = 98.0,
        objetivo: Double? = 104.0,
        fraccionable: Boolean = true
    ) = TamanoTicket150.Datos150(
        simbolo = "BTC", lado = lado,
        precioReal = precio, entrada = entrada,
        stop = stop, objetivo = objetivo,
        fraccionable = fraccionable,
        categoriaTexto = "CRIPTO",
        fuentePlan = "PRUEBA")

    private fun limites(
        presupuesto: Double = 10000.0,
        perdida: Double = 100.0,
        tope: Double = 2500.0,
        orden: Double = 2000.0,
        colchon: Double = 1000.0,
        efectivo: Double = 10000.0,
        minimo: Double = 25.0,
        apal: Int = 1
    ) = TamanoTicket150.Limites150(
        presupuesto, perdida, tope, orden, colchon,
        efectivo, minimo, apal)

    @Test fun perdidaMaximaDecide150() {
        // Distancia 2 por unidad, perdida maxima 100:
        // caben 50 unidades = 5000 USD, pero el tope
        // 2500 y la orden maxima 2000 recortan antes.
        // Con tope y orden amplios decide la perdida.
        val r = TamanoTicket150.calcular150(datos(),
            limites(tope = 9000.0, orden = 9000.0))
        assertTrue(r.pasa)
        assertEquals(50.0, r.cantidad, 0.001)
        assertEquals(5000.0, r.montoUsd, 0.01)
        assertEquals(
            TamanoTicket150.Limite150.PERDIDA_MAXIMA,
            r.limiteDecisivo)
        assertEquals(100.0, r.perdidaSiStopUsd, 0.01)
        assertEquals(200.0,
            r.gananciaSiObjetivoUsd!!, 0.01)
        assertEquals(2.0, r.relacionR!!, 0.001)
        assertTrue(r.lineasTicket.any {
            it.contains("PÉRDIDA MÁXIMA") &&
                it.contains("DECIDIÓ EL TAMAÑO") })
        assertTrue(r.lineasTicket.any {
            it.contains("SI EL PRECIO TOCA EL STOP") })
    }

    @Test fun cadaLimiteDecide150() {
        // Tope de posicion decide.
        var r = TamanoTicket150.calcular150(datos(),
            limites(tope = 1000.0))
        assertTrue(r.pasa)
        assertEquals(1000.0, r.montoUsd, 0.01)
        assertEquals(10.0, r.cantidad, 0.001)
        assertEquals(20.0, r.perdidaSiStopUsd, 0.01)
        assertEquals(
            TamanoTicket150.Limite150.TOPE_POSICION,
            r.limiteDecisivo)
        // Orden maxima decide.
        r = TamanoTicket150.calcular150(datos(),
            limites(orden = 800.0))
        assertEquals(800.0, r.montoUsd, 0.01)
        assertEquals(
            TamanoTicket150.Limite150.ORDEN_MAXIMA,
            r.limiteDecisivo)
        // Efectivo tras el colchon decide: 1600 de
        // efectivo menos 1000 de colchon = 600.
        r = TamanoTicket150.calcular150(datos(),
            limites(efectivo = 1600.0))
        assertEquals(600.0, r.montoUsd, 0.01)
        assertEquals(TamanoTicket150.Limite150
            .EFECTIVO_TRAS_COLCHON, r.limiteDecisivo)
        assertTrue(r.lineasTicket.any {
            it.contains("COLCHÓN") &&
                it.contains("DECIDIÓ EL TAMAÑO") })
        // Sin efectivo tras el colchon bloquea.
        r = TamanoTicket150.calcular150(datos(),
            limites(efectivo = 900.0))
        assertFalse(r.pasa)
        assertTrue(r.motivosBloqueo.any {
            it.contains("SIN EFECTIVO TRAS EL COLCHÓN") })
    }

    @Test fun stopDemasiadoLejosRechaza150() {
        // Entrada 100, stop 50: distancia 50, perdida
        // maxima 10 -> cabrian 0.2 unidades = 20 USD,
        // bajo el minimo util 25: se rechaza en claro
        // en vez de achicar a algo inutil.
        val r = TamanoTicket150.calcular150(
            datos(stop = 50.0),
            limites(perdida = 10.0))
        assertFalse(r.pasa)
        assertEquals("BLOQUEA", r.veredicto)
        assertTrue(r.motivosBloqueo.any {
            it.contains("STOP DEMASIADO LEJOS") &&
                it.contains("RECHAZA EN CLARO") })
        // El mismo plan con perdida maxima suficiente
        // si pasa: 100/50 = 2 unidades = 200 USD.
        val ok = TamanoTicket150.calcular150(
            datos(stop = 50.0), limites())
        assertTrue(ok.pasa)
        assertEquals(2.0, ok.cantidad, 0.001)
        assertEquals(100.0, ok.perdidaSiStopUsd, 0.01)
    }

    @Test fun sinDatoNuncaInventa150() {
        listOf(
            datos(precio = null), datos(entrada = null),
            datos(stop = null), datos(objetivo = null)
        ).forEach { d ->
            val r = TamanoTicket150.calcular150(d,
                limites())
            assertFalse(r.pasa)
            assertEquals(0.0, r.cantidad, 0.0)
            assertTrue(r.motivosBloqueo.any {
                it.contains("SIN DATO") &&
                    it.contains("PRÓXIMAMENTE") })
        }
        // Stop del lado equivocado bloquea.
        val mal = TamanoTicket150.calcular150(
            datos(stop = 101.0), limites())
        assertFalse(mal.pasa)
        assertTrue(mal.motivosBloqueo.any {
            it.contains("LADO EQUIVOCADO") })
        // Objetivo del lado equivocado bloquea.
        val mal2 = TamanoTicket150.calcular150(
            datos(objetivo = 99.0), limites())
        assertFalse(mal2.pasa)
    }

    @Test fun fraccionesYEnteras150() {
        // Fraccionable: cantidad exacta con decimales.
        val frac = TamanoTicket150.calcular150(
            datos(entrada = 300.0, precio = 300.0,
                stop = 297.0, objetivo = 306.0),
            limites(tope = 20000.0, orden = 20000.0,
                efectivo = 30000.0))
        assertTrue(frac.pasa)
        assertEquals(100.0 / 3.0, frac.cantidad, 0.001)
        // Enteras: redondea hacia abajo, nunca arriba.
        val entera = TamanoTicket150.calcular150(
            datos(entrada = 300.0, precio = 300.0,
                stop = 297.0, objetivo = 306.0,
                fraccionable = false),
            limites(tope = 20000.0, orden = 20000.0,
                efectivo = 30000.0))
        assertTrue(entera.pasa)
        assertEquals(33.0, entera.cantidad, 0.0)
        assertTrue(entera.perdidaSiStopUsd <= 100.0)
        assertTrue(entera.lineasTicket.any {
            it.contains("UNIDADES ENTERAS") })
        // Ni una unidad entera cabe: bloquea.
        val ninguna = TamanoTicket150.calcular150(
            datos(entrada = 300.0, precio = 300.0,
                stop = 290.0, objetivo = 320.0,
                fraccionable = false),
            limites(perdida = 5.0, minimo = 1.0))
        assertFalse(ninguna.pasa)
        assertTrue(ninguna.motivosBloqueo.any {
            it.contains("NI UNA UNIDAD ENTERA") })
        // Regla por categoria declarada.
        assertTrue(TamanoTicket150.fraccionable150(
            AssetDef("btc", "BTC", "Bitcoin",
                Categoria.CRIPTO, "Kraken", "XXBTZUSD")))
        assertFalse(TamanoTicket150.fraccionable150(
            AssetDef("aapl", "AAPL", "Apple",
                Categoria.ACCIONES, "Yahoo", "AAPL")))
    }

    @Test fun bajista150() {
        val r = TamanoTicket150.calcular150(
            datos(lado = Lado52.SHORT, stop = 102.0,
                objetivo = 96.0),
            limites(tope = 9000.0, orden = 9000.0))
        assertTrue(r.pasa)
        assertEquals(50.0, r.cantidad, 0.001)
        assertEquals(100.0, r.perdidaSiStopUsd, 0.01)
        assertEquals(200.0,
            r.gananciaSiObjetivoUsd!!, 0.01)
    }

    @Test fun limitesDesdeEstado150() {
        val e = EstadoTrading52()
        // Por defecto declarados: presupuesto 10000,
        // riesgo 1 % -> perdida maxima 100, tope 25 %,
        // orden maxima 20 %, colchon 10 %, minimo 25.
        val l = TamanoTicket150.limitesDesde150(e)
        assertEquals(10000.0, l.presupuestoUsd, 0.01)
        assertEquals(100.0, l.perdidaMaximaUsd, 0.01)
        assertEquals(2500.0, l.topePosicionUsd, 0.01)
        assertEquals(2000.0, l.ordenMaximaUsd, 0.01)
        assertEquals(1000.0, l.colchonCajaUsd, 0.01)
        assertEquals(25.0, l.montoMinimoUtilUsd, 0.01)
        assertEquals(9000.0,
            l.efectivoTrasColchonUsd, 0.01)
        // Editables: cambiar los campos cambia el
        // calculo sin duplicar ajustes.
        e.riesgo.topePosicionPct = 5.0
        val l2 = TamanoTicket150.limitesDesde150(e)
        assertEquals(500.0, l2.topePosicionUsd, 0.01)
    }

    @Test fun evaluarConRiesgoExistente150() {
        val e = EstadoTrading52()
        e.corriendo = true; e.pausado = false
        val r = TamanoTicket150.evaluar150(e, datos())
        assertTrue(r.pasa)
        assertEquals(2000.0, r.montoUsd, 0.01)
        assertEquals(
            TamanoTicket150.Limite150.ORDEN_MAXIMA,
            r.limiteDecisivo)
        // Kill Switch: el motivo de riesgo existente
        // bloquea aunque el tamano quepa.
        e.killSwitch = true
        val bloqueado = TamanoTicket150.evaluar150(e,
            datos())
        assertFalse(bloqueado.pasa)
        assertTrue(bloqueado.motivosBloqueo.any {
            it.contains("Kill Switch") })
        // Sin ejecutar real jamas.
        assertFalse(Motor52.EJECUCION_REAL_PERMITIDA)
    }

    @Test fun iaNoAlteraTamanoNiBloquea150() {
        // La explicacion con IA/algoritmos a favor o en
        // contra no cambia cantidad ni PASA/BLOQUEA.
        val d = datos(stop = 50.0)
        val r = TamanoTicket150.calcular150(d,
            limites(perdida = 10.0))
        assertFalse(r.pasa)
        val complementoFavor = Complemento128.calcular(
            indicadores = mapOf("VWAP" to 1.0),
            algoritmos = (0 until 50).map {
                com.dujani.fenxi.analisis.Algoritmos31
                    .Resultado("A$it", 100.0) },
            noticiasImpacto = 100.0,
            iaPuntuacion = 100.0, iaDetalle = "LOCAL",
            aprendizaje = listOf(100.0),
            miedoCodicia = 90)
        val explicacion = TamanoTicket150.explicar150(
            d, null, "OBJETIVO 90 % · STOP 5 %",
            complementoFavor, "AUTOMATICO", "LOCAL")
        assertTrue(explicacion.any {
            it.contains("NO CAMBIA EL TAMAÑO") &&
                it.contains("BLOQUEA SIGUE BLOQUEANDO") })
        assertTrue(explicacion.any {
            it.contains("PROBABILIDAD CALCULADA") &&
                it.contains("OBJETIVO 90 %") })
        // Recalcular tras explicar da lo mismo.
        val r2 = TamanoTicket150.calcular150(d,
            limites(perdida = 10.0))
        assertEquals(r.cantidad, r2.cantidad, 0.0)
        assertEquals(r.pasa, r2.pasa)
    }

    @Test fun siExpresoGuardado150() {
        val e = EstadoTrading52()
        e.corriendo = true; e.pausado = false
        val d = datos()
        val r = TamanoTicket150.evaluar150(e, d)
        assertTrue(r.pasa)
        val ticket = TamanoTicket150
            .guardarSiExpreso150(e, d, r, 123456789L)
        assertEquals(1, e.tickets150.size)
        assertTrue(ticket.siExpreso)
        assertEquals("BTC", ticket.simbolo)
        assertEquals(r.cantidad, ticket.cantidad, 0.0)
        assertEquals(100.0, ticket.entrada, 0.0)
        assertEquals(98.0, ticket.stop, 0.0)
        assertEquals(104.0, ticket.objetivo, 0.0)
        assertEquals(r.perdidaSiStopUsd,
            ticket.perdidaMaximaUsd, 0.0)
        assertTrue(ticket.resumen150().contains(
            "SÍ EXPRESO DADO"))
        assertTrue(e.auditoria.any {
            it.tipo.contains("SÍ EXPRESO") })
        // Persistencia en el registro paper existente.
        val json = com.dujani.fenxi.trading
            .AlmacenTrading.aJson(e).toString()
        assertTrue(json.contains("tickets150"))
        assertTrue(json.contains("siExpreso"))
        assertTrue(json.contains("topePosicionPct"))
    }

    @Test fun conectadoEnTicket150() {
        fun leer(ruta: String) =
            File("src/main/java/com/dujani/fenxi/" + ruta)
                .readText()
        val ui = leer("trading/AutoTradingUi.kt")
        assertTrue(ui.contains("PanelTicket150(state"))
        assertTrue(ui.contains("guardarSiExpreso150"))
        assertTrue(ui.contains("resultadoTicket150"))
        assertTrue(ui.contains("BLOQUEA: "))
        val nucleo = leer("trading/TamanoTicket150.kt")
        assertTrue(nucleo.contains(
            "Jakeschincariol/day-trader-skill"))
        assertTrue(nucleo.contains("PanelMaquinaTiempo149"))
        assertTrue(nucleo.contains("Complemento128"))
        assertTrue(nucleo.contains("senalIA39"))
        assertTrue(nucleo.contains("ultimoTexto149"))
        assertTrue(leer("ajustes/AcercaDe.kt")
            .contains("Jakeschincariol/day-trader-skill"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 153"))
        assertTrue(gradle.contains("1.5.6-fase152"))
    }
}
