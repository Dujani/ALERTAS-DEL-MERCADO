// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Complemento128
import com.dujani.fenxi.analisis.MaquinaTiempo149
import com.dujani.fenxi.graficas.Vela
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar
import java.util.TimeZone

class Fase149Test {
    private fun ms(dia: Int, hora: Int): Long {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("America/Mexico_City"))
        c.set(2026, Calendar.DECEMBER, dia, hora, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    // Plan real de ejemplo: precio 100, entrada 101,
    // objetivo 104, stop 99 (R objetivo = 1.5R).
    private val planAlcista = MaquinaTiempo149.Plan149(
        true, 101.0, 104.0, 99.0, 100.0)

    private fun sesion(dia: Int, tipo: String): List<Vela> {
        fun v(hora: Int, a: Double, mx: Double, mn: Double,
            c: Double) = Vela(ms(dia, hora), a, mx, mn, c)
        return when (tipo) {
            "objetivo" -> listOf(
                v(10, 100.0, 101.5, 99.5, 101.0),
                v(11, 101.0, 104.5, 100.5, 104.0),
                v(12, 104.0, 104.2, 103.0, 103.5),
                v(13, 103.5, 104.0, 103.0, 103.8))
            "stop" -> listOf(
                v(10, 100.0, 101.5, 100.0, 101.0),
                v(11, 101.0, 101.2, 98.5, 99.0),
                v(12, 99.0, 100.0, 98.8, 99.5),
                v(13, 99.5, 100.2, 99.0, 100.0))
            "abierta" -> listOf(
                v(10, 100.0, 101.5, 100.0, 101.2),
                v(11, 101.2, 102.0, 100.5, 101.8),
                v(12, 101.8, 102.2, 101.0, 102.0),
                v(13, 102.0, 102.1, 101.5, 102.0))
            "ambos" -> listOf(
                v(10, 100.0, 101.5, 100.0, 101.0),
                v(11, 101.0, 105.0, 98.0, 102.0),
                v(12, 102.0, 103.0, 101.0, 102.5),
                v(13, 102.5, 103.0, 102.0, 102.8))
            else -> listOf( // no disparo
                v(10, 100.0, 100.8, 99.5, 100.4),
                v(11, 100.4, 100.9, 99.8, 100.2),
                v(12, 100.2, 100.7, 99.6, 100.1),
                v(13, 100.1, 100.6, 99.7, 100.3))
        }
    }

    @Test fun desenlaces149() {
        val obj = MaquinaTiempo149.evaluarSesion149(
            planAlcista, sesion(1, "objetivo"))
        assertEquals(MaquinaTiempo149.Desenlace149.OBJETIVO,
            obj.desenlace)
        assertEquals(1.5, obj.r!!, 0.001)
        val stp = MaquinaTiempo149.evaluarSesion149(
            planAlcista, sesion(2, "stop"))
        assertEquals(MaquinaTiempo149.Desenlace149.STOP,
            stp.desenlace)
        assertEquals(-1.0, stp.r!!, 0.001)
        val abi = MaquinaTiempo149.evaluarSesion149(
            planAlcista, sesion(3, "abierta"))
        assertEquals(MaquinaTiempo149.Desenlace149.ABIERTA,
            abi.desenlace)
        assertEquals(0.5, abi.r!!, 0.001)
        val no = MaquinaTiempo149.evaluarSesion149(
            planAlcista, sesion(4, "no"))
        assertEquals(
            MaquinaTiempo149.Desenlace149.NO_DISPARO,
            no.desenlace)
        assertNull(no.r)
        // Misma vela toca objetivo y stop: cuenta el stop.
        val ambos = MaquinaTiempo149.evaluarSesion149(
            planAlcista, sesion(5, "ambos"))
        assertEquals(MaquinaTiempo149.Desenlace149.STOP,
            ambos.desenlace)
    }

    @Test fun bajista149() {
        val plan = MaquinaTiempo149.Plan149(
            false, 99.0, 96.0, 101.0, 100.0)
        fun v(hora: Int, a: Double, mx: Double, mn: Double,
            c: Double) = Vela(ms(6, hora), a, mx, mn, c)
        val r = MaquinaTiempo149.evaluarSesion149(plan,
            listOf(
                v(10, 100.0, 100.5, 98.5, 99.0),
                v(11, 99.0, 99.5, 95.5, 96.0),
                v(12, 96.0, 97.0, 95.8, 96.5),
                v(13, 96.5, 97.0, 96.0, 96.8)))
        assertEquals(MaquinaTiempo149.Desenlace149.OBJETIVO,
            r.desenlace)
        assertEquals(1.5, r.r!!, 0.001)
    }

    @Test fun calculoCompleto149() {
        val tipos = listOf("objetivo", "objetivo", "objetivo",
            "objetivo", "objetivo", "objetivo", "stop",
            "stop", "stop", "abierta", "abierta", "no")
        val velas = tipos.flatMapIndexed { i, t ->
            sesion(i + 1, t) }
        val ahora = ms(20, 10)
        val r = MaquinaTiempo149.calcular149("BTC",
            planAlcista, velas, "1H", "1H", ahora)
        assertNotNull(r)
        r!!
        assertTrue(r.porDiaReal)
        assertEquals(12, r.sesionesReales)
        assertEquals(3000, r.repeticiones)
        assertEquals(11, r.disparos)
        assertEquals(6, r.tocaronObjetivo)
        assertEquals(3, r.tocaronStop)
        assertEquals(2, r.quedaronAbiertas)
        assertEquals(1, r.noDispararon)
        // Objetivo + stop + abierta suman 100.
        assertEquals(100.0,
            r.pctObjetivo + r.pctStop + r.pctAbierta, 0.01)
        assertTrue(r.pctObjetivo > r.pctStop)
        assertTrue(r.pctNoDisparo > 0)
        // R promedio historico: (6*1.5 - 3 + 2*0.5) / 11.
        assertEquals(7.0 / 11, r.rPromedio!!, 0.001)
        assertTrue(r.veredicto.contains("SIMULACION"))
        assertTrue(r.linea149().contains(
            "MÁQUINA DEL TIEMPO"))
        // Semilla fija repetible: mismo resultado.
        val r2 = MaquinaTiempo149.calcular149("BTC",
            planAlcista, velas, "1H", "1H", ahora)!!
        assertEquals(r.pctObjetivo, r2.pctObjetivo, 0.0)
        assertEquals(r.pctStop, r2.pctStop, 0.0)
    }

    @Test fun sinDatoHonesto149() {
        val pocas = sesion(1, "objetivo")
        assertNull(MaquinaTiempo149.calcular149("BTC",
            planAlcista, pocas, "15M", "15M", ms(20, 10)))
        assertTrue(MaquinaTiempo149.motivoSinDato149(
            planAlcista, pocas, ms(20, 10))
            .contains("FALTA TRAER HISTÓRICO"))
        assertNull(MaquinaTiempo149.calcular149("BTC",
            MaquinaTiempo149.Plan149(true, 101.0, 100.0,
                99.0, 100.0),
            (1..12).flatMap { sesion(it, "objetivo") },
            "1H", "1H", ms(20, 10)))
        assertTrue(MaquinaTiempo149.ultimoTexto149("ZZZ149")
            .contains("PRÓXIMAMENTE"))
    }

    @Test fun veredictoVolado149() {
        val v = MaquinaTiempo149.veredicto149(
            45.0, 44.0, 11.0, 0.02, 30)
        assertTrue(v.contains("VOLADO"))
        assertTrue(v.contains("NO PREDICCION"))
    }

    @Test fun complementoSinDuplicar149() {
        val complemento = Complemento128.calcular(
            indicadores = mapOf("VWAP" to 0.5,
                "RSI" to 0.4),
            algoritmos = (0 until 50).map {
                com.dujani.fenxi.analisis.Algoritmos31
                    .Resultado("A$it", 40.0) },
            noticiasImpacto = 30.0,
            iaPuntuacion = 50.0,
            iaDetalle = "LOCAL",
            aprendizaje = listOf(20.0),
            miedoCodicia = 60)
        val c = MaquinaTiempo149.complementar149(
            planAlcista, complemento, "AUTOMATICO",
            "PROVEEDOR · MODELO")
        assertEquals(true, c.acompana)
        assertTrue(c.texto.contains("ACOMPANA"))
        assertTrue(c.evidencias.any {
            it.contains("IA EN MODO AUTOMATICO") })
        assertTrue(c.evidencias.any {
            it.contains("NO VOTARON DOS VECES") })
        val contra = MaquinaTiempo149.complementar149(
            MaquinaTiempo149.Plan149(false, 99.0, 96.0,
                101.0, 100.0),
            complemento, "LOCAL", "")
        assertEquals(false, contra.acompana)
        assertTrue(contra.texto.contains("CONTRADICE"))
        assertTrue(contra.riesgos.isNotEmpty())
    }

    @Test fun conectadoEnTodasPartes149() {
        fun leer(ruta: String) =
            File("src/main/java/com/dujani/fenxi/" + ruta)
                .readText()
        assertTrue(leer("analisis/Simulador.kt")
            .contains("PanelMaquinaTiempo149(state, def)"))
        val pantallas = leer("pantallas/" +
            "PantallasPrincipales.kt")
        assertTrue(pantallas.contains(
            "PanelMaquinaTiempo149(state, defSenal"))
        assertTrue(pantallas.contains(
            "PanelMaquinaTiempo149(state, def)"))
        assertTrue(leer("diseno/PrimitivasPantallasUi.kt")
            .contains("compacto = true"))
        assertTrue(leer("analisis/Algoritmos31.kt")
            .contains("complemento = complemento128"))
        val notif = leer("alertas/Notificaciones111.kt")
        assertTrue(notif.contains("maquinaTiempo149"))
        assertTrue(notif.contains("ultimoTexto149"))
        assertTrue(leer("ajustes/AcercaDe.kt")
            .contains("Jakeschincariol/day-trader-skill"))
        assertTrue(leer("ajustes/AcercaDe.kt")
            .contains("copyright 2026 Jake Schincariol"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 172"))
        assertTrue(gradle.contains("1.7.5-fase171"))
    }
}
