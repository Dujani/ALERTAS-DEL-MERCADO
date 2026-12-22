// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase70Test {
    private fun senal(id: String = "s1", lado: Lado52 = Lado52.LONG,
                      mercado: Mercado52 = Mercado52.SPOT,
                      proveedor: String = "interna",
                      origen: Origen70 = Origen70.MANUAL,
                      vence: Long = System.currentTimeMillis() + 3600_000) =
        Senal70(id = id, proveedorId = proveedor, origen = origen,
            mercado = mercado, simbolo = "BTC", par = "BTC/USDT",
            lado = lado, entrada = 100.0,
            stopLoss = if (lado == Lado52.LONG) 95.0 else 105.0,
            takeProfit1 = if (lado == Lado52.LONG) 110.0 else 90.0,
            venceEn = vence)

    private fun tradingListo(): EstadoTrading52 = EstadoTrading52().apply {
        corriendo = true; pausado = false; killSwitch = false
        capitalVirtual = 10000.0; disponible = 10000.0
        riesgo = Riesgo52(capitalTotal = 10000.0,
            riesgoOperacionPct = 5.0, exposicionMaxPct = 90.0)
    }

    @Test fun estructuraApartadoIndependienteYOchoSubapartados() {
        assertEquals(9, Motor70.apartadosAutoTrading.size)
        assertEquals("ENVIAR Y COPIAR SEÑALES",
            Motor70.apartadosAutoTrading[3])
        assertEquals(8, Motor70.subapartados.size)
        assertEquals(8, ModoSenales70.entries.size)
    }

    @Test fun validacionCompletaLongShortYExchange() {
        assertTrue(Motor70.validar(senal()).isEmpty())
        val mala = senal().apply { stopLoss = 105.0 }
        assertTrue(Motor70.validar(mala).any { it.contains("Stop Loss") })
        val incompleta = senal().apply { takeProfit1 = 0.0 }
        assertTrue(Motor70.validar(incompleta).isNotEmpty())
        val bitsoFuturos = senal(mercado = Mercado52.FUTUROS)
            .apply { exchange = Exchange52.BITSO }
        assertTrue(Motor70.validar(bitsoFuturos)
            .any { it.contains("futuros") })
        val spotShort = senal(lado = Lado52.SHORT)
        assertTrue(Motor70.validar(spotShort).any { it.contains("Spot") })
        assertEquals(2.0, senal().relacionRB(), 0.001)
    }

    @Test fun duplicadaYVencidaNoSeCopian() {
        val e = EstadoSenales70()
        Motor70.recibir(e, senal("a"))
        val dup = Motor70.recibir(e, senal("b"))
        assertEquals(EstadoSenal70.DUPLICADA, dup.estado)
        val vencida = senal("c", vence = System.currentTimeMillis() - 1000)
        val r = Motor70.copiar(e, tradingListo(), vencida, 100.0, false)
        assertTrue(r.contains("vencida"))
        assertEquals(EstadoSenal70.VENCIDA, vencida.estado)
    }

    @Test fun normalizaTextoYJsonExternosSinEjecutar() {
        val prov = Proveedor70("p1", "Proveedor X", "TELEGRAM")
        val (s, errores) = Motor70.normalizarExterna(
            "BTC/USDT LONG entrada 100 stop 95 tp 110", prov)
        assertNotNull(s); assertTrue(errores.isEmpty())
        assertEquals(Origen70.EXTERNA, s!!.origen)
        val (j, ej) = Motor70.normalizarExterna(
            """{"simbolo":"ETH","lado":"SHORT","mercado":"FUTUROS",""" +
            """"entrada":100,"stop":105,"tp1":90,"tp2":85}""", prov)
        assertNotNull(j); assertTrue(ej.isEmpty())
        assertEquals(Lado52.SHORT, j!!.lado)
        val (malo, _) = Motor70.normalizarExterna("hola sin datos", prov)
        assertTrue(malo == null || Motor70.validar(malo).isNotEmpty())
    }

    @Test fun iaCentralSinSerieNoInventa() {
        assertNull(Motor70.desdeIaCentral("BTC", listOf(1.0, 2.0),
            100.0, Exchange52.BINANCE, Mercado52.SPOT))
        val serie = (1..30).map { 90.0 + it }
        val s = Motor70.desdeIaCentral("BTC", serie, serie.last(),
            Exchange52.BINANCE, Mercado52.SPOT)
        assertNotNull(s)
        assertEquals(Origen70.IA_INTERNA, s!!.origen)
        assertTrue(Motor70.validar(s).isEmpty())
        val ev = Motor70.evaluar(s, serie, serie.last())
        assertTrue(ev.limitaciones.any { it.contains("no es probabilidad") })
    }

    @Test fun copiarPaperPasaPorRiesgoEIdempotencia() {
        val e = EstadoSenales70()
        val trading = tradingListo()
        val s = Motor70.recibir(e, senal())
        val r = Motor70.copiar(e, trading, s, 100.0, false)
        assertTrue(r, r.contains("Paper"))
        assertEquals(EstadoSenal70.COPIADA, s.estado)
        assertEquals(1, trading.posiciones.size)
        assertTrue(trading.posiciones[0].paper)
        val r2 = Motor70.copiar(e, trading, s, 100.0, false)
        assertTrue(r2.contains("Ya copiada"))
        assertEquals(1, trading.posiciones.size)
        assertFalse(Motor52.EJECUCION_REAL_PERMITIDA)
    }

    @Test fun proveedorNoAutorizadoYBloqueoAutomatico() {
        val e = EstadoSenales70()
        e.proveedores.add(Proveedor70("p1", "X", "TELEGRAM",
            activo = true, copiaAutomaticaAutorizada = false))
        val s = Motor70.recibir(e, senal(proveedor = "p1",
            origen = Origen70.EXTERNA))
        val r = Motor70.copiar(e, tradingListo(), s, 100.0,
            automatica = true)
        assertTrue(r.contains("modo") || r.contains("autorizada"))
        e.config.modo = ModoSenales70.COPIAR_AUTO
        e.config.copiaAutomatica = true
        val r2 = Motor70.copiar(e, tradingListo(), s, 100.0,
            automatica = true)
        assertTrue(r2.contains("sin copia automática autorizada"))
        e.proveedor("p1")!!.activo = false
        val r3 = Motor70.copiar(e, tradingListo(), s, 100.0, false)
        assertTrue(r3.contains("no autorizado o desactivado"))
    }

    @Test fun riesgoExistenteRechazaYExplica() {
        val e = EstadoSenales70()
        val trading = tradingListo().apply { killSwitch = true }
        val s = Motor70.recibir(e, senal())
        val r = Motor70.copiar(e, trading, s, 100.0, false)
        assertTrue(r.contains("Kill Switch"))
        assertTrue(trading.posiciones.isEmpty())
    }

    @Test fun emergenciaNoCierraPosiciones() {
        val e = EstadoSenales70()
        val trading = tradingListo()
        val s = Motor70.recibir(e, senal())
        Motor70.copiar(e, trading, s, 100.0, false)
        assertEquals(1, trading.posiciones.size)
        val r = Motor70.emergencia(e, trading)
        assertTrue(r.contains("sin cerrar: 1"))
        assertEquals(1, trading.posiciones.size)
        assertTrue(e.config.recepcionPausada)
        val otra = Motor70.recibir(e, senal("z").apply { entrada = 101.0
            stopLoss = 96.0; takeProfit1 = 111.0 })
        assertTrue(Motor70.copiar(e, trading, otra, 101.0, false)
            .contains("Emergencia"))
    }

    @Test fun estadisticasSeparanYSinInventar() {
        val sin = Motor70.estadisticas(emptyList())
        assertNull(sin.neto); assertNull(sin.tasaAcierto)
        val a = senal("a").apply { estado = EstadoSenal70.COPIADA
            resultadoPaper = 50.0; comisionPaper = 1.0 }
        val b = senal("b").apply { estado = EstadoSenal70.COPIADA
            resultadoPaper = -20.0; comisionPaper = 1.0 }
        val st = Motor70.estadisticas(listOf(a, b))
        assertEquals(30.0, st.neto!!, 0.001)
        assertEquals(50.0, st.tasaAcierto!!, 0.001)
        assertEquals(2.0, st.comisiones, 0.001)
    }

    @Test fun distribucionTextoYJsonConAviso() {
        val s = senal()
        assertTrue(Motor70.textoDistribucion(s)
            .contains("no recomendación"))
        val j = Motor70.jsonDistribucion(s)
        assertEquals("BTC", j.getString("simbolo"))
        assertTrue(j.getString("aviso").contains("no recomendación"))
    }

    @Test fun persistenciaJsonIdaYVuelta() {
        val e = EstadoSenales70()
        Motor70.recibir(e, senal())
        e.destinos.add(Destino70("d1", "Mi webhook",
            TipoDestino70.WEBHOOK, "https://ejemplo.invalid/hook"))
        val texto = AlmacenSenales.aJson(e).toString()
        assertFalse(texto.contains("secreto", ignoreCase = true) &&
            texto.contains("token"))
        assertTrue(texto.contains("Mi webhook"))
    }

    @Test fun repetidosFueraDeSenalesSinEliminarFunciones() {
        assertFalse(EnviarCopiarSenalesCore.mostrarEnSubmenu70("005", "043"))
        assertFalse(EnviarCopiarSenalesCore.mostrarEnSubmenu70("005", "048"))
        assertTrue(EnviarCopiarSenalesCore.mostrarEnSubmenu70("005", "049"))
        assertEquals("Ajustes", ApartadosCore.apartadoDe("048")?.titulo)
        assertTrue(EnviarCopiarSenalesCore.mostrarEnSubmenu70("038", "048"))
        val numeros = ApartadosCore.apartados.flatMap { a ->
            a.funciones.map { it.numero } }
        assertEquals(57, numeros.size)
        assertTrue("043" in numeros && "048" in numeros)
        assertEquals("Ajustes", InventarioPantallasCore.porNumero("048").nav)
    }

    @Test fun cancelarDescargaMarcaYDesconecta() {
        val control = ControlDescarga58()
        assertFalse(control.cancelada)
        control.cancelar()
        assertTrue(control.cancelada)
    }
}
