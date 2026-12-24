// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.serieEnVivo119
import com.dujani.fenxi.graficas.TemporalidadVelasCore
import com.dujani.fenxi.seguridad.Proteccion106
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Fase 119: Dujani cambio el paquete para clonarla y no
 * aparecio el cuadro COPIA ALTERADA. Causa: hasta la
 * fase 117 solo se verificaba la firma y solo dentro de
 * donaciones. Ahora paquete cambiado o firma distinta se
 * detecta al abrir, con cuadro y donaciones impedidas.
 */
class Fase119Test {
    @Test fun originalPaqueteYFirmaPasa() {
        assertNull(Proteccion106.motivoCopiaAlterada(
            Proteccion106.PAQUETE_ORIGINAL,
            Proteccion106.CERTIFICADO_DUJANI, false))
    }

    @Test fun clonPaqueteCambiadoDetectado() {
        // Aunque la vuelvan a firmar con la firma que sea.
        assertEquals("PAQUETE_Y_FIRMA",
            Proteccion106.motivoCopiaAlterada(
                "com.dujani.fenxi.clon", "otrahuella", false))
        assertEquals("PAQUETE",
            Proteccion106.motivoCopiaAlterada(
                "com.dujani.fenxi.clon",
                Proteccion106.CERTIFICADO_DUJANI, false))
    }

    @Test fun firmaDistintaMismoPaqueteDetectada() {
        assertEquals("FIRMA",
            Proteccion106.motivoCopiaAlterada(
                Proteccion106.PAQUETE_ORIGINAL,
                "otrahuella", false))
        assertEquals("FIRMA",
            Proteccion106.motivoCopiaAlterada(
                Proteccion106.PAQUETE_ORIGINAL, null, false))
    }

    @Test fun pruebaDepurableEmuladorNoSeMarcaPorFirma() {
        // Debug CI: mismo paquete, firma de depuracion.
        assertNull(Proteccion106.motivoCopiaAlterada(
            Proteccion106.PAQUETE_ORIGINAL,
            "firmadepuracion", true))
        // Pero un clon con paquete cambiado se marca igual.
        assertEquals("PAQUETE",
            Proteccion106.motivoCopiaAlterada(
                "com.dujani.fenxi.clon",
                "firmadepuracion", true))
    }

    @Test fun cuadroAlAbrirYDonacionesBloqueadas() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val main = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt").readText()
        assertTrue(main.contains("copiaAlterada119"))
        assertTrue(main.contains("AvisoCopiaAlterada109()"))
        // Sin vigilancia en la copia clonada.
        assertTrue(main.contains("if (!copiaAlterada119)"))
        val carinosa = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ajustes/Carinosa104.kt").readText()
        assertTrue(carinosa.contains(
            "!Proteccion106.copiaAlterada(ctx)"))
        assertTrue(carinosa.contains("PAQUETE"))
        assertTrue(carinosa.contains("DETECTADA"))
    }

    @Test fun miniGraficoEnVivoConPrecioReal() {
        assertEquals(listOf(1.0, 2.0, 3.5),
            serieEnVivo119(listOf(1.0, 2.0), 3.5))
        assertEquals(listOf(1.0, 2.0),
            serieEnVivo119(listOf(1.0, 2.0), 2.0))
        assertEquals(listOf(1.0, 2.0),
            serieEnVivo119(listOf(1.0, 2.0), null))
        assertEquals(listOf(1.0, 2.0),
            serieEnVivo119(listOf(1.0, 2.0), 0.0))
    }

    @Test fun iconosOficialesMismoTamanoSinCirculo() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val icono = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/diseno/IconoOficialUi.kt").readText()
        assertTrue(icono.contains("TAMANO_ICONO_MERCADO103"))
        assertTrue(icono.contains("sin circulo"))
        // Fuera el aro interior que rodeaba la marca.
        assertFalse(icono.contains("r * .88f"))
        val prim = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt").readText()
        assertTrue(prim.contains("precioActual = q?.precio"))
        assertTrue(prim.contains("delay(3_000L)"))
    }

    @Test fun graficaDetalleTodosEthXrpCsco() {
        assertEquals("ETHUSD",
            TemporalidadVelasCore.parKraken119("ETH"))
        assertEquals("XRPUSD",
            TemporalidadVelasCore.parKraken119("XRP"))
        assertNull(TemporalidadVelasCore.parKraken119("CSCO"))
        assertEquals(listOf("ETH-USD", "ETH"),
            TemporalidadVelasCore.simbolosYahoo119("ETH", "ETH-USD"))
        assertEquals(listOf("XRP-USD", "XRP"),
            TemporalidadVelasCore.simbolosYahoo119("XRP", "XRP-USD"))
        assertEquals(listOf("CSCO"),
            TemporalidadVelasCore.simbolosYahoo119("CSCO", "CSCO"))
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val datos = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/datos/BaseDatosLocal.kt").readText()
        assertTrue(datos.contains("cadena de fuentes"))
        assertTrue(datos.contains("simbolosYahoo119"))
        val prim = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt").readText()
        // Fase 129: ya no solo hasta llenar; descarga
        // continua sincronizada fusionando velas.
        assertTrue(prim.contains("fusionarVelas"))
        assertTrue(prim.contains("SINCRONIZADO"))
    }

    @Test fun detalleCambiarMercadoSinEncimarse() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val pantallas = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt").readText()
        // Detalle y senal: selector sin panel encimado y
        // detalle desde arriba al cambiar de mercado.
        assertTrue(pantallas.contains("key(def.id) { Cuerpo43 {"))
        assertEquals(2, pantallas.split(
            "mostrarInfo = false").size - 1)
    }

    @Test fun mesesEneroDiciembreMiedoCodicia() {
        assertEquals(listOf("ENE", "FEB", "MAR", "ABR", "MAY",
            "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC"),
            com.dujani.fenxi.pantallas.MiedoGrafico90.meses119)
        // 2026-01-15 y 2026-12-15 en segundos UTC.
        assertEquals("ENE", com.dujani.fenxi.pantallas
            .MiedoGrafico90.mes119(1768435200L))
        assertEquals("DIC", com.dujani.fenxi.pantallas
            .MiedoGrafico90.mes119(1797292800L))
        val fechas = com.dujani.fenxi.pantallas.MiedoGrafico90
            .parseHistorialFechas("{\"data\":[{\"value\":\"13\"," +
                "\"timestamp\":\"1798070400\"},{\"value\":\"10\"," +
                "\"timestamp\":\"1797984000\"}]}")
        assertEquals(listOf(1797984000L to 10, 1798070400L to 13),
            fechas)
    }
}
