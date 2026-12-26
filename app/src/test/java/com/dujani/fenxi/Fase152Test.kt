// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Complemento128
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.trading.PlanSalida152
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar
import java.util.TimeZone

class Fase152Test {

    private val btc = AssetDef("btc", "BTC", "Bitcoin",
        Categoria.CRIPTO, "Kraken", "XXBTZUSD")
    private val nvda = AssetDef("nvda", "NVDA", "Nvidia",
        Categoria.ACCIONES, "Yahoo Finance", "NVDA")

    private fun msUtc(anio: Int, mes: Int, dia: Int,
                      hora: Int, minuto: Int): Long {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"))
        c.set(anio, mes - 1, dia, hora, minuto, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun rangoCripto(): PlanSalida152.Rango152 {
        val ahora = msUtc(2026, 12, 25, 12, 0)
        val base = msUtc(2026, 12, 25, 0, 0)
        val velas = listOf(
            Vela(base, 102.0, 108.0, 100.0, 105.0, 10.0),
            Vela(base + 300_000, 105.0, 110.0, 103.0,
                109.0, 12.0),
            Vela(base + 600_000, 109.0, 109.5, 104.0,
                106.0, 9.0),
            // Fuera de la ventana: no entra al rango.
            Vela(base + 900_000, 106.0, 130.0, 90.0,
                120.0, 99.0))
        return PlanSalida152.rango152(Categoria.CRIPTO,
            velas, ahora)!!
    }

    @Test fun rangoVentanaEquivalenteCripto152() {
        val r = rangoCripto()
        assertEquals(110.0, r.maximo, 0.001)
        assertEquals(100.0, r.minimo, 0.001)
        assertEquals(105.0, r.puntoMedio, 0.001)
        assertEquals(3, r.velasUsadas)
        assertFalse(r.ventana.aperturaReal)
        assertTrue(r.ventana.etiqueta.contains(
            "VENTANA EQUIVALENTE DECLARADA"))
        assertTrue(r.ventana.etiqueta.contains(
            "NO ES UNA APERTURA"))
        // Sin velas dentro de la ventana no hay rango.
        assertNull(PlanSalida152.rango152(
            Categoria.CRIPTO, emptyList(),
            msUtc(2026, 12, 25, 12, 0)))
    }

    @Test fun rangoAperturaRealBolsa152() {
        // 2026-12-24 15:00 UTC = 10:00 en Nueva York:
        // la ventana es la apertura real 09:30-09:45 ET
        // = 14:30-14:45 UTC.
        val ahora = msUtc(2026, 12, 24, 15, 0)
        val ventana = PlanSalida152.ventana152(
            Categoria.ACCIONES, ahora)
        assertTrue(ventana.aperturaReal)
        assertEquals(msUtc(2026, 12, 24, 14, 30),
            ventana.inicioEn)
        val velas = listOf(
            Vela(ventana.inicioEn, 50.0, 52.0, 49.0,
                51.0, 100.0),
            Vela(ventana.inicioEn + 300_000, 51.0, 53.0,
                50.5, 52.5, 110.0),
            Vela(ventana.inicioEn + 600_000, 52.5, 52.8,
                51.5, 52.0, 90.0))
        val r = PlanSalida152.rango152(
            Categoria.ACCIONES, velas, ahora)!!
        assertEquals(53.0, r.maximo, 0.001)
        assertEquals(49.0, r.minimo, 0.001)
        assertTrue(r.ventana.etiqueta.contains(
            "APERTURA REAL DE BOLSA"))
    }

    @Test fun atr14VelasCompletas152() {
        val ahora = msUtc(2026, 12, 25, 12, 0)
        val velas = (0 until 20).map { i ->
            val t = ahora - (20 - i) * 900_000L
            Vela(t, 100.0, 101.0, 99.0, 100.0, 10.0)
        }
        // TR de cada vela = 2 exacto.
        assertEquals(2.0, PlanSalida152.atr14_152(
            velas, "15M", ahora)!!, 0.001)
        // La vela en curso no cuenta y sin quince
        // completas no hay ATR inventado.
        assertNull(PlanSalida152.atr14_152(
            velas.take(14), "15M", ahora))
    }

    private fun construir(
        tipo: PlanSalida152.TipoStop152 =
            PlanSalida152.TipoStop152.PUNTO_MEDIO_RANGO,
        alcista: Boolean = true,
        nivel: Double? = null, stopPropio: Double? = null,
        porcentaje: Double = 1.0, multiplo: Double = 1.5,
        atr: Double? = 2.0, objetivoR: Double = 2.0,
        diferencial: Double? = 0.05,
        rango: PlanSalida152.Rango152? = rangoCripto()
    ) = PlanSalida152.construir152(
        def = btc, alcista = alcista, rango = rango,
        nivelPropio = nivel, tipoStop = tipo,
        stopPropio = stopPropio,
        porcentajeStop = porcentaje,
        multiploAtr = multiplo, atr14 = atr,
        objetivoR = objetivoR, horaCierrePlano = "14:55",
        temporalidad = "15M", comprobacionVolumen = false,
        volumenRatioMinimo = 1.0,
        diferencial = diferencial,
        ahoraMs = msUtc(2026, 12, 25, 12, 0))

    @Test fun cadaStopElegibleYObjetivoRExacto152() {
        // Punto medio: entrada 110, stop 105, riesgo 5,
        // objetivo 2R exacto = 120.
        var r = construir()
        assertNotNull(r.plan)
        assertEquals(110.0, r.plan!!.entrada, 0.001)
        assertEquals(105.0, r.plan.stop, 0.001)
        assertEquals(120.0, r.plan.objetivo, 0.001)
        assertEquals(2.0, r.plan.objetivoR, 0.001)
        assertTrue(r.lineas.any {
            it.contains("2R EXACTO") })
        // Minimo del rango: stop 100, objetivo 1R = 120.
        r = construir(
            PlanSalida152.TipoStop152.MINIMO_RANGO,
            objetivoR = 1.0)
        assertEquals(100.0, r.plan!!.stop, 0.001)
        assertEquals(120.0, r.plan.objetivo, 0.001)
        // Precio propio.
        r = construir(
            PlanSalida152.TipoStop152.PRECIO_PROPIO,
            stopPropio = 107.0, objetivoR = 1.0)
        assertEquals(107.0, r.plan!!.stop, 0.001)
        assertEquals(113.0, r.plan.objetivo, 0.001)
        // Porcentaje bajo la entrada: 2 % de 110 = 107.8.
        r = construir(
            PlanSalida152.TipoStop152.PORCENTAJE_ENTRADA,
            porcentaje = 2.0, objetivoR = 1.0)
        assertEquals(107.8, r.plan!!.stop, 0.001)
        // Multiplo ATR14: 1.5 x 2 = 3 bajo la entrada.
        r = construir(
            PlanSalida152.TipoStop152.MULTIPLO_ATR14,
            objetivoR = 1.0)
        assertEquals(107.0, r.plan!!.stop, 0.001)
        // Bajista espejo declarado: entrada minimo 100,
        // stop maximo 110, objetivo 2R = 80.
        r = construir(
            PlanSalida152.TipoStop152.MINIMO_RANGO,
            alcista = false)
        assertEquals(100.0, r.plan!!.entrada, 0.001)
        assertEquals(110.0, r.plan.stop, 0.001)
        assertEquals(80.0, r.plan.objetivo, 0.001)
        // Nivel elegido por Dujani manda sobre el rango.
        r = construir(nivel = 115.0, objetivoR = 1.0)
        assertEquals(115.0, r.plan!!.entrada, 0.001)
        assertEquals("NIVEL ELEGIDO POR TI",
            r.plan.fuenteNivel)
    }

    @Test fun rechazosExplicados152() {
        // Stop propio del lado equivocado.
        var r = construir(
            PlanSalida152.TipoStop152.PRECIO_PROPIO,
            stopPropio = 115.0)
        assertNull(r.plan)
        assertTrue(r.rechazos.any {
            it.contains("LADO EQUIVOCADO") })
        // Objetivo por debajo (validacion directa).
        val (rec, _) = PlanSalida152.validar152(
            true, 110.0, 105.0, 108.0, 0.05)
        assertTrue(rec.any {
            it.contains("OBJETIVO") &&
                it.contains("POR DEBAJO") })
        // Stop demasiado pegado para el diferencial real.
        r = construir(
            PlanSalida152.TipoStop152.PRECIO_PROPIO,
            stopPropio = 109.99, diferencial = 0.05)
        assertNull(r.plan)
        assertTrue(r.rechazos.any {
            it.contains("DEMASIADO PEGADO") &&
                it.contains("DIFERENCIAL") })
        // Sin diferencial real: advertencia SIN DATO,
        // nunca fingir que sobrevive.
        r = construir(diferencial = null)
        assertNotNull(r.plan)
        assertTrue(r.advertencias.any {
            it.contains("SIN DATO DE DIFERENCIAL") })
        // Sin rango y sin nivel: rechazo honesto.
        r = construir(rango = null)
        assertNull(r.plan)
        assertTrue(r.rechazos.any {
            it.contains("SIN DATO DEL RANGO") })
        // Sin ATR no hay stop ATR inventado.
        r = construir(
            PlanSalida152.TipoStop152.MULTIPLO_ATR14,
            atr = null)
        assertNull(r.plan)
        assertTrue(r.rechazos.any {
            it.contains("ATR DE CATORCE VELAS") })
        // Diferencial desde el libro real.
        val libro = listOf(
            Indicadores121.NivelLibro(109.9, 1.0, true),
            Indicadores121.NivelLibro(110.1, 1.0, false))
        assertEquals(0.2, PlanSalida152
            .diferencial152(libro)!!, 0.001)
        assertNull(PlanSalida152.diferencial152(
            emptyList()))
    }

    private fun planBase(
        conVolumen: Boolean = false
    ): PlanSalida152.Plan152 {
        val creado = msUtc(2026, 12, 25, 12, 0)
        return PlanSalida152.Plan152(
            activoId = "btc", simbolo = "BTC",
            categoria = "CRIPTO", alcista = true,
            entrada = 110.0,
            fuenteNivel = "RANGO DE QUINCE MINUTOS",
            rangoMaximo = 110.0, rangoMinimo = 100.0,
            ventanaEtiqueta = "VENTANA EQUIVALENTE",
            tipoStop = PlanSalida152.TipoStop152
                .PUNTO_MEDIO_RANGO,
            stop = 105.0, objetivoR = 2.0,
            objetivo = 120.0, horaCierrePlano = "14:55",
            zonaCierrePlano = "America/Mexico_City",
            temporalidad = "15M",
            comprobacionVolumen = conVolumen,
            volumenRatioMinimo = 1.0, atr14 = 2.0,
            diferencialReal = 0.05, creadoEn = creado,
            expiraEn = creado + 6 * 3600_000L)
    }

    @Test fun temporizadorEsperandoMechaYDisparo152() {
        val plan = planBase()
        val t0 = plan.creadoEn
        // Mecha que pincha 110 sin cerrar encima: no
        // dispara nunca, sigue esperando con distancia.
        val mecha = Vela(t0, 108.0, 112.0, 107.0,
            109.0, 10.0)
        var ev = PlanSalida152.evaluar152(plan,
            listOf(mecha), t0 + 900_000L)
        assertEquals(PlanSalida152.Estado152.ESPERANDO,
            ev.plan.estado)
        assertTrue(ev.mechaSinCierre)
        assertTrue(ev.texto.contains("ESPERANDO"))
        assertTrue(ev.texto.contains("MECHA"))
        assertEquals(1.0, ev.distancia!!, 0.001)
        // Cierre completo que supera: disparado con hora
        // y precio reales de ese cierre.
        val cierre = Vela(t0 + 900_000L, 109.0, 112.0,
            108.5, 111.0, 20.0)
        ev = PlanSalida152.evaluar152(plan,
            listOf(mecha, cierre), t0 + 1_800_000L)
        assertEquals(PlanSalida152.Estado152.DISPARADO,
            ev.plan.estado)
        assertEquals(111.0, ev.plan.precioDisparo!!,
            0.001)
        assertEquals(t0 + 1_800_000L,
            ev.plan.disparadoEn)
        assertTrue(ev.texto.contains("DISPARADO"))
        assertTrue(ev.texto.contains("CIERRE COMPLETO"))
        // La vela en curso no dispara aunque ya supere.
        ev = PlanSalida152.evaluar152(plan,
            listOf(cierre), t0 + 1_200_000L)
        assertEquals(PlanSalida152.Estado152.ESPERANDO,
            ev.plan.estado)
        // Un cierre anterior a guardar no dispara.
        val antes = Vela(t0 - 900_000L, 109.0, 112.0,
            108.0, 111.0, 20.0)
        ev = PlanSalida152.evaluar152(plan,
            listOf(antes), t0 + 900_000L)
        assertEquals(PlanSalida152.Estado152.ESPERANDO,
            ev.plan.estado)
    }

    @Test fun temporizadorVolumenYExpirado152() {
        val plan = planBase(conVolumen = true)
        val t0 = plan.creadoEn
        val previas = (1..6).map { i ->
            Vela(t0 - i * 900_000L, 100.0, 101.0, 99.0,
                100.0, 100.0) }
        // Cierra encima pero con volumen bajo: no dispara.
        val floja = Vela(t0, 109.0, 112.0, 108.0,
            111.0, 50.0)
        var ev = PlanSalida152.evaluar152(plan,
            previas + floja, t0 + 900_000L)
        assertEquals(PlanSalida152.Estado152.ESPERANDO,
            ev.plan.estado)
        assertEquals(false, ev.volumenAcompana)
        assertTrue(ev.volumenTexto.contains(
            "NO ACOMPANA"))
        // La siguiente con volumen que acompana dispara.
        val fuerte = Vela(t0 + 900_000L, 111.0, 113.0,
            110.5, 112.0, 150.0)
        ev = PlanSalida152.evaluar152(plan,
            previas + floja + fuerte, t0 + 1_800_000L)
        assertEquals(PlanSalida152.Estado152.DISPARADO,
            ev.plan.estado)
        assertEquals(true, ev.volumenAcompana)
        // Sin volumen real no se inventa la confirmacion.
        val sinVol = Vela(t0, 109.0, 112.0, 108.0,
            111.0, 0.0)
        ev = PlanSalida152.evaluar152(plan,
            previas + sinVol, t0 + 900_000L)
        assertEquals(PlanSalida152.Estado152.ESPERANDO,
            ev.plan.estado)
        assertNull(ev.volumenAcompana)
        // Expirado al llegar el cierre plano sin disparo.
        ev = PlanSalida152.evaluar152(planBase(),
            listOf(Vela(t0, 108.0, 109.0, 107.0, 108.5,
                10.0)),
            planBase().expiraEn + 60_000L)
        assertEquals(PlanSalida152.Estado152.EXPIRADO,
            ev.plan.estado)
        assertTrue(ev.texto.contains("EXPIRADO"))
        assertTrue(ev.texto.contains("CIERRE PLANO"))
    }

    @Test fun persistenciaUnSoloObjeto152() {
        val plan = planBase().copy(
            estado = PlanSalida152.Estado152.DISPARADO,
            disparadoEn = planBase().creadoEn + 900_000L,
            precioDisparo = 111.0)
        val vuelta = PlanSalida152.desdeJson152(
            PlanSalida152.aJson152(plan))!!
        assertEquals(plan, vuelta)
        // El mismo objeto en el formato de la maquina.
        val p149 = PlanSalida152.plan149De152(plan, 109.0)
        assertEquals(110.0, p149.entrada, 0.001)
        assertEquals(120.0, p149.objetivo, 0.001)
        assertEquals(105.0, p149.stop, 0.001)
    }

    @Test fun complementoApoyaContradiceSinDatos152() {
        fun resultado(consenso: Double?) =
            Complemento128.Resultado(consenso,
                consenso?.let { 70.0 },
                listOf(Complemento128.Grupo(
                    "31 ALGORITMOS DE MERCADO", consenso,
                    31, 31, 1.3, "detalle")),
                0, emptyList(), emptyList())
        val plan = planBase()
        var lineas = PlanSalida152.complemento152(plan,
            resultado(50.0), "AUTOMATICO", "",
            "EL VOLUMEN ACOMPANA",
            "SIN NOTICIA RELEVANTE")
        assertTrue(lineas.any {
            it.contains("APOYA EL PLAN") })
        assertTrue(lineas.any {
            it.contains("NI UNA MECHA") })
        lineas = PlanSalida152.complemento152(plan,
            resultado(-50.0), "AUTOMATICO", "",
            "EL VOLUMEN NO ACOMPANA",
            "HAY NOTICIA QUE PUEDE MOVER")
        assertTrue(lineas.any {
            it.contains("CONTRADICE EL PLAN") })
        lineas = PlanSalida152.complemento152(plan,
            resultado(null), "AUTOMATICO", "",
            "SIN DATO DE VOLUMEN", "SIN NOTICIA")
        assertTrue(lineas.any {
            it.contains("NO TIENE DATOS SUFICIENTES") })
    }

    @Test fun conexionYVersion152() {
        fun leer(ruta: String): String {
            var dir = File(".").absoluteFile
            repeat(6) {
                val f = File(dir, ruta)
                if (f.exists()) return f.readText()
                dir = dir.parentFile ?: dir
            }
            return File(ruta).readText()
        }
        val base = "app/src/main/java/com/dujani/fenxi/"
        val pantallas = leer(base +
            "pantallas/PantallasPrincipales.kt")
        // Fase 159: plan de salida fuera de Inicio, dentro de ANACRONIA.
        assertTrue(pantallas.contains("ANACRONIA") || pantallas.contains("PanelMaquinaTiempo149"))
        assertTrue(pantallas.contains(
            "PanelPlanesAlertas152"))
        val segundo = leer(base +
            "alertas/SegundoPlano98.kt")
        assertTrue(segundo.contains(
            "cicloSegundoPlano152"))
        val alertas = leer(base + "alertas/Alertas101.kt")
        assertTrue(alertas.contains("notificarPlan152"))
        val maquina = leer(base +
            "analisis/MaquinaTiempo149.kt")
        assertTrue(maquina.contains("elegido152"))
        assertTrue(maquina.contains(
            "difiereDeSenal152"))
        val ticket = leer(base +
            "trading/AutoTradingUi.kt")
        assertTrue(ticket.contains("elegido152"))
        assertTrue(ticket.contains(
            "PLAN DE SALIDA ELEGIBLE GUARDADO"))
        val gradle = leer("app/build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 164"))
        assertTrue(gradle.contains("1.6.7-fase163"))
        assertTrue(nvda.categoria ==
            Categoria.ACCIONES)
    }
}
