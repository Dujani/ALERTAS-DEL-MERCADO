// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.AlertaPlan154
import com.dujani.fenxi.alertas.Alertas101
import com.dujani.fenxi.alertas.AlertasPlan154
import com.dujani.fenxi.alertas.Foto154
import com.dujani.fenxi.alertas.TipoAlerta154
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.trading.CierrePaper154
import com.dujani.fenxi.trading.EstadoOrden52
import com.dujani.fenxi.trading.EstadoTrading52
import com.dujani.fenxi.trading.Exchange52
import com.dujani.fenxi.trading.Lado52
import com.dujani.fenxi.trading.Mercado52
import com.dujani.fenxi.trading.Motor52
import com.dujani.fenxi.trading.Orden52
import com.dujani.fenxi.trading.Riesgo154
import com.dujani.fenxi.trading.TipoOrden52
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar
import java.util.TimeZone

class Fase154Test {

    private fun msZona(zona: String, anio: Int, mes: Int,
                       dia: Int, hora: Int,
                       minuto: Int): Long {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone(zona))
        c.set(anio, mes - 1, dia, hora, minuto, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun estado(): EstadoTrading52 =
        EstadoTrading52().apply {
            corriendo = true; pausado = false
            killSwitch = false
        }

    private fun ordenHoy(e: EstadoTrading52, n: Int,
                         ahora: Long) {
        e.ordenes.add(Orden52("o$n", "c$n",
            Exchange52.BINANCE, Mercado52.SPOT, "BTC",
            Lado52.LONG, TipoOrden52.MARKET,
            EstadoOrden52.EJECUTADA, 100.0, 100.0,
            100.0, creadaEn = ahora))
    }

    @Test fun limiteOperacionesDia154() {
        val ahora = msZona("America/Mexico_City",
            2026, 12, 28, 10, 0)
        val e = estado()
        repeat(5) { ordenHoy(e, it, ahora) }
        assertEquals(5,
            Riesgo154.operacionesHoy154(e, ahora))
        val m = Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, ahora)
        assertTrue(m.any {
            it.contains("LIMITE DE OPERACIONES") })
        // Rechazadas no cuentan como colocadas.
        val e2 = estado()
        repeat(5) { ordenHoy(e2, it, ahora) }
        e2.ordenes[0].estado = EstadoOrden52.RECHAZADA
        assertEquals(4,
            Riesgo154.operacionesHoy154(e2, ahora))
        // Apagado en 0 declarado.
        e.riesgo.maxOperacionesDia154 = 0
        assertFalse(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, ahora)
            .any { it.contains("LIMITE") })
    }

    @Test fun ventanaHoraria154() {
        val e = estado()
        // Apagada por defecto: no bloquea de madrugada.
        val madrugada = msZona("America/Mexico_City",
            2026, 12, 28, 3, 0)
        assertFalse(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0,
            madrugada).any { it.contains("VENTANA") })
        e.riesgo.ventanaActiva154 = true
        assertTrue(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0,
            madrugada).any {
            it.contains("FUERA DE TU VENTANA") })
        val dentro = msZona("America/Mexico_City",
            2026, 12, 28, 10, 0)
        assertFalse(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, dentro)
            .any { it.contains("VENTANA") })
        // Mal escrita bloquea con motivo.
        e.riesgo.ventanaInicio154 = "25:99"
        assertTrue(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, dentro)
            .any { it.contains("MAL ESCRITA") })
    }

    @Test fun calendarioNyse154() {
        // Navidad 2026 viernes: cerrado feriado.
        val navidad = msZona("America/New_York",
            2026, 12, 25, 11, 0)
        assertTrue(Riesgo154.estadoCalendario154(
            Categoria.ACCIONES, navidad)
            .contains("FERIADO NAVIDAD"))
        assertFalse(Riesgo154.bolsaAbierta154(
            Categoria.ACCIONES, navidad))
        // Vispera 2026: cierre temprano 13:00.
        val visperaTarde = msZona("America/New_York",
            2026, 12, 24, 14, 0)
        assertTrue(Riesgo154.estadoCalendario154(
            Categoria.ACCIONES, visperaTarde)
            .contains("CIERRE TEMPRANO 13:00"))
        val visperaManana = msZona("America/New_York",
            2026, 12, 24, 10, 0)
        assertTrue(Riesgo154.bolsaAbierta154(
            Categoria.ACCIONES, visperaManana))
        // Dia habil normal abierto y fin de semana.
        val lunes = msZona("America/New_York",
            2026, 12, 28, 11, 0)
        assertTrue(Riesgo154.bolsaAbierta154(
            Categoria.ACCIONES, lunes))
        val sabado = msZona("America/New_York",
            2026, 12, 26, 11, 0)
        assertTrue(Riesgo154.estadoCalendario154(
            Categoria.ACCIONES, sabado)
            .contains("FIN DE SEMANA"))
        // 2027: Juneteenth observado 18 jun, cierre
        // temprano solo 26 nov.
        assertEquals("JUNETEENTH (OBSERVADO)",
            Riesgo154.feriadosNyse154["2027-06-18"])
        assertTrue("2027-11-26" in
            Riesgo154.cierresTempranosNyse154)
        assertEquals(20, Riesgo154.feriadosNyse154.size)
        // Cripto e indices: sin calendario inventado.
        assertTrue(Riesgo154.estadoCalendario154(
            Categoria.CRIPTO, navidad)
            .contains("SIN CALENDARIO VERIFICADO"))
        val e = estado()
        assertTrue(Riesgo154.motivos154(e, "NVDA",
            Categoria.ACCIONES, 100.0, 98.0, 104.0,
            navidad).any {
            it.contains("BOLSA DE NUEVA YORK CERRADA") })
        assertFalse(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0,
            navidad).any {
            it.contains("BOLSA DE NUEVA YORK") })
    }

    @Test fun bloqueadosYRecompensa154() {
        val ahora = msZona("America/Mexico_City",
            2026, 12, 28, 10, 0)
        val e = estado()
        e.riesgo.bloqueados154 = "btc, NVDA"
        assertTrue(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, ahora)
            .any { it.contains("BLOQUEADOS") })
        assertFalse(Riesgo154.motivos154(e, "ETH",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, ahora)
            .any { it.contains("BLOQUEADOS") })
        // RR 0.5 bajo la minima 1.0 bloquea; 2.0 pasa.
        assertEquals(0.5, Riesgo154.relacion154(
            100.0, 98.0, 101.0)!!, 0.001)
        assertTrue(Riesgo154.motivos154(e, "ETH",
            Categoria.CRIPTO, 100.0, 98.0, 101.0, ahora)
            .any { it.contains("RECOMPENSA/RIESGO DE") })
        assertFalse(Riesgo154.motivos154(e, "ETH",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, ahora)
            .any { it.contains("RECOMPENSA") })
        // Sin objetivo no se comprueba: bloquea.
        assertTrue(Riesgo154.motivos154(e, "ETH",
            Categoria.CRIPTO, 100.0, 98.0, null, ahora)
            .any { it.contains("SIN DATO") })
        // Minima en 0 apaga la regla.
        e.riesgo.recompensaRiesgoMin154 = 0.0
        assertFalse(Riesgo154.motivos154(e, "ETH",
            Categoria.CRIPTO, 100.0, 98.0, null, ahora)
            .any { it.contains("RECOMPENSA") })
    }

    @Test fun guardaDayTrader154() {
        // Lunes 2026-12-28 11:00 Nueva York, bolsa
        // abierta; 3 day trades paper la semana pasada
        // habil (21,22,23 dic) bloquean la cuarta.
        val ahora = msZona("America/New_York",
            2026, 12, 28, 11, 0)
        val e = estado()
        listOf(21, 22, 23).forEach { dia ->
            e.cierres154.add(CierrePaper154("NVDA",
                Categoria.ACCIONES.name,
                msZona("America/New_York", 2026, 12,
                    dia, 10, 0),
                msZona("America/New_York", 2026, 12,
                    dia, 15, 0)))
        }
        assertEquals(3, Riesgo154.dayTrades154(e, ahora))
        assertTrue(Riesgo154.motivos154(e, "NVDA",
            Categoria.ACCIONES, 100.0, 98.0, 104.0,
            ahora).any {
            it.contains("PATRON DAY TRADER") })
        // Solo acciones EE.UU.: cripto no aplica.
        assertFalse(Riesgo154.motivos154(e, "BTC",
            Categoria.CRIPTO, 100.0, 98.0, 104.0, ahora)
            .any { it.contains("DAY TRADER") })
        // Apagable declarada.
        e.riesgo.guardaPdtActiva154 = false
        assertFalse(Riesgo154.motivos154(e, "NVDA",
            Categoria.ACCIONES, 100.0, 98.0, 104.0,
            ahora).any { it.contains("DAY TRADER") })
        // Cierre de otro dia no es day trade.
        val e2 = estado()
        e2.cierres154.add(CierrePaper154("NVDA",
            Categoria.ACCIONES.name,
            msZona("America/New_York", 2026, 12, 21,
                10, 0),
            msZona("America/New_York", 2026, 12, 22,
                15, 0)))
        assertEquals(0,
            Riesgo154.dayTrades154(e2, ahora))
    }

    @Test fun motorIntegraReglas154() {
        val e = estado()
        e.riesgo.bloqueados154 = "BTC"
        val motivos = Motor52.motivosRiesgo(e, 100.0,
            100.0, 98.0, 0, null, objetivo154 = 104.0)
        assertTrue(motivos.any {
            it.contains("BLOQUEADOS") })
        val orden = Motor52.ejecutarPaper(e,
            Lado52.LONG, TipoOrden52.MARKET, 100.0,
            100.0, 98.0, 104.0, "bloqueada154")
        assertEquals(EstadoOrden52.RECHAZADA,
            orden.estado)
        assertFalse(Motor52.EJECUCION_REAL_PERMITIDA)
    }

    private fun alerta(tipo: TipoAlerta154,
                       unaSolaVez: Boolean = false,
                       veces: Int = 0) = AlertaPlan154(
        id = "a1", activoId = "nvda", simbolo = "NVDA",
        categoria = Categoria.ACCIONES.name, tipo = tipo,
        alcista = true, nivel = 98.0, entrada = 100.0,
        objetivo = 104.0, stop = 98.0,
        horaTexto = "15:30",
        zona = "America/New_York", umbralPct = 3.0,
        unaSolaVez = unaSolaVez, vecesDisparada = veces)

    @Test fun alertasPlanStopObjetivo154() {
        val ahora = msZona("America/New_York",
            2026, 12, 28, 11, 0)
        assertTrue(AlertasPlan154.evaluar154(
            alerta(TipoAlerta154.PLAN_STOP), 97.0,
            null, ahora).dispara)
        assertFalse(AlertasPlan154.evaluar154(
            alerta(TipoAlerta154.PLAN_STOP), 99.0,
            null, ahora).dispara)
        // Sin precio real no suena.
        assertFalse(AlertasPlan154.evaluar154(
            alerta(TipoAlerta154.PLAN_STOP), null,
            null, ahora).dispara)
        val objetivo = alerta(
            TipoAlerta154.PLAN_OBJETIVO)
            .copy(nivel = 104.0)
        assertTrue(AlertasPlan154.evaluar154(
            objetivo, 104.5, null, ahora).dispara)
        // Suena una sola vez y no vuelve.
        assertFalse(AlertasPlan154.evaluar154(
            alerta(TipoAlerta154.PLAN_STOP,
                unaSolaVez = true, veces = 1),
            97.0, null, ahora).dispara)
        // Enfriamiento tras sonar.
        val reciente = alerta(TipoAlerta154.PLAN_STOP)
            .copy(ultimaDisparadaEn = ahora - 60_000,
                vecesDisparada = 1)
        assertFalse(AlertasPlan154.evaluar154(
            reciente, 97.0, null, ahora).dispara)
    }

    @Test fun cierrePlanoHoraCampana154() {
        val cierre = alerta(
            TipoAlerta154.PLAN_CIERRE_PLANO)
        val hora = msZona("America/New_York",
            2026, 12, 28, 15, 31)
        assertTrue(AlertasPlan154.evaluar154(
            cierre, 101.0, null, hora).dispara)
        // Sin precio real no cierra papel.
        assertFalse(AlertasPlan154.evaluar154(
            cierre, null, null, hora).dispara)
        val antes = msZona("America/New_York",
            2026, 12, 28, 14, 0)
        assertFalse(AlertasPlan154.evaluar154(
            cierre, 101.0, null, antes).dispara)
        // Ya sono hoy: no repite.
        val yaSono = cierre.copy(
            ultimaDisparadaEn = hora - 60_000,
            vecesDisparada = 1)
        assertFalse(AlertasPlan154.evaluar154(
            yaSono, 101.0, null, hora).dispara)
        // Hora del dia CDMX.
        val horaDia = alerta(TipoAlerta154.HORA_DIA)
            .copy(horaTexto = "09:30",
                zona = "America/Mexico_City")
        assertTrue(AlertasPlan154.evaluar154(horaDia,
            null, null, msZona("America/Mexico_City",
                2026, 12, 28, 9, 31)).dispara)
        // Campana: lunes habil 09:31 NY suena; feriado
        // y cripto no.
        val campana = alerta(
            TipoAlerta154.CAMPANA_APERTURA)
        assertTrue(AlertasPlan154.evaluar154(campana,
            100.0, null, msZona("America/New_York",
                2026, 12, 28, 9, 31)).dispara)
        assertFalse(AlertasPlan154.evaluar154(campana,
            100.0, null, msZona("America/New_York",
                2026, 12, 25, 9, 31)).dispara)
        val campanaCripto = campana.copy(
            activoId = "btc", simbolo = "BTC",
            categoria = Categoria.CRIPTO.name)
        val r = AlertasPlan154.evaluar154(
            campanaCripto, 100.0, null,
            msZona("America/New_York", 2026, 12, 28,
                9, 31))
        assertFalse(r.dispara)
        assertTrue(r.motivo.contains("PRÓXIMAMENTE"))
    }

    @Test fun porcentajeCierreAnterior154() {
        val ahora = msZona("America/New_York",
            2026, 12, 28, 11, 0)
        val velas = listOf(
            Vela(msZona("America/New_York", 2026, 12,
                23, 0, 0), 99.0, 101.0, 98.0, 100.0,
                10.0),
            Vela(msZona("America/New_York", 2026, 12,
                28, 0, 0), 103.0, 105.0, 102.0,
                104.0, 10.0))
        assertEquals(100.0, AlertasPlan154
            .cierreAnterior154(velas, ahora,
                "America/New_York")!!, 0.001)
        val pct = alerta(TipoAlerta154
            .PORCENTAJE_CIERRE_ANTERIOR)
        assertTrue(AlertasPlan154.evaluar154(pct,
            103.5, 100.0, ahora).dispara)
        assertFalse(AlertasPlan154.evaluar154(pct,
            102.0, 100.0, ahora).dispara)
        assertFalse(AlertasPlan154.evaluar154(pct,
            103.5, null, ahora).dispara)
        val debajo = pct.copy(direccionEncima = false)
        assertTrue(AlertasPlan154.evaluar154(debajo,
            96.5, 100.0, ahora).dispara)
    }

    @Test fun complementoAlSonar154() {
        val antes = Foto154("nvda", 1L, 10.0,
            mapOf("RSI" to 30.0, "MACD" to -30.0),
            mapOf("RSI" to 0.2, "VWAP" to -0.1),
            "Noticia vieja", 1L,
            listOf("RIESGO VIEJO"), "IA antes")
        val ahora = Foto154("nvda", 2L, 35.0,
            mapOf("RSI" to -30.0, "MACD" to -30.0),
            mapOf("RSI" to -0.6, "VWAP" to -0.1),
            "Noticia nueva que aparecio", 2L,
            listOf("RIESGO VIEJO", "RIESGO NUEVO"),
            "IA ahora")
        val lineas = AlertasPlan154
            .compararFoto154(antes, ahora)
            .joinToString("\n")
        assertTrue(lineas.contains("CONSENSO COMPLETO"))
        assertTrue(lineas.contains(
            "ALGORITMOS QUE CAMBIARON DE VOTO"))
        assertTrue(lineas.contains("RSI"))
        assertTrue(lineas.contains(
            "INDICADOR QUE MAS SE MOVIO: RSI"))
        assertTrue(lineas.contains(
            "NOTICIA QUE APARECIÓ"))
        assertTrue(lineas.contains(
            "RIESGO NUEVO DETECTADO"))
        assertTrue(lineas.contains(
            "NINGUN ALGORITMO PUEDE HACERLA SONAR"))
        // Sin foto anterior se declara.
        assertTrue(AlertasPlan154.compararFoto154(
            null, ahora).joinToString("\n")
            .contains("SIN FOTO ANTERIOR"))
        // Catalogo: cada tipo con su interruptor.
        TipoAlerta154.entries.forEach { tipo ->
            assertTrue(Alertas101.catalogo.any {
                it.id == tipo.idCatalogo })
        }
    }

    @Test fun cableadoYVersion154() {
        fun leer(ruta: String): String {
            val f = listOf(File(ruta), File("app/$ruta"),
                File("../$ruta")).firstOrNull {
                    it.exists() }
                ?: error("no existe $ruta")
            return f.readText()
        }
        val base = "src/main/java/com/dujani/fenxi/"
        val riesgo = leer(base + "trading/Riesgo154.kt")
        assertTrue(riesgo.contains("PanelRiesgo154"))
        assertTrue(riesgo.contains(
            "NYSE.COM/MARKETS/HOURS-CALENDARS"))
        assertTrue(riesgo.contains(
            "NINGUNO PUEDE CONVERTIR UN"))
        val alertas = leer(base +
            "alertas/AlertasPlan154.kt")
        assertTrue(alertas.contains(
            "crearTresDelPlan154"))
        assertTrue(alertas.contains(
            "PanelAlertasPlan154"))
        assertTrue(alertas.contains(
            "CIERRE PLANO AUTOMATICO"))
        assertTrue(alertas.contains("unaSolaVez"))
        val segundo = leer(base +
            "alertas/SegundoPlano98.kt")
        assertTrue(segundo.contains("ciclo154"))
        val pantallas = leer(base +
            "pantallas/PantallasPrincipales.kt")
        assertTrue(pantallas.contains(
            "PanelAlertasPlan154(state)"))
        val auto = leer(base +
            "trading/AutoTradingUi.kt")
        assertTrue(auto.contains("PanelRiesgo154"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 155"))
        assertTrue(gradle.contains("1.5.8-fase154"))
    }
}
