// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.Alertas101
import com.dujani.fenxi.alertas.Notificaciones111
import com.dujani.fenxi.nucleo.Quote
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase114Test {
    @Test fun tarjetaExactaSinGenericaNiTextoPlano() {
        // Captura 1000517131: atraso salia placa NOTICIA
        // generica y las demas texto plano agrupadas.
        assertEquals(Notificaciones111.Formato.PERSISTENTE,
            Notificaciones111.formatoPara(
                "FĒNXĪ · AVISO DE ATRASO",
                "LA VIGILANCIA TARDÓ 468 MINUTOS"))
        // Volumen anormal: tarjeta noticia del activo con
        // variacion a dos decimales, no 6.2226355...%.
        val vol = Notificaciones111.datosDesdeTexto(
            "FĒNXĪ · ALERTA",
            "XRP VOLUMEN/VARIACIÓN ANORMAL 6.2226355%")
        assertEquals(Notificaciones111.Formato.NOTICIA,
            vol.formato)
        assertEquals("XRP", vol.simbolo)
        assertEquals("+6.22 %", vol.variacion)
        // Resumen al despertar: sentimiento con mercados.
        val resumen = Notificaciones111.datosDesdeTexto(
            "FĒNXĪ · RESUMEN AL DESPERTAR",
            "MÁS FUERTE NASDAQ +6.34% · " +
                "MÁS DÉBIL NVDA -8.12%")
        assertEquals(Notificaciones111.Formato.SENTIMIENTO,
            resumen.formato)
        assertEquals(listOf("NASDAQ", "NVDA"),
            resumen.mercados.map { it.simbolo })
        assertEquals("+6.34 %",
            resumen.mercados[0].variacion)
        // Datos estructurados reales del ciclo.
        val quotes = listOf(
            Quote("btc", 47046.0, 4.07,
                listOf(45000.0, 46000.0, 47046.0),
                "Kraken", 1L),
            Quote("xrp", 0.7773, 6.22,
                listOf(0.70, 0.74, 0.7773), "Kraken", 1L),
            Quote("nvda", 130.0, -8.12,
                listOf(140.0, 135.0, 130.0), "Yahoo", 1L))
        val fuertes = Alertas101.datosAviso114(
            "oportunidad-cambio",
            "FUERTES ripple,bitcoin · DÉBILES nvidia",
            quotes)!!
        assertEquals(Notificaciones111.Formato.SENTIMIENTO,
            fuertes.formato)
        assertTrue(fuertes.mercados.isNotEmpty())
        assertTrue(fuertes.mercados.all {
            it.variacion.matches(
                Regex("""[+-]\d+\.\d\d %""")) })
        val anormal = Alertas101.datosAviso114(
            "volumen-volatilidad",
            "XRP VOLUMEN/VARIACIÓN ANORMAL 6.22%",
            quotes)!!
        assertEquals(Notificaciones111.Formato.NOTICIA,
            anormal.formato)
        assertEquals("XRP", anormal.simbolo)
        assertEquals(3, anormal.serie.size)
        assertEquals("KRAKEN", anormal.publico)
        // Vista personalizada colapsada y expandida, grupo
        // unico por aviso: ni texto plano ni agrupadas.
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists())
            raiz = File(raiz, "app")
        val notif = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/Notificaciones111.kt").readText()
        for (pieza in listOf("setCustomContentView",
            "setCustomBigContentView",
            "DecoratedCustomViewStyle", "fenxi114-",
            "notificacion_tarjeta114"))
            assertTrue(pieza, notif.contains(pieza))
        assertFalse(notif.contains("BigPictureStyle"))
        assertTrue(File(raiz, "src/main/res/layout/" +
            "notificacion_tarjeta114.xml").exists())
        val gradle = File(raiz, "build.gradle.kts")
            .readText()
        assertTrue(gradle.contains("versionCode = 116"))
        assertTrue(gradle.contains("1.1.99-fase114"))
    }
}
